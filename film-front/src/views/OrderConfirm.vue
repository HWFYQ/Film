<template>
  <div class="order-confirm-page">
    <div class="container">
      <div class="order-info" v-if="session && movie">
        <h2>确认订单</h2>

        <div class="movie-section">
          <h3>电影信息</h3>
          <div class="movie-detail">
            <img :src="movie.coverImage" :alt="movie.title">
            <div>
              <p class="title">{{ movie.title }}</p>
              <p>{{ cinema?.name }}</p>
              <p>{{ formatDate(session.startTime) }} {{ formatTime(session.startTime) }}</p>
            </div>
          </div>
        </div>

        <div class="seats-section">
          <h3>座位信息</h3>
          <div class="seats">
            <span v-for="seat in selectedSeats" :key="seat" class="seat-tag">
              {{ seat }}
            </span>
          </div>
        </div>

        <div class="price-section">
          <h3>订单金额</h3>
          <div class="price-detail">
            <div class="price-item">
              <span>票价</span>
              <span>¥{{ session.price }} x {{ selectedSeats.length }}</span>
            </div>
            <div class="price-total">
              <span>总计</span>
              <span class="total-price">¥{{ totalPrice }}</span>
            </div>
          </div>
        </div>

        <div class="action-section">
          <button class="btn-submit" @click="handleSubmit">提交订单</button>
        </div>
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

const session = ref(null)
const movie = ref(null)
const cinema = ref(null)
const selectedSeats = ref([])

const totalPrice = computed(() => {
  return (session.value?.price || 0) * selectedSeats.value.length
})

const formatDate = (date) => dayjs(date).format('YYYY-MM-DD')
const formatTime = (time) => dayjs(time).format('HH:mm')

const handleSubmit = async () => {
  if (!userStore.isLoggedIn) {
    alert('请先登录')
    router.push('/login')
    return
  }

  try {
    const res = await orderApi.createOrder({
      sessionId: session.value.id,
      seats: selectedSeats.value.join(','),
      totalPrice: totalPrice.value
    })

    const orderNumber = res.data.orderNumber
    router.push(`/order/pay/${orderNumber}`)
  } catch (error) {
    console.error('创建订单失败:', error)
    alert('创建订单失败')
  }
}

const loadData = async () => {
  try {
    const sessionId = route.query.sessionId
    const seats = route.query.seats

    selectedSeats.value = seats ? seats.split(',') : []

    const sessionRes = await sessionApi.getSessionDetail(sessionId)
    session.value = sessionRes.data

    if (session.value) {
      const [movieRes, cinemaRes] = await Promise.all([
        movieApi.getMovieDetail(session.value.movieId),
        cinemaApi.getCinemaDetail(session.value.cinemaId)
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
.order-confirm-page {
  background: #f5f5f5;
  min-height: 100vh;
}

.container {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
}

.order-info {
  background: #fff;
  padding: 30px;
  border-radius: 8px;
}

.order-info h2 {
  margin-bottom: 30px;
  padding-bottom: 15px;
  border-bottom: 1px solid #eee;
}

h3 {
  font-size: 16px;
  margin-bottom: 15px;
  color: #333;
}

.movie-section {
  margin-bottom: 30px;
}

.movie-detail {
  display: flex;
  gap: 20px;
}

.movie-detail img {
  width: 100px;
  height: 140px;
  object-fit: cover;
  border-radius: 4px;
}

.movie-detail p {
  margin-bottom: 5px;
  color: #666;
}

.movie-detail .title {
  font-size: 18px;
  font-weight: bold;
  color: #333;
}

.seats-section {
  margin-bottom: 30px;
}

.seats {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.seat-tag {
  padding: 8px 15px;
  background: #f5f5f5;
  border-radius: 4px;
  font-size: 14px;
}

.price-section {
  margin-bottom: 30px;
}

.price-detail {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.price-item, .price-total {
  display: flex;
  justify-content: space-between;
}

.price-total {
  padding-top: 10px;
  border-top: 1px solid #eee;
  font-weight: bold;
}

.total-price {
  color: #e54847;
  font-size: 24px;
}

.action-section {
  text-align: center;
}

.btn-submit {
  padding: 12px 60px;
  background: #e54847;
  color: #fff;
  border: none;
  border-radius: 4px;
  font-size: 16px;
  cursor: pointer;
}

.btn-submit:hover {
  background: #d63c3b;
}
</style>