<template>
  <div class="container">
    <!-- 多条件筛选区域 -->
    <form class="filter-bar" id="filterForm">
      <!-- 品牌筛选 -->
      <div class="filter-row">
        <span class="filter-title">品牌：</span>
        <div class="filter-tags">
          <span
            v-for="brand in brands"
            :key="brand.value"
            class="filter-tag"
            :class="{ active: selectedBrand === brand.value }"
            @click="selectedBrand = brand.value; handleFilterChange()"
          >
            {{ brand.label }}
          </span>
        </div>
      </div>

      <!-- 行政区筛选 -->
      <div class="filter-row">
        <span class="filter-title">行政区：</span>
        <div class="filter-tags">
          <span
            v-for="district in districts"
            :key="district.value"
            class="filter-tag"
            :class="{ active: selectedDistrict === district.value }"
            @click="selectedDistrict = district.value; handleFilterChange()"
          >
            {{ district.label }}
          </span>
        </div>
      </div>

      <!-- 影厅类型筛选 -->
      <div class="filter-row">
        <span class="filter-title">影厅类型：</span>
        <div class="filter-tags">
          <span
            v-for="hallType in hallTypes"
            :key="hallType.value"
            class="filter-tag"
            :class="{ active: selectedHallType === hallType.value }"
            @click="selectedHallType = hallType.value; handleFilterChange()"
          >
            {{ hallType.label }}
          </span>
        </div>
      </div>

      <!-- 影院服务筛选 -->
      <div class="filter-row">
        <span class="filter-title">影院服务：</span>
        <div class="filter-tags">
          <span
            v-for="service in services"
            :key="service.value"
            class="filter-tag"
            :class="{ active: selectedService === service.value }"
            @click="selectedService = service.value; handleFilterChange()"
          >
            {{ service.label }}
          </span>
        </div>
      </div>
    </form>

    <!-- 标题 -->
    <h2 class="red-text">长沙影院列表</h2>

    <!-- 影院列表 -->
    <div class="cinema-list">
      <div v-for="cinema in cinemas" :key="cinema.id" class="cinema-item">
        <div class="cinema-info">
          <div class="cinema-name">{{ cinema.name }}</div>
          <div class="cinema-address">地址：{{ cinema.address }}</div>
          <div class="cinema-phone">电话：{{ cinema.phone }}</div>
          <div class="cinema-tags">
            <span class="tag tag-brand">{{ cinema.brand }}</span>
            <span class="tag tag-district">{{ cinema.district }}</span>
            <span v-for="hall in (cinema.hallType || '').split(',')" :key="hall" class="tag tag-hall">{{ hall }}</span>
            <span v-for="service in (cinema.services || '').split(',')" :key="service" class="tag tag-service">{{ service }}</span>
          </div>
        </div>
        <div class="cinema-action">
          <div class="cinema-price">
            <span>29.9</span> 元起
          </div>
          <router-link :to="`/session/list?cinemaId=${cinema.id}&movieId=${selectedMovieId}`" class="btn-buy">选座购票</router-link>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-if="cinemas.length === 0" class="empty-state">
        暂无符合条件的影院，请更换筛选条件试试~
      </div>
    </div>

    <!-- 分页控件 -->
    <div class="pagination" v-if="totalPages > 1">
      <div class="page-item">
        <a href="#" class="page-link" :class="{ disabled: pageNum === 1 }" @click.prevent="goToPage(1)">
          首页
        </a>
      </div>
      <div class="page-item">
        <a href="#" class="page-link" :class="{ disabled: pageNum === 1 }" @click.prevent="prevPage()">
          上一页
        </a>
      </div>
      <div class="page-item">
        <span class="page-link page-info">{{ pageNum }} / {{ totalPages }}</span>
      </div>
      <div class="page-item">
        <a href="#" class="page-link" :class="{ disabled: pageNum === totalPages }" @click.prevent="nextPage()">
          下一页
        </a>
      </div>
      <div class="page-item">
        <a href="#" class="page-link" :class="{ disabled: pageNum === totalPages }" @click.prevent="goToPage(totalPages)">
          尾页
        </a>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { cinemaApi } from '@/api'

const route = useRoute()

const selectedMovieId = ref(null)
const selectedBrand = ref('全部')
const selectedDistrict = ref('全部')
const selectedHallType = ref('全部')
const selectedService = ref('全部')

const pageNum = ref(1)
const pageSize = 10
const totalPages = ref(1)
const cinemas = ref([])

// 品牌列表
const brands = [
  { value: '全部', label: '全部' },
  { value: '万达', label: '万达影城' },
  { value: 'CGV', label: 'CGV影城' },
  { value: '博纳', label: '博纳国际影城' },
  { value: '金逸', label: '金逸影城' },
  { value: '中影', label: '中影国际影城' },
  { value: '保利', label: '保利国际影城' },
  { value: '星轶', label: '星轶影城' },
  { value: '百老汇', label: '百老汇电影中心' },
  { value: '大地', label: '大地影院' }
]

// 行政区列表
const districts = [
  { value: '全部', label: '全部' },
  { value: '岳麓区', label: '岳麓区' },
  { value: '芙蓉区', label: '芙蓉区' },
  { value: '天心区', label: '天心区' },
  { value: '开福区', label: '开福区' },
  { value: '雨花区', label: '雨花区' },
  { value: '望城区', label: '望城区' },
  { value: '长沙县', label: '长沙县' },
  { value: '浏阳市', label: '浏阳市' },
  { value: '宁乡市', label: '宁乡市' }
]

// 影厅类型列表
const hallTypes = [
  { value: '全部', label: '全部' },
  { value: 'IMAX', label: 'IMAX厅' },
  { value: '4DX', label: '4DX厅' },
  { value: '巨幕', label: '巨幕厅' },
  { value: '杜比全景声', label: '杜比全景声厅' },
  { value: '激光厅', label: '激光厅' },
  { value: 'CINITY', label: 'CINITY厅' },
  { value: '4K', label: '4K厅' },
  { value: '儿童厅', label: '儿童厅' },
  { value: 'DTS:X', label: 'DTS:X临境音厅' },
  { value: '120帧', label: '120帧/4K厅' }
]

// 影院服务列表
const services = [
  { value: '全部', label: '全部' },
  { value: '免费停车', label: '免费停车' },
  { value: 'VIP厅', label: 'VIP厅' },
  { value: '按摩椅', label: '按摩椅' },
  { value: '免费WiFi', label: '免费WiFi' },
  { value: '充电宝', label: '充电宝' },
  { value: '无障碍设施', label: '无障碍设施' },
  { value: '可改签', label: '可改签' },
  { value: '可退票', label: '可退票' },
  { value: '地铁附近', label: '地铁附近' }
]

const loadCinemas = async () => {
  try {
    selectedMovieId.value = route.query.movieId || null
    const res = await cinemaApi.getCinemaList({
      pageNum: pageNum.value,
      pageSize: pageSize,
      brand: selectedBrand.value,
      district: selectedDistrict.value,
      hallType: selectedHallType.value,
      services: selectedService.value
    })
    cinemas.value = res.data.list || []
    totalPages.value = Math.ceil((res.data.total || 0) / pageSize) || 1
  } catch (error) {
    console.error('加载影院列表失败:', error)
  }
}

// 筛选条件变化时重置页码并加载
const handleFilterChange = () => {
  pageNum.value = 1
  loadCinemas()
}

const prevPage = () => {
  if (pageNum.value > 1) {
    pageNum.value--
    loadCinemas()
  }
}

const nextPage = () => {
  if (pageNum.value < totalPages.value) {
    pageNum.value++
    loadCinemas()
  }
}

const goToPage = (page) => {
  pageNum.value = page
  loadCinemas()
}

onMounted(() => {
  loadCinemas()
})
</script>

<style scoped>
/* 容器 */
.container {
  width: 1200px;
  margin: 0 auto;
  padding: 20px 0;
}

/* 红色标题 */
.red-text {
  color: #ef4238;
  font-size: 24px;
  font-weight: 700;
  margin-bottom: 20px;
  border-left: 4px solid #ef4238;
  padding-left: 10px;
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

.filter-row:last-child {
  margin-bottom: 0;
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
  display: inline-block;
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

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 50px;
  color: #999;
  font-size: 16px;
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
  display: inline-block;
  padding: 8px 15px;
  border: 1px solid #ddd;
  border-radius: 4px;
  color: #333;
  text-decoration: none;
  font-size: 14px;
  transition: all 0.3s;
}

.page-link:hover:not(.disabled):not(.page-info) {
  border-color: #ef4238;
  color: #ef4238;
}

.page-info {
  background-color: #f8f8f8;
  cursor: default;
}

.page-link.disabled {
  color: #999;
  cursor: not-allowed;
  background-color: #f8f8f8;
}
</style>