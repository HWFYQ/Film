<template>
  <div class="cinema-select-page">
    <!-- Banner区域 -->
    <div class="banner" :style="{ backgroundImage: `url(${getImageUrl(movie?.coverImage)})` }">
      <div class="banner-mask">
        <div class="banner-content">
          <div class="banner-poster">
            <img :src="getImageUrl(movie?.coverImage)" :alt="movie?.title" @error="handleImageError">
          </div>
          <div class="banner-info">
            <div class="info-top">
              <h1 class="movie-name">{{ movie?.title }}</h1>
              <div class="movie-ename">{{ movie?.englishTitle || '暂无英文标题' }}</div>
              <div class="movie-detail-item">{{ movie?.type }}</div>
              <div class="movie-detail-item">{{ movie?.area }} / {{ movie?.duration }}分钟</div>
              <div class="movie-detail-item">
                {{ formatDate(movie?.releaseDate) }}
                <span :class="['movie-status', currentStatus]">{{ statusText }}</span>
              </div>
              <div class="movie-detail-item">导演：{{ movie?.director || '暂无信息' }}</div>
              <div class="movie-detail-item">主演：{{ movie?.actors || '暂无信息' }}</div>
            </div>
            <div class="bottom-container">
              <div class="action-buttons">
                <div class="btn-row">
                  <span :class="['btn-action btn-wish', { active: isWished }]" @click="handleToggleWish">
                    <i :class="isWished ? 'fas fa-heart' : 'far fa-heart'" :style="{ color: isWished ? '#ef4238' : '' }"></i> {{ isWished ? '已想看' : '想看' }}
                  </span>
                  <span class="btn-action btn-score" @click="scrollToTop">
                    <i class="far fa-star"></i> 评分
                  </span>
                </div>
                <router-link :to="`/movie/detail/${movie?.id}`" class="banner-btn">
                  <i class="fas fa-ticket-alt"></i> 查看更多电影详情
                </router-link>
              </div>
              <div class="rating-box">
                <div class="rating-label">猫眼评分</div>
                <div class="rating-main">
                  <div class="rating-score">{{ movie?.rating && movie?.rating > 0 ? movie?.rating.toFixed(1) : '0.0' }}</div>
                  <div class="rating-stars-container">
                    <div class="rating-stars">
                      <i v-for="i in 5" :key="i" :class="getStarClass(i)"></i>
                    </div>
                    <div class="rating-count">{{ movie?.ratingCount || 0 }}人评分</div>
                  </div>
                </div>
                <div class="boxoffice-label">累计票房</div>
                <div class="boxoffice-value">
                  {{ movie?.boxOffice && movie?.boxOffice > 0 ? movie?.boxOffice.toFixed(2) : '0.00' }}
                  <span style="font-size: 12px;">万</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="container">
      <!-- 筛选区域 -->
      <div class="filter-bar">
        <!-- 日期筛选 -->
        <div class="filter-row">
          <span class="filter-title">日期：</span>
          <div class="filter-tags">
            <span v-for="d in dateOptions" :key="d.value" 
                  :class="['filter-tag', { active: filterForm.date === d.value }]"
                  @click="updateFilter('date', d.value)">
              {{ d.label }}
            </span>
          </div>
        </div>

        <!-- 品牌筛选 -->
        <div class="filter-row">
          <span class="filter-title">品牌：</span>
          <div class="filter-tags">
            <span v-for="brand in brandOptions" :key="brand" 
                  :class="['filter-tag', { active: filterForm.brand === brand }]"
                  @click="updateFilter('brand', brand)">
              {{ brand === '全部' ? '全部' : getBrandName(brand) }}
            </span>
          </div>
        </div>

        <!-- 行政区筛选 -->
        <div class="filter-row">
          <span class="filter-title">行政区：</span>
          <div class="filter-tags">
            <span v-for="district in districtOptions" :key="district" 
                  :class="['filter-tag', { active: filterForm.district === district }]"
                  @click="updateFilter('district', district)">
              {{ district }}
            </span>
          </div>
        </div>

        <!-- 影厅类型筛选 -->
        <div class="filter-row">
          <span class="filter-title">影厅类型：</span>
          <div class="filter-tags">
            <span v-for="hallType in hallTypeOptions" :key="hallType" 
                  :class="['filter-tag', { active: filterForm.hallType === hallType }]"
                  @click="updateFilter('hallType', hallType)">
              {{ hallType === '全部' ? '全部' : getHallTypeName(hallType) }}
            </span>
          </div>
        </div>

        <!-- 影院服务筛选 -->
        <div class="filter-row">
          <span class="filter-title">影院服务：</span>
          <div class="filter-tags">
            <span v-for="service in serviceOptions" :key="service" 
                  :class="['filter-tag', { active: filterForm.services === service }]"
                  @click="updateFilter('services', service)">
              {{ service }}
            </span>
          </div>
        </div>
      </div>

      <!-- 影院列表 -->
      <h2 class="red-text">长沙影院列表</h2>
      <div class="cinema-list">
        <div v-if="cinemas.length">
          <div v-for="cinema in cinemas" :key="cinema.id" class="cinema-item">
            <div class="cinema-info">
              <div class="cinema-name">{{ cinema.name }}</div>
              <div class="cinema-address">地址：{{ cinema.address }}</div>
              <div class="cinema-phone">电话：{{ cinema.phone }}</div>
              <div class="cinema-tags">
                <span class="tag tag-brand">{{ cinema.brand }}</span>
                <span class="tag tag-district">{{ cinema.district }}</span>
                <span v-for="hall in getHallTypes(cinema.hallType)" :key="hall" class="tag tag-hall">{{ hall }}</span>
                <span v-for="service in getServices(cinema.services)" :key="service" class="tag tag-service">{{ service }}</span>
              </div>
            </div>
            <div class="cinema-action">
              <div class="cinema-price">
                <span>29.9</span> 元起
              </div>
              <router-link :to="`/session/list?cinemaId=${cinema.id}&movieId=${movieId}&date=${filterForm.date}`" class="btn-buy">选座购票</router-link>
            </div>
          </div>
        </div>
        <div v-else style="text-align: center; padding: 50px; color: #999; font-size: 16px;">
          暂无符合条件的影院，请更换筛选条件试试~
        </div>
      </div>

      <!-- 分页控件 -->
      <div class="pagination" v-if="pagination.totalPages > 1">
        <div class="page-item">
          <span :class="['page-link', { disabled: pagination.pageNum === 1 }]" @click="goToPage(1)">首页</span>
        </div>
        <div class="page-item">
          <span :class="['page-link', { disabled: pagination.pageNum === 1 }]" @click="goToPage(pagination.pageNum - 1)">上一页</span>
        </div>
        <div class="page-item">
          <span class="page-link" style="background-color: #f8f8f8; border: 1px solid #ddd; cursor: default;">
            {{ pagination.pageNum }} / {{ pagination.totalPages }}
          </span>
        </div>
        <div class="page-item">
          <span :class="['page-link', { disabled: pagination.pageNum === pagination.totalPages }]" @click="goToPage(pagination.pageNum + 1)">下一页</span>
        </div>
        <div class="page-item">
          <span :class="['page-link', { disabled: pagination.pageNum === pagination.totalPages }]" @click="goToPage(pagination.totalPages)">尾页</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { cinemaApi, movieApi, userApi } from '@/api'
import { useUserStore } from '@/store/user'

const route = useRoute()
const userStore = useUserStore()

const movieId = ref(null)
const movie = ref(null)
const cinemas = ref([])
const isWished = ref(false)
const pagination = ref({
  pageNum: 1,
  pageSize: 10,
  totalPages: 1
})

// 今天的日期（用于默认选中）- 使用本地时间而非UTC时间，确保格式为 yyyy-MM-dd
const today = (() => {
  const d = new Date()
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
})()

const filterForm = ref({
  date: today,
  brand: '全部',
  district: '全部',
  hallType: '全部',
  services: '全部'
})

// 日期选项（未来6天）
const dateOptions = computed(() => {
  const options = []
  const today = new Date()
  for (let i = 0; i <= 5; i++) {
    const d = new Date(today)
    d.setDate(today.getDate() + i)
    // 使用本地时间而非UTC时间
    const year = d.getFullYear()
    const month = String(d.getMonth() + 1).padStart(2, '0')
    const day = String(d.getDate()).padStart(2, '0')
    const value = `${year}-${month}-${day}`
    let label = `${month}-${day}`
    if (i === 0) {
      label = '今天 ' + label
    }
    options.push({ value, label })
  }
  return options
})

const brandOptions = ['全部', '万达', 'CGV', '博纳', '金逸', '中影', '保利', '星轶', '百老汇', '大地']
const districtOptions = ['全部', '岳麓区', '芙蓉区', '天心区', '开福区', '雨花区', '望城区', '长沙县', '浏阳市', '宁乡市']
const hallTypeOptions = ['全部', 'IMAX', '4DX', '巨幕', '杜比全景声', '激光厅', 'CINITY', '4K', '儿童厅', 'DTS:X', '120帧']
const serviceOptions = ['全部', '免费停车', 'VIP厅', '按摩椅', '免费WiFi', '充电宝', '无障碍设施', '可改签', '可退票', '地铁附近']

const isLoggedIn = computed(() => userStore.isLoggedIn)

const currentStatus = computed(() => {
  if (!movie.value?.releaseDate) return 'offline'
  return movie.value.releaseDate <= today ? 'now-showing' : 'upcoming'
})

const statusText = computed(() => {
  const status = currentStatus.value
  if (status === 'now-showing') return '正在热映'
  if (status === 'upcoming') return '即将上映'
  return '已下架'
})

const formatDate = (date) => {
  if (!date) return ''
  return date.split('T')[0] || date
}

const getImageUrl = (url) => {
  if (!url) return '/static/images/default_movie.png'
  if (url.startsWith('http')) return url
  if (url.startsWith('/')) return url
  if (url.startsWith('static/')) return '/' + url
  return url
}

const handleImageError = (e) => {
  e.target.src = '/static/images/default_movie.png'
}

const getStarClass = (index) => {
  const rating = movie.value?.rating || 0
  const starRating = rating / 2
  if (index <= starRating) return 'fas fa-star'
  if (index - 0.5 <= starRating) return 'fas fa-star-half-alt'
  return 'far fa-star'
}

const getBrandName = (brand) => {
  const names = {
    '万达': '万达影城',
    'CGV': 'CGV影城',
    '博纳': '博纳国际影城',
    '金逸': '金逸影城',
    '中影': '中影国际影城',
    '保利': '保利国际影城',
    '星轶': '星轶影城',
    '百老汇': '百老汇电影中心',
    '大地': '大地影院'
  }
  return names[brand] || brand
}

const getHallTypeName = (type) => {
  const names = {
    'IMAX': 'IMAX厅',
    '4DX': '4DX厅',
    '巨幕': '巨幕厅',
    '杜比全景声': '杜比全景声厅',
    '激光厅': '激光厅',
    'CINITY': 'CINITY厅',
    '4K': '4K厅',
    '儿童厅': '儿童厅',
    'DTS:X': 'DTS:X临境音厅',
    '120帧': '120帧/4K厅'
  }
  return names[type] || type
}

const getHallTypes = (hallType) => {
  if (!hallType) return []
  return hallType.split(',').filter(h => h.trim())
}

const getServices = (services) => {
  if (!services) return []
  return services.split(',').filter(s => s.trim())
}

const updateFilter = (key, value) => {
  filterForm.value[key] = value
  pagination.value.pageNum = 1
  loadCinemas()
}

const goToPage = (page) => {
  if (page < 1 || page > pagination.value.totalPages) return
  pagination.value.pageNum = page
  loadCinemas()
}

const loadData = async () => {
  try {
    movieId.value = route.params.movieId
    const movieRes = await movieApi.getMovieDetail(movieId.value)
    if (movieRes && movieRes.code === 200) {
      movie.value = movieRes.data.movie
      // 后端 isWished 硬编码 false，不依赖后端返回值，改为单独查询
    }
    checkWishStatus()
    await loadCinemas()
  } catch (error) {
    console.error('加载数据失败:', error)
  }
}

// 单独检查当前用户是否已收藏该电影
const checkWishStatus = async () => {
  if (!isLoggedIn.value || !movie.value?.id) return
  try {
    const res = await userApi.checkWish(movie.value.id)
    if (res && res.code === 200) {
      isWished.value = res.data.isWished || false
    }
  } catch (error) {
    console.error('检查想看状态失败:', error)
  }
}

const loadCinemas = async () => {
  try {
    const params = {
      pageNum: pagination.value.pageNum,
      pageSize: pagination.value.pageSize,
      movieId: movieId.value,
      ...filterForm.value
    }
    const res = await cinemaApi.getCinemaList(params)
    if (res && res.code === 200) {
      cinemas.value = res.data.list || []
      pagination.value.totalPages = Math.ceil((res.data.total || 0) / pagination.value.pageSize)
    }
  } catch (error) {
    console.error('加载影院列表失败:', error)
  }
}

const handleToggleWish = async () => {
  if (!isLoggedIn.value) {
    try {
      await ElMessageBox.confirm('请先登录后再操作', '提示', {
        confirmButtonText: '去登录',
        cancelButtonText: '取消',
        type: 'warning'
      })
      window.location.href = '/login'
    } catch {
      // 用户取消
    }
    return
  }

  if (!movie.value?.id) {
    ElMessage.warning('电影信息未加载，请稍后再试')
    return
  }

  try {
    const res = await userApi.toggleWish(movie.value.id)
    if (res && res.code === 200) {
      isWished.value = res.data.isWished
      ElMessage.success(isWished.value ? '已添加到我的收藏' : '已取消收藏')
    }
  } catch (error) {
    console.error('切换想看状态失败:', error)
    ElMessage.error(error?.message || '操作失败，请稍后重试')
  }
}

const scrollToTop = () => {
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
/* 公共样式 */
* {
    margin: 0;
    padding: 0;
    box-sizing: border-box;
    font-family: "Microsoft YaHei", sans-serif;
}
.container {
    width: 1200px;
    margin: 0 auto;
    padding: 20px 0;
}
.red-text {
    color: #ef4238;
    font-size: 24px;
    font-weight: 700;
    margin-bottom: 20px;
    border-left: 4px solid #ef4238;
    padding-left: 10px;
}

/* 顶部Banner样式 */
.banner {
    width: 100%;
    min-width: 1200px;
    background: #392f59 no-repeat center top;
    background-size: cover;
    position: relative;
}
.banner-mask {
    width: 100%;
    height: 100%;
    background: linear-gradient(to bottom, rgba(57, 47, 89, 0.95), rgba(57, 47, 89, 0.9));
    padding: 40px 0;
}
.banner-content {
    width: 1200px;
    margin: 0 auto;
    display: flex;
    align-items: flex-start;
}
.banner-poster {
    width: 240px;
    height: 330px;
    border: 4px solid #fff;
    margin-right: 30px;
    position: relative;
    z-index: 10;
}
.banner-poster img {
    width: 100%;
    height: 100%;
    object-fit: cover;
}
.banner-info {
    flex: 1;
    color: #fff;
    height: 330px;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
    width: auto;
    margin: 0;
    padding: 0;
    align-items: flex-start;
    box-sizing: border-box;
}
.movie-name {
    font-size: 26px;
    font-weight: bold;
    margin-top: 0;
    margin-bottom: 5px;
}
.movie-ename {
    font-size: 18px;
    color: #ccc;
    margin-bottom: 20px;
}
.movie-detail-item {
    font-size: 14px;
    margin-bottom: 10px;
    color: #fff;
}
.movie-status {
    margin-left: 12px;
    color: #ef4238;
    font-weight: bold;
}
.bottom-container {
    display: flex;
    align-items: center;
    margin-top: 20px;
}
.action-buttons {
    display: flex;
    flex-direction: column;
    gap: 10px;
    width: 250px;
    margin-right: 30px;
}
.btn-row {
    display: flex;
    gap: 10px;
}
.btn-action {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    gap: 6px;
    padding: 10px 0;
    border-radius: 4px;
    font-size: 14px;
    cursor: pointer;
    text-decoration: none;
    text-align: center;
    transition: all 0.3s;
}
.btn-wish, .btn-score {
    flex: 1;
    background: rgba(255,255,255,0.2);
    border: 1px solid rgba(255,255,255,0.4);
    color: #fff;
}
.btn-wish i, .btn-score i {
    color: #fff;
    font-size: 16px;
}
.btn-wish.active {
    background: rgba(255, 255, 255, 0.4);
}
.btn-wish.active i {
    color: #ef4238 !important;
}
.banner-btn {
    background: #ef4238;
    color: #fff;
    padding: 10px 0;
    border-radius: 4px;
    font-size: 14px;
    text-decoration: none;
    text-align: center;
    transition: background-color 0.3s;
}
.banner-btn i {
    color: #fff !important;
    font-size: 16px;
}
.banner-btn:hover {
    background: #d63025;
}

/* 评分区域样式 */
.rating-box {
    display: flex;
    flex-direction: column;
    align-items: flex-end;
    text-align: right;
    min-width: 180px;
    color: #fff;
    margin-top: -50px;
}
.rating-label {
    font-size: 12px;
    margin-bottom: 4px;
}
.rating-main {
    display: flex;
    align-items: center;
    gap: 8px;
    justify-content: space-between;
    width: 100%;
    align-items: flex-start;
    margin-top: 10px;
}
.rating-stars i {
    color: #ffb400;
    font-size: 11px;
}
.rating-score {
    font-size: 30px;
    color: #ffb400;
    margin-left: auto;
    align-self: flex-start;
}
.rating-count {
    font-size: 11px;
    margin-top: 0;
}
.rating-stars {
    margin-bottom: -2px;
}
.boxoffice-label {
    font-size: 12px;
    margin-top: 12px;
}
.boxoffice-value {
    font-size: 24px;
    line-height: 40px;
}
.rating-stars-container {
    display: flex;
    flex-direction: column;
    align-items: flex-end;
    gap: 0;
    align-self: flex-start;
}

/* 筛选条件区域 */
.filter-bar {
    background-color: #f8f8f8;
    padding: 15px 20px;
    border-radius: 8px;
    margin-bottom: 20px;
    box-shadow: 0 2px 4px rgba(0,0,0,0.05);
}
.filter-row {
    display: flex;
    align-items: center;
    margin-bottom: 15px;
    flex-wrap: wrap;
}
.filter-title {
    font-size: 14px;
    color: #333;
    font-weight: 500;
    margin-right: 15px;
    min-width: 60px;
}
.filter-tags {
    display: flex;
    flex-wrap: wrap;
    flex: 1;
}
.filter-tag {
    display: inline-flex;
    padding: 6px 12px;
    margin-right: 12px;
    margin-bottom: 8px;
    background-color: #fff;
    border: 1px solid #ddd;
    border-radius: 16px;
    font-size: 14px;
    color: #666;
    cursor: pointer;
    transition: all 0.3s;
}
.filter-tag:hover {
    border-color: #ef4238;
    color: #ef4238;
}
.filter-tag.active {
    background-color: #ef4238;
    color: #fff;
    border-color: #ef4238;
}

/* 影院列表区域 */
.cinema-list {
    margin-top: 20px;
}
.cinema-item {
    padding: 20px;
    border-bottom: 1px solid #eee;
    display: flex;
    justify-content: space-between;
    align-items: center;
    transition: background-color 0.3s;
}
.cinema-item:hover {
    background-color: #fafafa;
}
.cinema-info {
    flex: 1;
}
.cinema-name {
    font-size: 18px;
    color: #333;
    margin-bottom: 8px;
    font-weight: 600;
}
.cinema-address, .cinema-phone {
    font-size: 13px;
    color: #999;
    margin-bottom: 5px;
}
.cinema-tags {
    margin-top: 10px;
}
.tag {
    display: inline-block;
    padding: 2px 8px;
    border-radius: 12px;
    font-size: 12px;
    margin-right: 8px;
    margin-bottom: 5px;
}
.tag-brand {
    border: 1px solid #ef4238;
    color: #ef4238;
}
.tag-district {
    border: 1px solid #589daf;
    color: #589daf;
}
.tag-hall {
    border: 1px solid #4CAF50;
    color: #4CAF50;
}
.tag-service {
    border: 1px solid #FF9800;
    color: #FF9800;
}

.cinema-action {
    text-align: right;
    width: 200px;
}
.cinema-price {
    font-size: 14px;
    color: #ef4238;
    margin-bottom: 10px;
}
.cinema-price span {
    font-size: 22px;
    font-weight: 700;
}
.btn-buy {
    display: inline-block;
    padding: 8px 0;
    width: 90px;
    background-color: #ef4238;
    color: #fff;
    border-radius: 20px;
    text-decoration: none;
    font-size: 14px;
    text-align: center;
    transition: background-color 0.3s;
}
.btn-buy:hover {
    background-color: #d83026;
}

/* 分页区域 */
.pagination {
    display: flex;
    justify-content: center;
    margin: 30px 0;
}
.page-item {
    margin: 0 5px;
}
.page-link {
    display: inline-flex;
    padding: 8px 15px;
    border: 1px solid #ddd;
    border-radius: 4px;
    color: #333;
    text-decoration: none;
    font-size: 14px;
    cursor: pointer;
    transition: all 0.3s;
}
.page-link:hover:not(.disabled) {
    border-color: #ef4238;
    color: #ef4238;
}
.page-link.disabled {
    color: #999;
    cursor: not-allowed;
    background-color: #f8f8f8;
}
</style>