<template>
  <div class="search-container">
    <!-- 搜索条件栏 -->
    <div class="search-header">
      <div class="search-condition">
        <span class="search-keyword">
          搜索关键词：<strong>{{ displayKeyword || '全部影片' }}</strong>
        </span>
        <span class="search-count">找到 {{ total }} 部影片</span>
      </div>
      <!-- 排序切换 -->
      <div class="sort-control">
        <label>排序：</label>
        <div class="sort-buttons">
          <span :class="['sort-btn', { active: sort === 'status' || sort === '' }]" @click="changeSort('status')">
            <i class="fa-solid fa-film"></i> 按状态
          </span>
          <span :class="['sort-btn', { active: sort === 'rating' }]" @click="changeSort('rating')">
            <i class="fa-solid fa-star"></i> 按评分
          </span>
          <span :class="['sort-btn', { active: sort === 'date' }]" @click="changeSort('date')">
            <i class="fa-solid fa-calendar"></i> 按日期
          </span>
        </div>
      </div>
    </div>

    <!-- 电影列表 -->
    <div class="movie-list">
      <div class="empty-result" v-if="hasSearched && movies.length === 0">
        <i class="fa-solid fa-search-minus"></i>
        <p>没有找到相关影片</p>
        <router-link to="/" class="back-home">返回首页</router-link>
      </div>

      <div class="movie-grid">
        <div v-for="movie in movies" :key="movie.id" class="movie-card">
          <!-- 电影封面 -->
          <div class="movie-poster">
            <img :src="getImageUrl(movie.coverImage)" :alt="movie.title" @error="handleImageError($event)">
            <!-- 状态标签 -->
            <div class="movie-tag">
              <span class="tag now-showing" v-if="movie.isNowShowing === 1">正在热映</span>
              <span class="tag upcoming" v-else-if="movie.isUpcoming === 1">即将上映</span>
            </div>
            <!-- 评分 -->
            <div class="movie-rating">
              <i class="fa-solid fa-star"></i>
              <span>{{ movie.rating && movie.rating > 0 ? movie.rating : '暂无评分' }}</span>
            </div>
          </div>
          <!-- 电影信息 -->
          <div class="movie-info">
            <h3 class="movie-title" :title="movie.title">{{ movie.title }}</h3>
            <p class="movie-meta">
              <span class="movie-type">{{ movie.type || '未知' }}</span>
              <span class="movie-area">{{ movie.area || '未知' }}</span>
              <span class="movie-duration">{{ movie.duration || 0 }}分钟</span>
            </p>
            <p class="movie-actors">
              <i class="fa-solid fa-user"></i> 导演：{{ movie.director || '未知' }}
            </p>
            <p class="movie-actors">
              <i class="fa-solid fa-users"></i> 主演：{{ movie.actors || '未知' }}
            </p>
            <p class="movie-date">
              <i class="fa-solid fa-calendar-alt"></i>
              {{ formatDate(movie.releaseDate) }}
            </p>
          </div>
          <!-- 操作按钮 -->
          <div class="movie-actions">
            <router-link :to="'/movie/detail/' + movie.id" class="detail-btn">
              <i class="fa-solid fa-info-circle"></i> 详情
            </router-link>
            <router-link v-if="movie.isNowShowing === 1" :to="'/cinema/select/' + movie.id" class="buy-btn">
              <i class="fa-solid fa-ticket-alt"></i> 购票
            </router-link>
          </div>
        </div>
      </div>
    </div>

    <!-- 分页控件 -->
    <div class="pagination-container" v-if="total > 0">
      <nav class="pagination">
        <ul class="pagination-list">
          <!-- 上一页 -->
          <li :class="['page-item', { disabled: pageNum === 1 }]">
            <a href="javascript:void(0)" class="page-link" @click="changePage(pageNum - 1)">
              <i class="fa-solid fa-chevron-left"></i>
            </a>
          </li>

          <!-- 页码 -->
          <li
            v-for="p in displayedPages"
            :key="p"
            :class="['page-item', { active: p === pageNum }]"
          >
            <a href="javascript:void(0)" class="page-link" @click="changePage(p)">{{ p }}</a>
          </li>

          <!-- 下一页 -->
          <li :class="['page-item', { disabled: pageNum === pages }]">
            <a href="javascript:void(0)" class="page-link" @click="changePage(pageNum + 1)">
              <i class="fa-solid fa-chevron-right"></i>
            </a>
          </li>
        </ul>
        <div class="page-info">
          第 {{ pageNum }}/{{ pages }} 页，共 {{ total }} 条
        </div>
      </nav>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch, onUnmounted } from 'vue'
import { useRoute } from 'vue-router'
import { movieApi } from '@/api'

const route = useRoute()

const keyword = ref('')
const displayKeyword = ref('')
const sort = ref('status')
const pageNum = ref(1)
const pageSize = ref(18)

const movies = ref([])
const total = ref(0)
const pages = ref(0)
const hasSearched = ref(false)
const isLoading = ref(false)
let debounceTimer = null

// 显示的页码
const displayedPages = computed(() => {
  const result = []
  const start = Math.max(1, pageNum.value - 2)
  const end = Math.min(pages.value, pageNum.value + 2)
  for (let i = start; i <= end; i++) {
    result.push(i)
  }
  return result
})

// 图片处理
const getImageUrl = (url) => {
  if (!url) return '/static/images/default_movie.png'
  if (url.startsWith('http://') || url.startsWith('https://')) return url
  if (url.startsWith('/')) return url
  // 如果路径既不是http开头也不是/开头，添加前缀
  return '/' + url
}

const handleImageError = (e) => {
  e.target.src = '/static/images/default_movie.png'
}

// 日期格式化
const formatDate = (dateStr) => {
  if (!dateStr) return '未知'
  const date = new Date(dateStr)
  return date.getFullYear() + '-' +
    String(date.getMonth() + 1).padStart(2, '0') + '-' +
    String(date.getDate()).padStart(2, '0')
}

// 防抖加载数据
const debounceLoadData = () => {
  if (debounceTimer) {
    clearTimeout(debounceTimer)
  }
  debounceTimer = setTimeout(() => {
    loadData()
  }, 300)
}

// 加载数据
const loadData = async () => {
  if (isLoading.value) return
  
  isLoading.value = true
  try {
    let res
    if (keyword.value && keyword.value.trim()) {
      res = await movieApi.searchMovies({
        pageNum: pageNum.value,
        pageSize: pageSize.value,
        keyword: keyword.value,
        sort: sort.value
      })
    } else {
      res = await movieApi.getMovieList({
        pageNum: pageNum.value,
        pageSize: pageSize.value,
        status: 'now',
        type: '全部',
        area: '全部',
        year: '全部',
        sort: sort.value
      })
    }

    if (res && res.code === 200) {
      movies.value = res.data.list || []
      total.value = res.data.total || 0
      pages.value = res.data.pages || Math.ceil((res.data.total || 0) / pageSize.value)
    } else {
      movies.value = []
      total.value = 0
      pages.value = 0
    }
    hasSearched.value = true
  } catch (error) {
    console.error('搜索失败:', error)
    movies.value = []
    total.value = 0
    pages.value = 0
    hasSearched.value = true
  } finally {
    isLoading.value = false
  }
}

// 切换排序
const changeSort = (newSort) => {
  if (sort.value === newSort) return
  sort.value = newSort
  pageNum.value = 1
  debounceLoadData()
}

// 切换页码
const changePage = (page) => {
  if (page < 1 || page > pages.value || page === pageNum.value) return
  pageNum.value = page
  debounceLoadData()
  // 禁用平滑滚动，避免闪烁
  window.scrollTo(0, 0)
}

// 处理路由参数变化
const handleKeywordChange = (newKeyword) => {
  const trimmedKeyword = (newKeyword || '').trim()
  if (trimmedKeyword === keyword.value) return
  
  keyword.value = trimmedKeyword
  displayKeyword.value = trimmedKeyword
  pageNum.value = 1
  debounceLoadData()
}

// 监听路由参数变化
watch(() => route.query.keyword, handleKeywordChange, { immediate: false })

onMounted(() => {
  // 初始化时设置滚动恢复为手动模式，避免浏览器自动恢复滚动位置导致闪烁
  if ('scrollRestoration' in window.history) {
    window.history.scrollRestoration = 'manual'
  }
  
  // 设置初始关键词
  const initialKeyword = (route.query.keyword || '').trim()
  if (initialKeyword) {
    keyword.value = initialKeyword
    displayKeyword.value = initialKeyword
  }
  
  // 加载初始数据
  loadData()
})

onUnmounted(() => {
  // 清理防抖定时器
  if (debounceTimer) {
    clearTimeout(debounceTimer)
  }
})
</script>

<style scoped>
/* 搜索结果容器 */
.search-container {
  max-width: 1400px;
  margin: 30px auto;
  padding: 0 20px;
}

/* 搜索头部（条件+排序） */
.search-header {
  background-color: #fff;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
}

.search-condition {
  display: flex;
  align-items: center;
  gap: 16px;
}

.search-keyword {
  font-size: 16px;
  color: #333;
}

.search-keyword strong {
  color: #ff4d4f;
}

.search-count {
  font-size: 14px;
  color: #999;
}

/* 排序控件 */
.sort-control {
  display: flex;
  align-items: center;
  gap: 12px;
}

.sort-control label {
  font-size: 14px;
  color: #666;
}

.sort-buttons {
  display: flex;
  gap: 8px;
}

.sort-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  border: 1px solid #e5e6eb;
  border-radius: 20px;
  font-size: 14px;
  transition: all 0.3s ease;
  cursor: pointer;
}

.sort-btn i {
  font-size: 12px;
}

.sort-btn.active {
  background-color: #ff4d4f;
  color: #fff;
  border-color: #ff4d4f;
}

.sort-btn:not(.active):hover {
  border-color: #ff4d4f;
  color: #ff4d4f;
}

/* 电影列表 */
.movie-list {
  background-color: #fff;
  border-radius: 8px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

/* 空结果 */
.empty-result {
  text-align: center;
  padding: 80px 0;
  color: #999;
}

.empty-result i {
  font-size: 64px;
  margin-bottom: 16px;
  color: #e5e6eb;
}

.empty-result p {
  font-size: 18px;
  margin-bottom: 24px;
}

.back-home {
  display: inline-block;
  padding: 8px 24px;
  border: 1px solid #ff4d4f;
  border-radius: 20px;
  color: #ff4d4f;
  transition: all 0.3s ease;
  text-decoration: none;
}

.back-home:hover {
  background-color: #ff4d4f;
  color: #fff;
}

/* 电影网格布局 */
.movie-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 24px;
}

/* 电影卡片 */
.movie-card {
  background-color: #fff;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
}

.movie-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

/* 电影海报 */
.movie-poster {
  position: relative;
  aspect-ratio: 2/3;
  overflow: hidden;
  background-color: #f5f5f5;
}

.movie-poster img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.movie-card:hover .movie-poster img {
  transform: scale(1.05);
}

/* 状态标签 */
.movie-tag {
  position: absolute;
  top: 12px;
  left: 12px;
  z-index: 1;
}

.tag {
  display: inline-block;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
}

.now-showing {
  background-color: #ff4d4f;
  color: #fff;
}

.upcoming {
  background-color: #1890ff;
  color: #fff;
}

/* 评分 */
.movie-rating {
  position: absolute;
  bottom: 12px;
  right: 12px;
  background-color: rgba(0, 0, 0, 0.7);
  color: #ffd700;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 14px;
  font-weight: bold;
  display: flex;
  align-items: center;
  gap: 4px;
}

/* 电影信息 */
.movie-info {
  padding: 16px;
}

.movie-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 8px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.movie-meta {
  font-size: 12px;
  color: #666;
  margin-bottom: 8px;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.movie-meta span {
  margin-right: 8px;
}

.movie-actors {
  font-size: 12px;
  color: #999;
  margin-bottom: 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.movie-date {
  font-size: 12px;
  color: #999;
  margin-top: 8px;
}

/* 操作按钮 */
.movie-actions {
  padding: 0 16px 16px;
  display: flex;
  gap: 8px;
}

.detail-btn {
  flex: 1;
  text-align: center;
  padding: 6px 0;
  border: 1px solid #e5e6eb;
  border-radius: 4px;
  font-size: 14px;
  transition: all 0.3s ease;
  text-decoration: none;
  color: #333;
}

.detail-btn:hover {
  border-color: #ff4d4f;
  color: #ff4d4f;
}

.buy-btn {
  flex: 1;
  text-align: center;
  padding: 6px 0;
  background-color: #ff4d4f;
  color: #fff;
  border-radius: 4px;
  font-size: 14px;
  transition: all 0.3s ease;
  text-decoration: none;
}

.buy-btn:hover {
  background-color: #ff3333;
}

/* 分页控件 */
.pagination-container {
  margin-top: 32px;
  text-align: center;
}

.pagination {
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.pagination-list {
  display: flex;
  gap: 4px;
  list-style: none;
  margin: 0;
  padding: 0;
}

.page-item {
  display: flex;
}

.page-link {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  border: 1px solid #e5e6eb;
  border-radius: 4px;
  font-size: 14px;
  transition: all 0.3s ease;
  text-decoration: none;
  color: #333;
  cursor: pointer;
}

.page-item.active .page-link {
  background-color: #ff4d4f;
  color: #fff;
  border-color: #ff4d4f;
}

.page-item.disabled .page-link {
  color: #ccc;
  cursor: not-allowed;
  pointer-events: none;
}

.page-item:not(.active):not(.disabled) .page-link:hover {
  border-color: #ff4d4f;
  color: #ff4d4f;
}

.page-info {
  margin-left: 16px;
  font-size: 14px;
  color: #666;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .movie-grid {
    grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
    gap: 16px;
  }

  .movie-info {
    padding: 12px;
  }

  .movie-title {
    font-size: 14px;
  }

  .pagination {
    flex-wrap: wrap;
    justify-content: center;
  }
}
</style>