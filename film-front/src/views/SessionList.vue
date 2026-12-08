<template>
  <div class="session-list-page">
    <!-- 顶部背景 -->
    <div class="movie-top">
      <div class="movie-banner">
        <div class="movie-img">
          <img :src="getImageUrl(cinema?.coverImage)" :alt="cinema?.name" @error="handleImageError">
        </div>
        <div class="movie-data">
          <div class="movie-name">
            <h2 class="name">{{ cinema?.name }}</h2>
            <h2 class="othername">{{ cinema?.address }}</h2>
            <p class="kind">{{ cinema?.phone }}</p>
            <div class="movie-btn">
              <p>影院服务：</p>
              <template v-if="cinema?.services">
                <span 
                  v-for="(service, index) in cinemaServices" 
                  :key="index"
                >
                  {{ service }}
                </span>
              </template>
            </div>
          </div>
          <div class="map">
            <img src="/static/images/map.png" alt="地图">
          </div>
        </div>
      </div>
    </div>

    <!-- 面包屑导航 -->
    <div class="breadcrumb">
      <a href="/#/">星映平台</a>
      <span>&gt;</span>
      <a href="/#/cinema/list">影院</a>
      <span>&gt;</span>
      <span>{{ cinema?.name }}</span>
    </div>

    <div class="mian">
      <div class="contents">
        <!-- 电影轮播图 -->
        <div class="list_movie">
          <ul>
            <li 
              v-for="(movie, index) in movieList.filter(m => m)" 
              :key="movie.id"
              :class="['movie-item', { activeimg: selectedMovieId === movie.id }]"
              :data-movie-id="movie.id"
              @click="handleMovieClick(movie.id)"
            >
              <img :src="getImageUrl(movie?.coverImage)" :alt="movie?.title" @error="handleMovieError">
            </li>
          </ul>
          <div class="contor">
            <i class="previ" @click="prevMovie">
              <img src="/static/images/left.png" alt="上一个">
            </i>
            <i class="next" @click="nextMovie">
              <img src="/static/images/right.png" alt="下一个">
            </i>
          </div>
        </div>

        <!-- 选中的电影信息 -->
        <div class="nowmovie">
          <div v-if="selectedMovie" class="pf">
            <h3 id="moviename">{{ selectedMovie.title }}</h3>
            <p>
              <span id="movienum">{{ selectedMovie.rating }}</span>
              <span>分</span>
            </p>
          </div>
          <div v-if="selectedMovie" class="xq">
            <div>
              <span>时长 :</span>
              <span>{{ selectedMovie.duration }}分钟</span>
            </div>
            <div>
              <span>类型 :</span>
              <span id="moviekind">{{ selectedMovie.type }}</span>
            </div>
            <div>
              <span>主演 :</span>
              <span id="moviestar">{{ selectedMovie.actors }}</span>
            </div>
          </div>
          <p v-if="!selectedMovie">请选择上方电影查看详细信息</p>
        </div>

        <!-- 日期选择 -->
        <div class="date_list">
          <ul>
            <li>观影时间:</li>
            <li 
              v-for="dateInfo in dateList" 
              :key="dateInfo.date"
              :class="['date-item', { activeli: selectedDate === dateInfo.date }]"
              @click="selectDate(dateInfo.date)"
            >
              {{ dateInfo.display }}
            </li>
          </ul>
        </div>

        <!-- 场次列表 -->
        <div class="session">
          <ul>
            <li>
              <span>放映时间</span>
              <span>语言版本</span>
              <span>放映厅</span>
              <span style="color: rgb(58, 58, 58);">售价(元)</span>
              <span>购票选座</span>
            </li>
            <template v-if="sessionList.length > 0">
              <li 
                v-for="session in sessionList.filter(s => s)" 
                :key="session?.id"
              >
                <span>{{ formatTime(session?.startTime) }}</span>
                <span>{{ session?.lang || '国语' }}</span>
                <span>{{ session?.hallName }}</span>
                <span>￥{{ session?.price }}</span>
                <span 
                  class="btn"
                  :data-session-time="formatDateTime(session?.startTime)"
                >
                  <a 
                    href="javascript:;" 
                    class="ticket-btn"
                    @click="handleBuyTicket(session)"
                  >
                    购票选座
                  </a>
                </span>
              </li>
            </template>
            <li v-if="selectedMovieId && sessionList.length === 0">
              <span style="width: 100%; text-align: center;">暂无场次安排</span>
            </li>
          </ul>
        </div>

        <!-- 相关影院 -->
        <div class="related-cinemas">
          <h3>相关影院</h3>
          <div class="related-cinemas-list">
            <div 
              v-for="relatedCinema in relatedCinemas.filter(c => c)" 
              :key="relatedCinema?.id"
              class="related-cinema-item"
              v-if="relatedCinema?.id !== parseInt(cinemaId)"
            >
              <h4>{{ relatedCinema?.name }}</h4>
              <p>地址：{{ relatedCinema?.address }}</p>
              <p>电话：{{ relatedCinema?.phone }}</p>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 场次过期提示弹窗 -->
    <div class="modal-overlay" :class="{ show: showExpiredModal }" @click="closeModal">
      <div class="modal-content" @click.stop>
        <p>该场次已过开场时间，无法购票</p>
        <button class="modal-btn" @click="closeModal">确定</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { cinemaApi } from '@/api'
import { useUserStore } from '@/store/user'
import '@/styles/session_list.css'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

// 状态变量
const cinemaId = ref(null)
const selectedMovieId = ref(null)
const selectedDate = ref('')
const cinema = ref(null)
const movieList = ref([])
const selectedMovie = ref(null)
const sessionList = ref([])
const relatedCinemas = ref([])
const showExpiredModal = ref(false)
const currentIndex = ref(0)

// 计算影院服务列表
const cinemaServices = computed(() => {
  if (!cinema.value?.services) return []
  return cinema.value.services.split(',')
})

// 生成日期列表（当前日期及后4天）
const dateList = computed(() => {
  const dates = []
  const today = new Date()
  
  for (let i = 0; i < 5; i++) {
    const d = new Date(today)
    d.setDate(today.getDate() + i)
    // 使用本地时间而非UTC时间
    const year = d.getFullYear()
    const month = String(d.getMonth() + 1).padStart(2, '0')
    const day = String(d.getDate()).padStart(2, '0')
    const dateStr = `${year}-${month}-${day}`
    dates.push({
      date: dateStr,
      display: `${month}-${day}`
    })
  }
  return dates
})

// 格式化时间 HH:mm
const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return String(date.getHours()).padStart(2, '0') + ':' + String(date.getMinutes()).padStart(2, '0')
}

// 格式化日期时间 yyyy-MM-dd HH:mm:ss
const formatDateTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

// 获取图片URL
const getImageUrl = (url) => {
  if (!url) return '/static/images/default_movie.png'
  if (url.startsWith('http://') || url.startsWith('https://')) return url
  if (url.startsWith('/')) return url
  return '/' + url
}

// 处理图片加载错误
const handleImageError = (e) => {
  e.target.src = '/static/images/default_movie.png'
}

const handleMovieError = (e) => {
  e.target.src = '/static/images/default_movie.png'
}

// 处理电影点击
const handleMovieClick = (movieId) => {
  selectedMovieId.value = movieId
  router.replace({
    path: '/session/list',
    query: {
      cinemaId: cinemaId.value,
      movieId: movieId,
      date: selectedDate.value
    }
  })
}

// 选择日期
const selectDate = (dateStr) => {
  // 先更新本地状态，确保UI立即响应
  selectedDate.value = dateStr
  // 然后更新URL并加载数据
  router.replace({
    path: '/session/list',
    query: {
      cinemaId: cinemaId.value,
      movieId: selectedMovieId.value,
      date: dateStr
    }
  })
  // 直接调用loadData，使用已更新的selectedDate.value
  loadData()
}

// 上一个电影
const prevMovie = () => {
  const ul = document.querySelector('.list_movie ul')
  if (ul) {
    const items = ul.querySelectorAll('li')
    const itemsPerView = 7
    if (items.length > 0 && currentIndex.value > 0) {
      currentIndex.value--
      const itemWidth = items[0].offsetWidth + 10 // 包含margin
      ul.style.transform = `translateX(${-(currentIndex.value * itemWidth)}px)`
      ul.style.transition = 'none'
    }
  }
}

// 下一个电影
const nextMovie = () => {
  const ul = document.querySelector('.list_movie ul')
  if (ul) {
    const items = ul.querySelectorAll('li')
    const itemsPerView = 7
    const maxIndex = Math.max(0, items.length - itemsPerView)
    if (currentIndex.value < maxIndex) {
      currentIndex.value++
      const itemWidth = items[0].offsetWidth + 10
      ul.style.transform = `translateX(${-(currentIndex.value * itemWidth)}px)`
      ul.style.transition = 'none'
    }
  }
}

// 加载数据
let isLoading = false // 防止重复加载
const loadData = async () => {
  if (isLoading) return
  isLoading = true
  
  try {
    // 获取路由参数
    const rawCinemaId = route.query.cinemaId || route.query.cinemaiId || route.query.cinema_id
    cinemaId.value = rawCinemaId ? parseInt(rawCinemaId) : null
    
    // 获取 movieId，过滤掉无效值
    const rawMovieId = route.query.movieId
    const parsedMovieId = (rawMovieId && rawMovieId !== 'null' && rawMovieId !== 'undefined') ? parseInt(rawMovieId) : null
    
    // 默认选中今天日期 - 使用本地时间而非UTC时间
    const today = new Date().toLocaleDateString('zh-CN').replace(/\//g, '-')
    // 如果已有选中的日期（用户手动选择过），优先使用本地状态
    if (!selectedDate.value) {
      selectedDate.value = route.query.date || today
    } else {
      // 如果本地状态有值，确保URL与状态同步
      if (selectedDate.value !== route.query.date) {
        router.replace({
          path: '/session/list',
          query: {
            cinemaId: cinemaId.value,
            movieId: selectedMovieId.value,
            date: selectedDate.value
          }
        })
      }
    }

    if (!cinemaId.value) {
      console.error('缺少影院ID参数')
      return
    }

    // 调用后端API获取场次数据
    const res = await cinemaApi.getSessionList({
      cinemaId: cinemaId.value,
      movieId: parsedMovieId || undefined,
      date: selectedDate.value
    })

    if (res && res.code === 200) {
      cinema.value = res.data?.cinema || null
      // 合并电影列表：保留之前已加载的电影，确保已选中的电影不会因切换日期而消失
      const newMovies = res.data?.movies || []
      if (newMovies.length > 0) {
        const existingIds = new Set(movieList.value.map(m => m?.id).filter(Boolean))
        newMovies.forEach(m => {
          if (m && !existingIds.has(m.id)) {
            movieList.value.push(m)
          }
        })
      } else if (movieList.value.length === 0) {
        movieList.value = newMovies
      }
      sessionList.value = res.data?.sessions || []
      relatedCinemas.value = res.data?.relatedCinemas || []

      // 确定选中的电影
      let targetMovieId = parsedMovieId
      
      // 仅当完全没有选中电影时，才默认选第一个；切换日期时保持已选电影不变
      if (!targetMovieId) {
        targetMovieId = movieList.value.length > 0 ? movieList.value[0]?.id : null
      }
      
      selectedMovieId.value = targetMovieId
      
      // 如果 movieId 变了，更新 URL（使用 replace 避免历史记录堆积）
      if (targetMovieId && targetMovieId !== parsedMovieId) {
        router.replace({
          path: '/session/list',
          query: {
            cinemaId: cinemaId.value,
            movieId: targetMovieId,
            date: selectedDate.value
          }
        })
      }
      
      // 如果有 movieId 但 sessions 为空，可能该电影在该日期没有场次，不重新请求
      selectedMovie.value = movieList.value.find(m => m?.id === targetMovieId) || null
    }
  } catch (error) {
    console.error('加载数据失败:', error)
  } finally {
    isLoading = false
  }
}

// 处理购票
const handleBuyTicket = (session) => {
  if (!session) return
  
  // 检查登录状态
  if (!userStore.isLoggedIn) {
    router.push({
      path: '/login',
      query: {
        redirect: `/session/list?cinemaId=${cinemaId.value}&movieId=${selectedMovieId.value}&date=${selectedDate.value}`
      }
    })
    return
  }
  
  // 将场次时间与选中的日期组合成完整的日期时间
  const sessionTimeStr = session.startTime
  let sessionTime
  
  if (sessionTimeStr && sessionTimeStr.includes('T')) {
    // 如果是完整的 ISO 格式（如 2026-06-22T07:23:00），直接解析
    sessionTime = new Date(sessionTimeStr)
  } else if (sessionTimeStr && selectedDate.value) {
    // 如果只有时间部分，与选中的日期组合
    sessionTime = new Date(`${selectedDate.value} ${sessionTimeStr}`)
  } else {
    // 默认使用选中日期的0点
    sessionTime = new Date(selectedDate.value)
  }
  
  const currentTime = new Date()

  if (sessionTime < currentTime) {
    showExpiredModal.value = true
  } else {
    router.push({
      path: '/seat/select',
      query: {
        movieId: selectedMovieId.value,
        cinemaId: cinemaId.value,
        sessionId: session.id
      }
    })
  }
}

// 关闭弹窗
const closeModal = () => {
  showExpiredModal.value = false
}

// 监听路由变化
watch(() => [route.query.cinemaId, route.query.movieId, route.query.date], () => {
  loadData()
})

onMounted(() => {
  window.scrollTo(0, 0)
  loadData()
})
</script>

<style scoped>
/* session_list.css */

/* 顶部背景 */
.movie-top {
    margin-top: 0;
    width: 100%;
    height: 380px;
    margin-bottom: 80px;
    background-image: url('/static/images/top-bg.png');
    background-size: cover;
    background-position: center;
    display: flex;
}

.movie-top .movie-banner {
    width: 1200px;
    height: 376px;
    margin: 0 auto;
    position: relative;
}

.movie-top .movie-banner .movie-img {
    position: absolute;
    top: 70px;
    left: 50px;
    width: 240px;
    height: 330px;
    background-color: #ffffff;
    padding: 5px;
    border-radius: 8px;
    box-shadow: 0 4px 12px rgba(0,0,0,0.15);
}

.movie-top .movie-banner .movie-img img {
    width: 100%;
    height: 100%;
    object-fit: cover;
    border-radius: 4px;
}

.movie-top .movie-banner .movie-data {
    position: absolute;
    top: 70px;
    left: 320px;
    color: #ffffff;
    position: relative;
}

/* 顶部背景 - 影院名称信息区域 */
.movie-top .movie-banner .movie-data .movie-name {
    width: 500px;
    min-height: 200px;
    padding-left: 30px;
}

.movie-top .movie-banner .movie-data .movie-name .name {
    font-weight: 600;
    font-size: 26px;
    margin-bottom: 15px;
    color: #fff;
}

.movie-top .movie-banner .movie-data .movie-name .othername {
    margin-bottom: 10px;
    font-size: 16px;
    color: #ddd;
}

.movie-top .movie-banner .movie-data .movie-name .kind {
    margin-bottom: 8px;
    color: #ccc;
}

/* 影院服务信息 - 位于电话下方 */
.movie-top .movie-banner .movie-data .movie-name .movie-btn {
    width: 500px;
    margin: 5px 0 0 0;
}

.movie-top .movie-banner .movie-data .movie-name .movie-btn p {
    margin: 8px 0;
}

.movie-top .movie-banner .movie-data .movie-name .movie-btn span {
    font-size: 12px;
    color: white !important;
    display: block;
    width: 100px;
    height: 25px;
    border: 1px solid white;
    text-align: center;
    line-height: 25px;
    border-radius: 4px;
    margin-bottom: 8px;
    padding: 0 8px;
    box-sizing: border-box;
    white-space: nowrap;
}

.movie-top .movie-banner .movie-data .map {
    display: inline-block;
    position: absolute;
    top: 70px;
    left: 500px;
    width: 200px;
    height: 200px;
}

.movie-top .movie-banner .movie-data .map img {
    width: 100%;
    height: 100%;
    object-fit: cover;
}

/* 面包屑导航 */
.breadcrumb {
    width: 1200px;
    margin: 0 auto;
    padding: 15px 0;
    font-size: 14px;
    color: #999;
}

.breadcrumb a {
    color: #e62828;
    text-decoration: none;
}

.breadcrumb a:hover {
    text-decoration: underline;
}

.breadcrumb span {
    margin: 0 8px;
}

/* 主体内容 */
.mian .contents {
    margin: 20px auto;
    width: 1200px;
}

/* 轮播图容器 */
.mian .contents .list_movie {
    width: 100%;
    padding: 20px 0;
    height: 240px;
    background: #f8f8f8;
    margin-bottom: 10px;
    position: relative;
    overflow: hidden;
}

/* 轮播图列表 */
.mian .contents .list_movie ul {
    display: flex;
    height: 100%;
    align-items: center;
    justify-content: flex-start;
    flex-wrap: nowrap;
    width: max-content;
    transition: transform 0.3s ease;
    padding-left: 20px;
}

/* 轮播图项目 */
.mian .contents .list_movie ul li {
    display: inline-block;
    width: 120px;
    height: 160px;
    box-sizing: border-box;
    padding: 4px;
    background-color: #ffffff;
    cursor: pointer;
    flex: 0 0 auto;
    margin-right: 10px;
    position: relative;
}

.mian .contents .list_movie ul li img {
    width: 110px;
    height: 150px;
    object-fit: cover;
}

.mian .contents .list_movie ul .activeimg {
    display: inline-block;
    border: 2px solid #e62828;
    transform: scale(1.1);
    height: 158px;
    z-index: 10;
    box-shadow: 0 0 10px rgba(230, 40, 40, 0.5);
}

.mian .contents .list_movie ul .activeimg img {
    width: 100%;
    height: 100%;
}

/* 三角形指示器 */
.mian .contents .list_movie ul li::after {
    content: '';
    position: absolute;
    bottom: 0;
    left: 50%;
    transform: translateX(-50%);
    width: 0;
    height: 0;
    border-left: 6px solid transparent;
    border-right: 6px solid transparent;
    border-bottom: 8px solid transparent;
    transition: border-bottom-color 0.3s;
}

.mian .contents .list_movie ul .activeimg::after {
    border-bottom-color: #e62828;
}

/* 左右控制按钮 */
.mian .contents .list_movie .contor img {
    width: 40px;
}

.mian .contents .list_movie .contor .previ {
    position: absolute;
    display: inline-block;
    width: 40px;
    height: 50px;
    top: 95px;
    left: 0;
    cursor: pointer;
    background: rgba(0,0,0,0.3);
    border-radius: 0 4px 4px 0;
    display: flex;
    align-items: center;
    justify-content: center;
}

.mian .contents .list_movie .contor .next {
    position: absolute;
    display: inline-block;
    width: 40px;
    height: 50px;
    top: 95px;
    right: 0;
    cursor: pointer;
    background: rgba(0,0,0,0.3);
    border-radius: 4px 0 0 4px;
    display: flex;
    align-items: center;
    justify-content: center;
}

.mian .contents .list_movie .contor .previ:hover,
.mian .contents .list_movie .contor .next:hover {
    background: rgba(0,0,0,0.5);
}

/* 选中的电影信息 */
.mian .contents .nowmovie {
    width: 100%;
    height: 100px;
    margin: 0 auto;
    margin-bottom: 0;
    border-bottom: 1px solid #dfdfdf;
}

.mian .contents .nowmovie .pf h3 {
    margin: 20px 0;
    font-weight: 600;
    display: inline-block;
    font-size: 26px;
}

.mian .contents .nowmovie .pf p {
    display: inline-block;
    margin-left: 15px;
    letter-spacing: 1px;
}

.mian .contents .nowmovie .pf p span {
    color: #efb400;
}

.mian .contents .nowmovie .pf p span:nth-child(1) {
    font-size: 20px;
    font-weight: 600;
}

.mian .contents .nowmovie .xq {
    display: flex;
    width: 400px;
    justify-content: space-between;
}

.mian .contents .nowmovie .xq div span {
    font-size: 12px;
}

.mian .contents .nowmovie .xq div span:nth-child(1) {
    color: #999999;
}

/* 日期选择 */
.date_list ul {
    height: 80px;
    box-sizing: border-box;
    padding: 27.5px 0;
}

.date_list ul li {
    display: inline-block;
    margin-left: 20px;
    font-size: 15px;
    height: 25px;
    padding: 0 10px;
    line-height: 25px;
    cursor: pointer;
    list-style: none;
}

.date_list ul li:first-child {
    font-size: 14px;
    color: #9e9e9e;
    margin: 0;
    padding: 0;
    cursor: default;
}

.date_list .activeli {
    color: #ffffff;
    background-color: #e62828 !important;
    border-radius: 100px;
}

.date_list ul li:hover:not(:first-child) {
    color: #e62828;
}

/* 场次列表 */
.session {
    width: 100%;
    margin-top: 30px;
}

.session ul {
    padding: 0;
}

.session ul li {
    display: flex;
    justify-content: space-between;
    box-sizing: border-box;
    padding: 0 90px;
    font-size: 14px;
    height: 40px;
    line-height: 40px;
    list-style: none;
}

.session ul li:first-child span {
    color: #3a3a3a;
    font-size: 16px;
    font-weight: 600;
}

.session ul li:nth-child(odd) {
    background-color: rgba(238, 238, 238, 0.658);
}

.session ul li span {
    display: block;
    width: 100px;
    text-align: center;
}

.session ul li span:first-child {
    font-size: 16px;
    font-weight: 600;
    color: #3a3a3a;
}

.session ul li span:nth-child(4) {
    font-size: 16px;
    font-weight: 600;
    color: #e62828;
}

.session ul li .btn {
    display: block;
    margin-top: 5px;
    margin-right: 5px;
    width: 90px;
    height: 30px;
    background-color: #e62828;
    color: white;
    border-radius: 15px;
    text-align: center;
    line-height: 30px;
    box-shadow: 0 0 5px #e75d5d;
    font-size: 14px;
    cursor: pointer;
}

.session ul li .btn:hover {
    background-color: #d83026;
    color: white;
}

.session ul li .btn a {
    color: white;
    text-decoration: none;
}

/* 相关影院 */
.related-cinemas {
    margin-top: 50px;
    padding: 20px 0;
    border-top: 1px solid #eee;
}

.related-cinemas h3 {
    font-size: 20px;
    margin-bottom: 20px;
    color: #333;
}

.related-cinemas-list {
    display: flex;
    flex-wrap: wrap;
    gap: 20px;
}

.related-cinema-item {
    width: 280px;
    padding: 15px;
    border: 1px solid #eee;
    border-radius: 8px;
    transition: box-shadow 0.3s;
}

.related-cinema-item:hover {
    box-shadow: 0 4px 12px rgba(0,0,0,0.1);
}

.related-cinema-item h4 {
    margin: 0 0 10px;
    color: #333;
}

.related-cinema-item p {
    margin: 5px 0;
    color: #666;
    font-size: 14px;
}

/* 弹窗样式 */
.modal-overlay {
    position: fixed;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background: rgba(0,0,0,0.5);
    display: none;
    align-items: center;
    justify-content: center;
    z-index: 9999;
}

.modal-overlay.show {
    display: flex;
}

.modal-content {
    background: #fff;
    width: 300px;
    padding: 30px;
    border-radius: 8px;
    text-align: center;
    box-shadow: 0 4px 20px rgba(0,0,0,0.2);
}

.modal-content p {
    font-size: 16px;
    color: #333;
    margin: 0 0 20px;
}

.modal-btn {
    background: #e62828;
    color: #fff;
    border: none;
    padding: 8px 30px;
    border-radius: 20px;
    cursor: pointer;
    font-size: 14px;
}

.modal-btn:hover {
    background: #d83026;
}
</style>