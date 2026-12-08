<template>
  <div class="main-content-wrapper">
    <!-- 电影状态切换栏 -->
    <div class="movie-status-bar">
      <div class="status-bar-container">
        <a 
          href="#" 
          class="status-tab" 
          :class="{ active: status === 'now' }"
          @click.prevent="status = 'now'; loadMovies()"
        >
          <i class="fa-solid fa-film"></i> 正在热映
        </a>
        <a 
          href="#" 
          class="status-tab" 
          :class="{ active: status === 'upcoming' }"
          @click.prevent="status = 'upcoming'; loadMovies()"
        >
          <i class="fa-solid fa-clock"></i> 即将上映
        </a>
      </div>
    </div>

    <!-- 主内容区 -->
    <div class="maoyan-container">
      <!-- 筛选区域 -->
      <div class="maoyan-filter-wrapper">
        <div class="filter-left">
          <!-- 类型筛选 -->
          <div class="filter-group">
            <span class="filter-label">类型：</span>
            <div class="filter-options">
              <span
                v-for="type in types"
                :key="type"
                class="option-item"
                :class="{ active: selectedType === type }"
                @click="selectedType = type; loadMovies()"
              >
                {{ type }}
              </span>
            </div>
          </div>
          <!-- 区域筛选 -->
          <div class="filter-group">
            <span class="filter-label">区域：</span>
            <div class="filter-options">
              <span
                v-for="area in areas"
                :key="area"
                class="option-item"
                :class="{ active: selectedArea === area }"
                @click="selectedArea = area; loadMovies()"
              >
                {{ area }}
              </span>
            </div>
          </div>
          <!-- 年代筛选 -->
          <div class="filter-group">
            <span class="filter-label">年代：</span>
            <div class="filter-options">
              <span
                v-for="year in years"
                :key="year"
                class="option-item"
                :class="{ active: selectedYear === year }"
                @click="selectedYear = year; loadMovies()"
              >
                {{ year }}
              </span>
            </div>
          </div>
        </div>
        <!-- 排序区域 -->
        <div class="filter-right">
          <span class="filter-label">排序：</span>
          <label class="sort-radio">
            <input 
              type="radio" 
              name="sort" 
              value="rating" 
              :checked="selectedSort === 'rating'"
              @change="selectedSort = 'rating'; loadMovies()"
            >
            <span>按评分排序</span>
          </label>
          <label class="sort-radio">
            <input 
              type="radio" 
              name="sort" 
              value="date" 
              :checked="selectedSort === 'date'"
              @change="selectedSort = 'date'; loadMovies()"
            >
            <span>按时间排序</span>
          </label>
        </div>
      </div>

      <!-- 电影卡片 -->
      <div class="maoyan-movie-grid">
        <div v-for="movie in movies" :key="movie.id" class="movie-item">
          <router-link :to="`/movie/detail/${movie.id}`" class="movie-card">
            <img 
              :src="getImageUrl(movie.coverImage)" 
              :alt="movie.title"
              @error="handleImageError"
            >
            <!-- 悬停时显示的信息层 -->
            <div class="movie-hover-info">
              <div class="movie-hover-content">
                <h3 class="hover-movie-title">{{ movie.title }}</h3>
                <div class="hover-movie-type">
                  <span v-for="(t, idx) in movie.type?.split('/')" :key="idx">{{ t }}</span>
                </div>
                <div class="hover-movie-actors">
                  主演：{{ movie.actors || '未知' }}
                </div>
                <div class="hover-movie-release">
                  <i class="fa-solid fa-calendar"></i>
                  上映时间：{{ movie.releaseDate ? formatDate(movie.releaseDate) : '待定' }}
                </div>
                <div class="hover-movie-rating">
                  <template v-if="movie.rating && movie.rating > 0">
                    <i class="fa-solid fa-star"></i> {{ movie.rating }}
                  </template>
                  <template v-else>
                    <i class="fa-regular fa-star"></i> 暂无评分
                  </template>
                </div>
              </div>
            </div>
          </router-link>

          <!-- 卡片下方的电影信息 -->
          <div class="movie-info-below">
            <h3 class="movie-title">{{ movie.title }}</h3>
            <div class="movie-rating" :class="{ 'no-rating': !movie.rating || movie.rating <= 0 }">
              <template v-if="movie.rating && movie.rating > 0">
                <i class="fa-solid fa-star"></i> {{ movie.rating }}
              </template>
              <template v-else>
                <i class="fa-regular fa-star"></i> 暂无评分
              </template>
            </div>
          </div>
        </div>
      </div>

      <!-- 分页组件 -->
      <div class="maoyan-pagination">
        <a 
          v-if="pageNum > 1"
          href="#"
          class="page-btn prev-btn"
          @click.prevent="pageNum--; loadMovies()"
        >上一页</a>
        <span class="page-info">
          第 {{ pageNum }} 页 / 共 {{ totalPages }} 页
        </span>
        <a 
          v-if="pageNum < totalPages"
          href="#"
          class="page-btn next-btn"
          @click.prevent="pageNum++; loadMovies()"
        >下一页</a>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { movieApi } from '@/api'
import dayjs from 'dayjs'

const route = useRoute()

const status = ref('now')
const selectedType = ref('全部')
const selectedArea = ref('全部')
const selectedYear = ref('全部')
const selectedSort = ref('rating')
const pageNum = ref(1)
const pageSize = 18

const movies = ref([])
const total = ref(0)
const totalPages = ref(1)

const types = ['全部', '爱情', '喜剧', '动作', '科幻', '动画', '剧情', '悬疑', '犯罪']
const areas = ['全部', '中国大陆', '美国', '韩国', '日本', '中国香港', '中国台湾', '泰国']
const years = ['全部', '2024', '2023', '2022', '2021', '2020', '2019', '2018及以前']

const formatDate = (date) => {
  return date ? dayjs(date).format('YYYY-MM-DD') : ''
}

const getImageUrl = (url) => {
  if (!url) return 'https://images.unsplash.com/photo-1489599809516-9827b6d1cf13?w=400&h=500&fit=crop'
  if (url.startsWith('http')) return url
  if (url.startsWith('static/images/')) return '/' + url
  if (url.startsWith('/static/images/')) return url
  return '/static/images/' + url
}

const handleImageError = (e) => {
  e.target.src = 'https://images.unsplash.com/photo-1489599809516-9827b6d1cf13?w=400&h=500&fit=crop'
}

const loadMovies = async () => {
  try {
    const res = await movieApi.getMovieList({
      pageNum: pageNum.value,
      pageSize,
      status: status.value,
      type: selectedType.value,
      area: selectedArea.value,
      year: selectedYear.value,
      sort: selectedSort.value
    })

    movies.value = res.data.list || []
    total.value = res.data.total || 0
    totalPages.value = Math.ceil(total.value / pageSize) || 1
  } catch (error) {
    console.error('加载电影列表失败:', error)
  }
}

onMounted(() => {
  if (route.query.status) {
    status.value = route.query.status
  }
  loadMovies()
})
</script>

<style scoped>
/* 主内容包装器 */
.main-content-wrapper {
  width: 100%;
  flex: 1;
}

/* 电影状态切换栏 */
.movie-status-bar {
  width: 100%;
  background: #ffffff;
  border-bottom: 1px solid rgba(0, 0, 0, 0.05);
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
  position: relative;
  z-index: 100;
}

.status-bar-container {
  width: 1400px;
  margin: 0 auto;
  display: flex;
  height: 60px;
  align-items: center;
  padding: 0 20px;
}

.status-tab {
  flex: 1;
  text-align: center;
  font-size: 18px;
  font-weight: 600;
  color: #666;
  height: 60px;
  line-height: 60px;
  transition: all 0.3s ease;
  position: relative;
  display: block;
}

.status-tab i {
  margin-right: 8px;
  font-size: 18px;
  color: #ff4d4f;
}

.status-tab.active {
  color: #ff4d4f;
  background: transparent;
}

.status-tab.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 60px;
  height: 3px;
  background: #ff4d4f;
  border-radius: 2px;
}

.status-tab:hover:not(.active) {
  color: #ff4d4f;
  background: rgba(255, 77, 79, 0.05);
}

/* 主容器 */
.maoyan-container {
  width: 1400px;
  margin: 0 auto;
  padding: 20px 20px 40px;
}

/* 筛选区域 */
.maoyan-filter-wrapper {
  background: #ffffff;
  padding: 30px;
  border-radius: 20px;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.08);
  margin-bottom: 30px;
  border: 1px solid rgba(0, 0, 0, 0.05);
}

.filter-left {
  margin-bottom: 20px;
}

.filter-group {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
}

.filter-label {
  font-size: 16px;
  color: #333;
  margin-right: 20px;
  font-weight: 600;
  min-width: 70px;
  letter-spacing: 1px;
}

.filter-options {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  flex: 1;
}

.option-item {
  font-size: 14px;
  color: #666;
  cursor: pointer;
  padding: 6px 16px;
  border-radius: 50px;
  transition: all 0.3s ease;
  border: 1px solid rgba(0, 0, 0, 0.1);
  background: #f8f9fa;
  display: inline-block;
}

.option-item.active {
  background: linear-gradient(135deg, #ff4d4f 0%, #ff7875 100%);
  color: #fff;
  border-color: transparent;
  box-shadow: 0 4px 12px rgba(255, 77, 79, 0.2);
  transform: translateY(-2px);
}

.option-item:hover:not(.active) {
  color: #ff4d4f;
  border-color: rgba(255, 77, 79, 0.3);
  background: #fff5f5;
  transform: translateY(-2px);
}

/* 排序区域 */
.filter-right {
  display: flex;
  align-items: center;
  padding-top: 20px;
  border-top: 1px solid rgba(0, 0, 0, 0.05);
}

.sort-radio {
  margin-left: 20px;
  font-size: 14px;
  color: #666;
  cursor: pointer;
  padding: 6px 14px;
  border-radius: 50px;
  transition: all 0.3s ease;
  background: #f8f9fa;
  border: 1px solid rgba(0, 0, 0, 0.1);
  display: inline-block;
}

.sort-radio input {
  margin-right: 6px;
  accent-color: #ff4d4f;
  transform: scale(1.1);
}

.sort-radio:hover {
  border-color: rgba(255, 77, 79, 0.3);
  color: #ff4d4f;
  background: #fff5f5;
}

/* 电影网格 */
.maoyan-movie-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 20px;
  margin-bottom: 40px;
}

/* 电影卡片容器 */
.movie-item {
  position: relative;
  width: 100%;
  margin-bottom: 15px;
}

/* 卡片本身 */
.movie-card {
  position: relative;
  width: 100%;
  aspect-ratio: 4/5;
  overflow: hidden;
  border-radius: 0;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  cursor: pointer;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  background: #f8f9fa;
  display: block;
}

.movie-card img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.6s ease;
}

/* 悬停效果 */
.movie-card:hover {
  transform: scale(1.06);
  box-shadow: 0 12px 30px rgba(0, 0, 0, 0.15);
  z-index: 10;
}

.movie-card:hover img {
  transform: scale(1.1);
}

/* 悬停时显示的信息层 */
.movie-hover-info {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: linear-gradient(180deg,
  rgba(0, 0, 0, 0) 20%,
  rgba(0, 0, 0, 0.95) 100%);
  opacity: 0;
  transition: opacity 0.4s ease;
  display: flex;
  flex-direction: column;
  justify-content: flex-end;
  padding: 16px;
  pointer-events: none;
}

.movie-card:hover .movie-hover-info {
  opacity: 1;
}

.movie-hover-content {
  transform: translateY(15px);
  transition: transform 0.4s ease 0.1s;
  color: #fff;
}

.movie-card:hover .movie-hover-content {
  transform: translateY(0);
}

/* 悬停信息样式 */
.hover-movie-title {
  font-size: 16px;
  font-weight: 700;
  line-height: 1.3;
  margin-bottom: 10px;
  color: #fff;
  text-shadow: 0 2px 10px rgba(0, 0, 0, 0.5);
}

/* 类型信息 */
.hover-movie-type {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.9);
  margin-bottom: 8px;
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}

.hover-movie-type span {
  padding: 2px 8px;
  background: rgba(255, 255, 255, 0.15);
  border-radius: 50px;
  backdrop-filter: blur(10px);
  font-size: 11px;
}

/* 演员信息 */
.hover-movie-actors {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.9);
  margin-bottom: 6px;
  line-height: 1.3;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

/* 上映时间 */
.hover-movie-release {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.9);
  margin-bottom: 8px;
  line-height: 1.3;
  display: flex;
  align-items: center;
}

.hover-movie-release i {
  margin-right: 4px;
  color: #ff4d4f;
  font-size: 11px;
}

/* 评分 */
.hover-movie-rating {
  font-size: 13px;
  color: #ff4d4f;
  font-weight: 700;
  display: flex;
  align-items: center;
}

.hover-movie-rating i {
  margin-right: 4px;
  font-size: 11px;
}

/* 卡片下方的电影信息 */
.movie-info-below {
  padding: 12px 5px 5px;
  text-align: center;
}

/* 电影标题 */
.movie-title {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin-bottom: 6px;
  line-height: 1.3;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  height: 40px;
}

/* 评分 */
.movie-rating {
  font-size: 13px;
  color: #ff4d4f;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
}

.movie-rating i {
  font-size: 12px;
  color: #ff4d4f;
}

.no-rating {
  color: #999;
  font-weight: normal;
}

.no-rating i {
  color: #999;
}

/* 分页组件 */
.maoyan-pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 20px;
  padding: 30px 0;
}

.page-btn {
  padding: 10px 24px;
  border: 2px solid rgba(0, 0, 0, 0.1);
  border-radius: 50px;
  font-size: 14px;
  font-weight: 600;
  color: #666;
  transition: all 0.3s ease;
  background: #f8f9fa;
  display: inline-block;
}

.page-btn:hover {
  border-color: #ff4d4f;
  color: #ff4d4f;
  background: #fff5f5;
  transform: translateY(-3px);
  box-shadow: 0 10px 20px rgba(255, 77, 79, 0.1);
}

.page-info {
  font-size: 14px;
  color: #666;
  font-weight: 500;
}

/* 响应式适配 */
@media (max-width: 1400px) {
  .status-bar-container,
  .maoyan-container {
    width: 95%;
  }

  .maoyan-movie-grid {
    grid-template-columns: repeat(5, 1fr);
    gap: 18px;
  }

  .status-tab {
    font-size: 16px;
  }

  .status-tab i {
    font-size: 16px;
  }
}

@media (max-width: 1200px) {
  .maoyan-movie-grid {
    grid-template-columns: repeat(4, 1fr);
    gap: 16px;
  }
  .movie-title {
    font-size: 13px;
    height: 36px;
  }
  .movie-rating {
    font-size: 12px;
  }
}

@media (max-width: 992px) {
  .maoyan-movie-grid {
    grid-template-columns: repeat(3, 1fr);
    gap: 15px;
  }
  .filter-group {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  .filter-label {
    margin-right: 0;
  }
  .movie-title {
    font-size: 12px;
    height: 34px;
  }
  .movie-rating {
    font-size: 11px;
  }
}

@media (max-width: 768px) {
  .movie-status-bar {
    height: 50px;
  }

  .status-bar-container {
    height: 50px;
  }

  .status-tab {
    font-size: 14px;
    height: 50px;
    line-height: 50px;
  }

  .status-tab i {
    font-size: 14px;
    margin-right: 5px;
  }

  .maoyan-movie-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }

  .movie-title {
    font-size: 11px;
    height: 32px;
  }
  .movie-info-below {
    padding: 8px 5px 5px;
  }
}

@media (max-width: 576px) {
  .maoyan-movie-grid {
    grid-template-columns: 1fr;
    gap: 15px;
    max-width: 220px;
    margin: 0 auto 40px;
  }
  .movie-item {
    max-width: 200px;
    margin: 0 auto;
  }
  .movie-title {
    font-size: 12px;
    height: auto;
  }
  .movie-card {
    aspect-ratio: 2/3;
  }
}
</style>