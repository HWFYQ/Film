<template>
  <div class="seat-select-page">
    <!-- 步骤指示器 -->
    <div class="step-indicator">
      <div class="step-item">
        <div class="step-circle active">1</div>
        <div class="step-text active">选择影片场次</div>
      </div>
      <div class="step-line active"></div>
      <div class="step-item">
        <div class="step-circle active">2</div>
        <div class="step-text active">选择座位</div>
      </div>
      <div class="step-line"></div>
      <div class="step-item">
        <div class="step-circle">3</div>
        <div class="step-text">14分钟内付款</div>
      </div>
      <div class="step-line"></div>
      <div class="step-item">
        <div class="step-circle">4</div>
        <div class="step-text">影院取票观影</div>
      </div>
    </div>

    <!-- 选座核心区域 -->
    <div class="seat-selection-wrapper">
      <!-- 左侧座位图 -->
      <div class="seat-map-container">
        <div class="screen">银幕中央</div>
        <!-- 座位图例 -->
        <div class="seat-legend">
          <span><div class="seat available"></div> 可选座位</span>
          <span><div class="seat sold"></div> 已售座位</span>
          <span><div class="seat selected"></div> 已选座位</span>
        </div>
        <!-- 动态座位图 -->
        <div class="seat-map">
          <div v-for="row in seatRows" :key="row" class="seat-row">
            <span class="row-number">{{ row }}排</span>
            <div
              v-for="col in seatCols"
              :key="col"
              class="seat"
              :class="getSeatClass(row, col)"
              @click="toggleSeat(row, col)"
              :title="`${row}排${col}座 ${isSeatSold(row, col) ? '（已售）' : '（可选）'}`"
            >
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧电影信息+操作区 -->
      <div class="movie-info-container">
        <!-- 电影信息头部 -->
        <div class="movie-info-header">
          <div class="poster-wrapper">
            <img 
              :src="movie?.coverImage || '/static/images/default_movie.png'" 
              :alt="movie?.title"
              class="movie-poster"
              @error="handleImageError"
            >
          </div>
          <div class="movie-detail-wrapper">
            <h3 class="movie-title">{{ movie?.title }}</h3>
            <div class="movie-meta-info">
              <p class="movie-detail type-duration">类型：{{ movie?.type }}</p>
              <p class="movie-detail type-duration">时长：{{ movie?.duration }}分钟</p>
            </div>
          </div>
        </div>

        <!-- 第二行：影院、影厅、版本、场次、票价 -->
        <div class="movie-detail-bottom">
          <p class="movie-detail">影院：{{ cinema?.name }}</p>
          <p class="movie-detail">影厅：{{ session?.hall?.name }}</p>
          <p class="movie-detail">版本：{{ session?.lang }}</p>
          <p class="movie-detail">场次：{{ session?.startTimeStr }}</p>
          <p class="movie-detail">票价：<span class="price-red">¥{{ session?.price }}</span>/张</p>
        </div>

        <!-- 座位提示 -->
        <div class="seat-tip">座位：一次最多选6个座位</div>

        <!-- 选座信息、手机号、确认按钮 -->
        <div class="seat-info-section">
          <p class="selected-seats">
            <span class="seat-info-label">座位</span>
            <span class="seat-info-value">{{ selectedSeatsDisplay }}</span>
          </p>
          <p class="total-price-section">
            <span class="seat-info-label">总价:</span>
            <span class="total-price">¥{{ totalPrice }}</span>
          </p>
        </div>
        
        <div class="phone-display-group">
          <span class="phone-label">手机号:</span>
          <span class="phone-display">{{ phoneMasked }}</span>
        </div>

        <button type="button" class="confirm-btn" :disabled="selectedSeats.length === 0" @click="handleConfirm">
          确认选座
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { sessionApi, orderApi, movieApi, cinemaApi } from '@/api'
import { useUserStore } from '@/store/user'
import dayjs from 'dayjs'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const sessionId = ref(null)
const session = ref(null)
const movie = ref(null)
const cinema = ref(null)
const soldSeats = ref([])
const selectedSeats = ref([])
const seatRows = ref(10)
const seatCols = ref(15)

const maxSeatCount = 6

const totalPrice = computed(() => {
  return Math.round((session.value?.price || 0) * selectedSeats.value.length)
})

const selectedSeatsDisplay = computed(() => {
  if (selectedSeats.value.length === 0) {
    return '未选择'
  }
  return selectedSeats.value.map(id => {
    const [row, col] = id.split('-')
    return `${row}排${col}座`
  }).join(' ')
})

const phoneMasked = computed(() => {
  const phone = userStore.user?.phone
  if (phone && phone.length >= 11) {
    return phone.substring(0, 3) + '****' + phone.substring(7)
  }
  return '未绑定手机号'
})

const getSeatClass = (row, col) => {
  const seatKey = `${row}-${col}`
  if (soldSeats.value.includes(seatKey)) {
    return 'sold'
  }
  if (selectedSeats.value.includes(seatKey)) {
    return 'selected'
  }
  return 'available'
}

const isSeatSold = (row, col) => {
  const seatKey = `${row}-${col}`
  return soldSeats.value.includes(seatKey)
}

const handleImageError = (e) => {
  e.target.src = '/static/images/default_movie.png'
}

const toggleSeat = (row, col) => {
  const seatKey = `${row}-${col}`
  
  // 跳过已售座位
  if (soldSeats.value.includes(seatKey)) {
    return
  }

  // 限制最大购票数
  if (!selectedSeats.value.includes(seatKey)) {
    if (selectedSeats.value.length >= maxSeatCount) {
      alert(`最多只能购买${maxSeatCount}张票，请取消部分座位后再试！`)
      return
    }
    selectedSeats.value.push(seatKey)
  } else {
    selectedSeats.value = selectedSeats.value.filter(id => id !== seatKey)
  }
}

const handleConfirm = async () => {
  if (!userStore.isLoggedIn) {
    alert('请先登录')
    router.push('/login')
    return
  }

  if (selectedSeats.value.length === 0) {
    alert('请选择至少一个座位！')
    return
  }

  try {
    const res = await orderApi.createOrder({
      sessionId: sessionId.value,
      seats: selectedSeats.value.join(','),
      totalPrice: totalPrice.value
    })
    
    if (res.data && res.data.orderNumber) {
      router.push(`/order/pay/${res.data.orderNumber}`)
    }
  } catch (error) {
    console.error('创建订单失败:', error)
    alert('创建订单失败，请重试')
  }
}

const loadData = async () => {
  try {
    sessionId.value = route.query.sessionId

    const [sessionRes, soldRes] = await Promise.all([
      sessionApi.getSessionDetail(sessionId.value),
      orderApi.getSoldSeats(sessionId.value)
    ])

    session.value = sessionRes.data
    soldSeats.value = soldRes.data || []

    // 格式化场次时间
    if (session.value && session.value.startTime) {
      session.value.startTimeStr = dayjs(session.value.startTime).format('YYYY-MM-DD HH:mm')
    }

    // 设置座位行列数
    if (session.value?.hall) {
      seatRows.value = session.value.hall.seatRows || 10
      seatCols.value = session.value.hall.seatCols || 15
    }

    if (session.value) {
      const [movieRes, cinemaRes] = await Promise.all([
        movieApi.getMovieDetail(session.value.movieId),
        cinemaApi.getCinemaDetail(session.value.hall?.cinemaId)
      ])
      movie.value = movieRes.data?.movie
      cinema.value = cinemaRes.data?.cinema
    }
  } catch (error) {
    console.error('加载数据失败:', error)
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
/* 全局重置 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
  font-family: "Microsoft YaHei", Arial, sans-serif;
}

.seat-select-page {
  width: 1200px;
  margin: 20px auto;
  padding: 0 10px;
}

/* 步骤指示器（完全复刻JSP版本） */
.step-indicator {
  display: flex;
  align-items: center;
  margin: 60px auto 20px;
  position: relative;
  padding: 0 30px;
  max-width: 900px;
}

.step-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  position: relative;
  z-index: 2;
  flex: 1;
}

.step-line {
  height: 3px;
  flex: 1;
  background: linear-gradient(90deg, #eee 0%, #eee 100%);
  border-radius: 2px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
}

.step-line::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 0;
  height: 100%;
  background: linear-gradient(135deg, #ef4238 0%, #ff6b6b 100%);
  transition: width 0.6s ease;
}

.step-line.active::after {
  width: 100%;
}

.step-circle {
  width: 20px;
  height: 20px;
  border-radius: 50%;
  background: #f0f0f0;
  color: #999;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 8px;
  font-weight: bold;
  font-size: 11px;
  border: 2px solid white;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  z-index: 1;
}

.step-circle.active {
  background: linear-gradient(135deg, #ef4238 0%, #ff6b6b 100%);
  color: white;
  box-shadow: 0 0 20px rgba(239, 66, 56, 0.4);
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0% {
    box-shadow: 0 0 0 0 rgba(239, 66, 56, 0.4);
  }
  70% {
    box-shadow: 0 0 0 10px rgba(239, 66, 56, 0);
  }
  100% {
    box-shadow: 0 0 0 0 rgba(239, 66, 56, 0);
  }
}

.step-text {
  color: #999;
  font-size: 14px;
  font-weight: 500;
  text-align: center;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  padding-top: 5px;
}

.step-text.active {
  color: #ef4238;
  font-weight: 600;
  transform: translateY(-2px);
}

.step-text::before {
  content: '';
  position: absolute;
  top: -10px;
  left: 50%;
  transform: translateX(-50%);
  width: 20px;
  height: 2px;
  background: #ef4238;
  opacity: 0;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.step-text.active::before {
  opacity: 1;
  top: -5px;
}

/* 选座区域布局 */
.seat-selection-wrapper {
  display: flex;
  gap: 20px;
  align-items: flex-start;
}

/* 左侧座位图（完全复刻JSP版本） */
.seat-map-container {
  flex: 3;
  background-color: #f5f5f5;
  padding: 15px;
  border-radius: 4px;
}

.screen {
  width: 100%;
  height: 25px;
  background-color: #e0e0e0;
  margin: 0 auto 20px;
  border-radius: 12px;
  text-align: center;
  line-height: 25px;
  font-size: 13px;
  color: #666;
}

.seat-legend {
  display: flex;
  justify-content: center;
  gap: 30px;
  margin-bottom: 15px;
  font-size: 12px;
  color: #666;
}

.seat-legend span {
  display: flex;
  align-items: center;
  gap: 5px;
}

/* 座位样式 */
.seat {
  width: 32px;
  height: 32px;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.seat.available {
  background-color: #ffffff;
  border: 1px solid #d0d0d0;
}

.seat.available:hover {
  border-color: #ef4238;
  transform: scale(1.05);
}

.seat.sold {
  background-color: #cccccc;
  border: 1px solid #999999;
  cursor: not-allowed;
}

.seat.selected {
  background-color: #ef4238;
  border: 1px solid #d03026;
}

/* 座位图布局 */
.seat-map {
  display: flex;
  flex-direction: column;
  gap: 8px;
  align-items: center;
}

.seat-row {
  display: flex;
  align-items: center;
  gap: 7px;
}

.row-number {
  width: 25px;
  text-align: right;
  font-size: 12px;
  color: #666;
}

/* 右侧电影信息区（完全复刻JSP版本） */
.movie-info-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 10px 0;
}

.movie-info-header {
  display: flex;
  gap: 15px;
  align-items: flex-start;
  width: 100%;
  box-sizing: border-box;
  padding-bottom: 10px;
  border-bottom: 1px solid #eee;
}

.poster-wrapper {
  flex-shrink: 0;
}

.movie-poster {
  width: 80px;
  height: 112px;
  border-radius: 4px;
  object-fit: cover;
  border: 1px solid #f0f0f0;
}

.movie-detail-wrapper {
  display: flex;
  flex-direction: column;
  gap: 8px;
  flex: 1;
  min-width: 0;
  padding-bottom: 5px;
}

.movie-title {
  font-size: 20px;
  color: #333;
  font-weight: bold;
  line-height: 1.4;
  margin: 0;
  white-space: normal;
  word-break: break-word;
  overflow: visible;
  text-align: left;
  margin-bottom: 8px;
  padding-top: 0;
}

.movie-meta-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
  margin-top: 5px;
}

.movie-detail.type-duration {
  font-size: 12px;
  color: #666;
  line-height: 1.2;
  margin: 0;
}

/* 第二行：影院、影厅等（完全复刻JSP版本） */
.movie-detail-bottom {
  display: flex;
  flex-direction: column;
  gap: 4px;
  width: 100%;
  padding: 5px 0;
}

.movie-detail-bottom .movie-detail {
  font-size: 12px;
  color: #666;
  line-height: 1.4;
  margin: 0;
}

.price-red {
  color: #ef4238;
  font-weight: bold;
}

/* 座位提示（完全复刻JSP版本） */
.seat-tip {
  font-size: 12px;
  color: #666;
  line-height: 1.4;
  margin: 5px 0;
}

/* 选座信息区域（完全复刻JSP版本） */
.seat-info-section {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 10px 0;
}

.selected-seats, .total-price-section {
  font-size: 13px;
  display: flex;
  align-items: center;
}

.seat-info-label {
  color: #333;
  margin-right: 5px;
  font-weight: normal;
}

.seat-info-value {
  color: #333;
  max-width: 200px;
  word-break: break-all;
}

.total-price {
  font-size: 18px;
  color: #ef4238;
  font-weight: bold;
}

/* 手机号区域（完全复刻JSP版本） */
.phone-display-group {
  font-size: 12px;
  color: #666;
  margin: 8px 0;
}

.phone-label {
  color: #333;
  margin-right: 5px;
  font-weight: normal;
}

/* 确认按钮（完全复刻JSP版本） */
.confirm-btn {
  width: 100%;
  height: 40px;
  background-color: #ccc;
  color: #fff;
  border: none;
  border-radius: 3px;
  font-size: 16px;
  font-weight: bold;
  cursor: not-allowed;
  transition: background-color 0.3s ease;
  margin: 10px 0;
}

.confirm-btn:not(:disabled) {
  background-color: #ef4238;
  cursor: pointer;
}

.confirm-btn:hover:not(:disabled) {
  background-color: #d03026;
}
</style>