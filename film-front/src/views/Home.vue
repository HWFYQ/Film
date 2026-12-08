<template>
  <div class="home-page">

    <!-- 卡片式轮播图区域 -->
    <div class="card-carousel" v-if="bannerMovies.length" @mouseenter="pauseAutoPlay" @mouseleave="resumeAutoPlay">
      <!-- 左右箭头 -->
      <button class="carousel-arrow left" @click="prevSlide" aria-label="上一张">&#10094;</button>
      <button class="carousel-arrow right" @click="nextSlide" aria-label="下一张">&#10095;</button>

      <!-- 卡片容器 -->
      <div class="carousel-stage">
        <div class="carousel-cards">
          <div
            v-for="(movie, index) in bannerMovies"
            :key="movie.id"
            class="carousel-card"
            :class="getCardClass(index)"
            :style="{ backgroundImage: `url(${getImageUrl(movie.coverImage)})`, zIndex: getZIndex(index) }"
          >
            <div class="card-overlay"></div>
            <router-link :to="`/movie/detail/${movie.id}`" class="card-content">
              <span v-if="movie.type" class="card-tag">{{ movie.type }}</span>
              <h2 class="card-title">{{ movie.title }}</h2>
              <p v-if="movie.englishTitle" class="card-subtitle">{{ movie.englishTitle }}</p>
              <p v-if="movie.director" class="card-meta">导演：{{ movie.director }} | 主演：{{ movie.actors }}</p>
              <span class="card-action">查看详情 &rarr;</span>
            </router-link>
          </div>
        </div>
      </div>

      <!-- 指示器 -->
      <div class="carousel-dots">
        <span
          v-for="(_, index) in bannerMovies"
          :key="'dot-' + index"
          class="dot"
          :class="{ active: currentSlide === index }"
          @click="goToSlide(index)"
        ></span>
      </div>
    </div>

    <!-- 主内容区 -->
    <div class="container">
      <div class="main-container">
        <!-- 左侧主内容：正在热映 + 即将上映 + 日历 -->
        <div class="content-main">
          <!-- 正在热映模块 -->
          <h2 class="red-text section-title">正在热映</h2>
          <div class="coming-soon-grid">
            <div v-for="movie in nowShowingMovies" :key="movie.id" class="coming-soon-item">
              <div class="movie-poster">
                <router-link :to="`/movie/detail/${movie.id}`">
                  <img :src="getImageUrl(movie.coverImage)" :alt="movie.title" @error="handleImageError">
                </router-link>
              </div>
              <div class="movie-info">
                <div class="movie-title" :title="movie.title">{{ movie.title }}</div>
                <div class="movie-score">{{ movie.rating > 0 ? movie.rating : '暂无评分' }}</div>
                <router-link :to="`/cinema/select/${movie.id}`" class="btn-buy">购票</router-link>
              </div>
            </div>
          </div>

          <!-- 即将上映模块 -->
          <h2 class="blue-text section-title" style="margin-top: 40px;">即将上映</h2>
          <div class="coming-soon-grid">
            <div v-for="movie in upcomingMovies" :key="movie.id" class="coming-soon-item">
              <div class="movie-poster">
                <router-link :to="`/movie/detail/${movie.id}`">
                  <img :src="getImageUrl(movie.coverImage)" :alt="movie.title" @error="handleImageError">
                </router-link>
              </div>
              <div class="movie-info">
                <div class="movie-title" :title="movie.title">{{ movie.title }}</div>
                <div class="release-date">上映时间：<span>{{ formatDate(movie.releaseDate) }}</span></div>
                <div class="movie-type">{{ movie.type }} | {{ movie.area }}</div>
                <router-link :to="`/movie/detail/${movie.id}`" class="btn-watch">预约提醒</router-link>
              </div>
            </div>
          </div>

          <!-- 日历上映模块 -->
          <div class="calendar-section">
            <div class="calendar-header">
              <h2 class="calendar-title">
                <i class="fas fa-calendar-alt"></i>
                新片观影指南
              </h2>
              <div class="year-month-selector">
                <button class="nav-btn" @click="changeMonth(-1)">
                  <i class="fas fa-chevron-left"></i>
                </button>
                <select class="year-selector" id="yearSelect" @change="loadCalendar">
                  <option v-for="year in [2024, 2025, 2026, 2027]" :key="year" :value="year" :selected="currentYear === year">{{ year }}年</option>
                </select>
                <select class="month-selector" id="monthSelect" @change="loadCalendar">
                  <option v-for="month in 12" :key="month" :value="month" :selected="currentMonth === month">{{ month }}月</option>
                </select>
                <button class="nav-btn" @click="changeMonth(1)">
                  <i class="fas fa-chevron-right"></i>
                </button>
              </div>
            </div>

            <div class="calendar-wrapper">
              <!-- 日历网格 -->
              <div class="calendar-grid">
                <div class="weekdays">
                  <div class="weekday sun">日</div>
                  <div class="weekday">一</div>
                  <div class="weekday">二</div>
                  <div class="weekday">三</div>
                  <div class="weekday">四</div>
                  <div class="weekday">五</div>
                  <div class="weekday sat">六</div>
                </div>

                <div class="days-grid" id="daysGrid">
                  <template v-for="(day, index) in calendarDays" :key="index">
                    <div v-if="day.empty" class="day-cell empty"></div>
                    <div
                      v-else
                      class="day-cell"
                      :class="{
                        'today': day.isToday,
                        'has-movie': day.hasMovie,
                        'no-movie': !day.hasMovie,
                        'selected': day.date === selectedDate
                      }"
                      @click="day.hasMovie && selectDate(day.date)"
                    >
                      <div v-if="day.isToday" class="day-dot"></div>
                      <div class="day-number">{{ day.date }}</div>
                    </div>
                  </template>
                </div>
              </div>

              <!-- 电影展示面板 -->
              <div class="movie-display-panel">
                <div class="movie-display-container" id="movieDisplayContainer">
                  <div v-if="currentMovies.length === 0" class="no-movies" id="noMovies">
                    <i class="fas fa-film"></i>
                    <p>请选择日期查看上映影片</p>
                  </div>
                  <template v-else>
                    <div class="movie-display-item">
                      <div class="movie-display-poster" @mouseenter="showMovieHover($event, currentMovies[currentMovieIndex])" @mouseleave="hideMovieHover">
                        <img :src="getImageUrl(currentMovies[currentMovieIndex]?.coverImage)" :alt="currentMovies[currentMovieIndex]?.title">
                        <div class="movie-hover-info">
                          <div><strong>导演：</strong>{{ currentMovies[currentMovieIndex]?.director || '未知' }}</div>
                          <div><strong>主演：</strong>{{ currentMovies[currentMovieIndex]?.actors || '未知' }}</div>
                          <div><strong>类型：</strong>{{ currentMovies[currentMovieIndex]?.type || '未知' }}</div>
                          <div><strong>地区：</strong>{{ currentMovies[currentMovieIndex]?.area || '未知' }}</div>
                          <div><strong>片长：</strong>{{ currentMovies[currentMovieIndex]?.duration || 0 }}分钟</div>
                        </div>
                      </div>
                      <div class="movie-display-info">
                        <div class="movie-display-title">{{ currentMovies[currentMovieIndex]?.title }}</div>
                        <div class="movie-display-rating">
                          <div class="rating-stars" v-html="generateStarRating(currentMovies[currentMovieIndex]?.wantToWatch || 0)"></div>
                          <span class="rating-text">{{ (currentMovies[currentMovieIndex]?.wantToWatch || 0).toLocaleString() }}人想看</span>
                        </div>
                      </div>
                    </div>
                  </template>
                </div>

                <div class="movie-navigation">
                  <button class="nav-arrow prev-movie" :class="{ disabled: currentMovieIndex === 0 }" @click="showPrevMovie">
                    <i class="fas fa-chevron-left"></i>
                  </button>
                  <div class="movie-date-info">
                    <div class="selected-date">{{ currentYear }}年{{ currentMonth }}月{{ selectedDay }}日</div>
                    <div class="movie-count">{{ currentMovies.length }}部影片</div>
                  </div>
                  <button class="nav-arrow next-movie" :class="{ disabled: currentMovieIndex >= currentMovies.length - 1 }" @click="showNextMovie">
                    <i class="fas fa-chevron-right"></i>
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 右侧侧边栏：口碑榜 + 今日票房 + 最受期待 -->
        <div class="content-side">
          <!-- 口碑榜 -->
          <div class="ranking-box">
            <h2 class="yellow-text section-title">口碑榜</h2>
            <ul class="ranking-list">
              <li v-for="(movie, index) in rankingList" :key="movie.id" class="ranking-item">
                <router-link :to="`/movie/detail/${movie.id}`">
                  <span class="rank-num" :class="{ 'top-3': index < 3 }">{{ index + 1 }}</span>
                  <span class="rank-name" :title="movie.title">{{ movie.title }}</span>
                  <span class="rank-score">{{ movie.rating }}</span>
                </router-link>
              </li>
            </ul>
          </div>

          <!-- 今日票房 -->
          <div class="ranking-box" style="margin-top: 30px;">
            <h2 class="gold-text section-title">今日票房</h2>
            <ul class="box-office-sidebar">
              <li v-for="(movie, index) in topBoxOfficeToday" :key="movie.id" class="box-office-sidebar-item">
                <router-link :to="`/movie/detail/${movie.id}`">
                  <span class="rank-num" :class="{ 'top-3': index < 3 }">{{ index + 1 }}</span>
                  <span class="rank-name" :title="movie.title">{{ movie.title }}</span>
                  <span class="rank-score">{{ movie.boxOffice }} 万</span>
                </router-link>
              </li>
            </ul>
            <a href="#" class="more-btn">查看更多</a>
          </div>

          <!-- 最受期待 -->
          <div class="ranking-box" style="margin-top: 30px;">
            <h2 class="blue-text section-title">最受期待</h2>
            <ul class="ranking-list">
              <li v-for="(movie, index) in mostExpectedMovies" :key="movie.id" class="ranking-item">
                <router-link :to="`/movie/detail/${movie.id}`">
                  <span class="rank-num" :class="{ 'top-3': index < 3 }">{{ index + 1 }}</span>
                  <span class="rank-name" :title="movie.title">{{ movie.title }}</span>
                  <span class="rank-expect">{{ movie.wantToWatch }}人想看</span>
                </router-link>
              </li>
            </ul>
            <a href="#" class="more-btn">全部&gt;</a>
          </div>
        </div>
      </div>
    </div>

    <!-- 鼠标悬停详细信息弹窗 -->
    <div class="movie-hover-card" id="movieHoverCard"></div>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import { movieApi, cinemaApi } from '@/api'
import dayjs from 'dayjs'
import axios from 'axios'

// 卡片轮播相关
const bannerMovies = ref([])
const currentSlide = ref(0)
let autoPlayTimer = null

const getCardClass = (index) => {
  const len = bannerMovies.value.length
  if (len === 0) return ''
  const diff = (index - currentSlide.value + len) % len
  if (diff === 0) return 'active'
  if (diff === 1 || (diff < -1 && len <= 3)) return 'next'
  if (diff === len - 1 || (diff > 1 && len <= 3)) return 'prev'
  return 'hidden'
}

const getZIndex = (index) => {
  const cls = getCardClass(index)
  if (cls === 'active') return 10
  if (cls === 'prev' || cls === 'next') return 5
  return 0
}

const nextSlide = () => {
  currentSlide.value = (currentSlide.value + 1) % bannerMovies.value.length
  resetAutoPlay()
}

const prevSlide = () => {
  currentSlide.value = (currentSlide.value - 1 + bannerMovies.value.length) % bannerMovies.value.length
  resetAutoPlay()
}

const goToSlide = (index) => { currentSlide.value = index; resetAutoPlay() }
const startAutoPlay = () => { autoPlayTimer = setInterval(() => { nextSlide() }, 4000) }
const pauseAutoPlay = () => { clearInterval(autoPlayTimer) }
const resumeAutoPlay = () => { startAutoPlay() }
const resetAutoPlay = () => { clearInterval(autoPlayTimer); startAutoPlay() }

// 电影数据
const nowShowingMovies = ref([])
const upcomingMovies = ref([])
const rankingList = ref([])
const topBoxOfficeToday = ref([])
const mostExpectedMovies = ref([])

// 日历相关
const currentYear = ref(new Date().getFullYear())
const currentMonth = ref(new Date().getMonth() + 1)
const todayDate = ref(new Date().getDate())
const selectedDate = ref(null)
const selectedDay = ref(todayDate.value)
const currentMovies = ref([])
const currentMovieIndex = ref(0)
const calendarDays = ref([])
const daysWithMovies = ref([])

const formatDate = (date) => {
  return date ? dayjs(date).format('YYYY-MM-DD') : ''
}

const getImageUrl = (url) => {
  if (!url) return 'https://via.placeholder.com/200x280?text=No+Image'
  if (url.startsWith('http')) return url
  if (url.startsWith('static/images/')) return '/' + url
  if (url.startsWith('/static/images/')) return url
  return '/static/images/' + url
}

const handleImageError = (e) => {
  e.target.src = 'https://via.placeholder.com/200x280?text=No+Image'
}

// 生成日历
const generateCalendar = (year, month) => {
  const days = []
  const firstDay = new Date(year, month - 1, 1)
  const lastDay = new Date(year, month, 0)
  const daysInMonth = lastDay.getDate()
  const firstDayIndex = firstDay.getDay()
  const today = new Date()
  const isCurrentMonth = year === today.getFullYear() && month === today.getMonth() + 1

  // 填充空白单元格
  for (let i = 0; i < firstDayIndex; i++) {
    days.push({ empty: true })
  }

  // 填充本月日期
  for (let day = 1; day <= daysInMonth; day++) {
    const isToday = isCurrentMonth && day === today.getDate()
    const hasMovie = daysWithMovies.value.includes(day)
    days.push({
      date: day,
      empty: false,
      isToday,
      hasMovie
    })
  }

  calendarDays.value = days
}

// 加载日历数据（使用原始JSP的API格式）
const loadCalendar = async () => {
  const year = parseInt(document.getElementById('yearSelect')?.value || currentYear.value)
  const month = parseInt(document.getElementById('monthSelect')?.value || currentMonth.value)
  
  currentYear.value = year
  currentMonth.value = month

  const monthStr = `${year}-${month.toString().padStart(2, '0')}`

  try {
    const res = await axios.get('/api/calendar', {
      params: {
        action: 'monthly',
        month: monthStr
      }
    })
    
    daysWithMovies.value = res.data.data.daysWithMovies || []
    
    // 默认选择今天（如果是当前月份的话）
    const today = new Date()
    if (year === today.getFullYear() && month === today.getMonth() + 1) {
      selectedDay.value = today.getDate()
      if (daysWithMovies.value.includes(today.getDate())) {
        selectDate(today.getDate())
      } else if (daysWithMovies.value.length > 0) {
        selectedDay.value = daysWithMovies.value[0]
        selectDate(daysWithMovies.value[0])
      }
    } else if (daysWithMovies.value.length > 0) {
      selectedDay.value = daysWithMovies.value[0]
      selectDate(daysWithMovies.value[0])
    }
  } catch (error) {
    console.error('加载日历数据失败:', error)
  }

  generateCalendar(year, month)
}

// 选择日期
const selectDate = async (day) => {
  selectedDay.value = day
  selectedDate.value = day

  const monthStr = `${currentYear.value}-${currentMonth.value.toString().padStart(2, '0')}`
  const dayStr = day.toString().padStart(2, '0')
  const dateStr = `${monthStr}-${dayStr}`

  try {
    const res = await axios.get('/api/calendar', {
      params: {
        action: 'daily',
        date: dateStr
      }
    })
    currentMovies.value = res.data.data.movies || []
    currentMovieIndex.value = 0
  } catch (error) {
    console.error('加载电影数据失败:', error)
    currentMovies.value = []
    currentMovieIndex.value = 0
  }
}

// 切换电影
const showPrevMovie = () => {
  if (currentMovieIndex.value > 0) {
    currentMovieIndex.value--
  }
}

const showNextMovie = () => {
  if (currentMovieIndex.value < currentMovies.value.length - 1) {
    currentMovieIndex.value++
  }
}

// 生成星星评分
const generateStarRating = (wantToWatch) => {
  let stars = 0
  if (wantToWatch > 8000) stars = 5
  else if (wantToWatch > 6000) stars = 4
  else if (wantToWatch > 4000) stars = 3
  else if (wantToWatch > 2000) stars = 2
  else if (wantToWatch > 0) stars = 1

  let starsHTML = ''
  for (let i = 0; i < 5; i++) {
    if (i < stars) {
      starsHTML += '<i class="fas fa-star filled"></i>'
    } else {
      starsHTML += '<i class="far fa-star"></i>'
    }
  }
  return starsHTML
}

// 显示/隐藏电影悬停信息
const showMovieHover = (event, movie) => {
  const hoverCard = document.getElementById('movieHoverCard')
  if (!hoverCard || !movie) return

  let html = '<div class="hover-poster">'
  html += `<img src="${getImageUrl(movie.coverImage)}" alt="${movie.title}" onerror="this.src='https://via.placeholder.com/320x180?text=No+Image'">`
  html += '</div>'
  html += `<div class="hover-title">${movie.title}</div>`
  
  if (movie.englishTitle) {
    html += `<div class="hover-subtitle">${movie.englishTitle}</div>`
  }
  
  html += '<div class="hover-info">'
  html += `<div><strong>导演：</strong>${movie.director || '未知'}</div>`
  html += `<div><strong>主演：</strong>${movie.actors || '未知'}</div>`
  html += `<div><strong>类型：</strong>${movie.type || '未知'}</div>`
  html += `<div><strong>地区：</strong>${movie.area || '未知'}</div>`
  html += `<div><strong>片长：</strong>${movie.duration || 0}分钟</div>`
  html += '</div>'
  html += '<div class="hover-rating">'
  html += `<div class="rating-stars">${generateStarRating(movie.wantToWatch || 0)}</div>`
  html += `<div class="rating-score">${(movie.wantToWatch || 0).toLocaleString()}人想看</div>`
  html += '</div>'

  hoverCard.innerHTML = html

  const rect = event.target.getBoundingClientRect()
  hoverCard.style.left = `${rect.right + 10}px`
  hoverCard.style.top = `${rect.top}px`
  hoverCard.style.display = 'block'
}

const hideMovieHover = () => {
  const hoverCard = document.getElementById('movieHoverCard')
  if (hoverCard) {
    hoverCard.style.display = 'none'
  }
}

// 月份切换
const changeMonth = (delta) => {
  let newMonth = currentMonth.value + delta
  let newYear = currentYear.value

  if (newMonth < 1) {
    newMonth = 12
    newYear--
  } else if (newMonth > 12) {
    newMonth = 1
    newYear++
  }

  const yearSelect = document.getElementById('yearSelect')
  const monthSelect = document.getElementById('monthSelect')
  if (yearSelect) yearSelect.value = newYear
  if (monthSelect) monthSelect.value = newMonth

  loadCalendar()
}

// 加载数据
const loadData = async () => {
  try {
    const res = await movieApi.getIndexData()
    bannerMovies.value = res.data.bannerMovies || []
    nowShowingMovies.value = res.data.nowShowingMovies || []
    upcomingMovies.value = res.data.upcomingMovies || []
    rankingList.value = res.data.rankingList || []
    topBoxOfficeToday.value = res.data.topBoxOfficeToday || []
    mostExpectedMovies.value = res.data.mostExpectedMovies || []
    
    // 初始化日历数据
    daysWithMovies.value = res.data.daysWithMovies || []
  } catch (error) {
    console.error('加载首页数据失败:', error)
  }
}

onMounted(() => {
  loadData()
  
  // 初始化日历
  loadCalendar()

  // 自动轮播（数据加载完成后在 loadData 中启动）
  if (bannerMovies.value.length > 0) {
    startAutoPlay()
  }

  // 点击外部关闭悬停卡片
  document.addEventListener('click', (e) => {
    if (!e.target.closest('.movie-display-poster')) {
      hideMovieHover()
    }
  })
})
</script>

<style scoped>
</style>
