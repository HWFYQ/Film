<template>
  <div class="user-center-container">
    <h2 class="user-center-title">我的订单</h2>

    <div class="user-info-wrapper">
      <!-- 左侧头像区域 -->
      <div class="avatar-section">
        <div class="avatar-container">
          <img id="avatarPreview"
               :src="user.avatar || '/static/images/default-avatar.png'"
               alt="用户头像"
               class="avatar-img">
          <label for="avatarUpload" class="avatar-upload-btn">
            <i class="fa-solid fa-camera"></i>
            <input type="file" id="avatarUpload" accept="image/jpeg,image/png,image/jpg" class="avatar-upload-input" @change="handleAvatarChange">
          </label>
        </div>
        <div class="quick-actions">
          <router-link to="/user/center" class="action-btn order-btn">
            <i class="fa-solid fa-user"></i>
            <span>个人中心</span>
          </router-link>
          <button class="action-btn logout-btn" @click="handleLogout">
            <i class="fa-solid fa-sign-out"></i>
            <span>退出登录</span>
          </button>
        </div>
      </div>

      <!-- 右侧订单列表 -->
      <div class="info-form-section">
        <div class="user-base-info">
          <h3 class="section-title">账户信息</h3>
          <div class="info-row">
            <span class="info-label">用户名</span>
            <span class="info-value">{{ user.username }}</span>
          </div>
          <div class="info-row">
            <span class="info-label">角色</span>
            <span class="info-value">{{ user.role }}</span>
          </div>
          <div class="info-row">
            <span class="info-label">注册时间</span>
            <span class="info-value">{{ formatDate(user.createTime) }}</span>
          </div>
        </div>

        <div class="user-edit-form">
          <h3 class="section-title">我的订单</h3>
          
          <div v-if="orders.length > 0" class="order-list">
            <div v-for="order in orders" :key="order.id" class="order-item">
              <div class="order-header">
                <span class="order-id">订单号：{{ order.id }}</span>
                <span class="order-time">{{ formatDateTime(order.createTime) }}</span>
              </div>
              <div class="order-content">
                <div class="order-movie-info">
                  <h4 class="order-movie-title">{{ order.movieTitle || order.movie_title || '未知电影' }}</h4>
                  <p class="order-detail">影院：{{ order.cinemaName || order.cinema_name || '未知影院' }}</p>
                  <p class="order-detail">影厅：{{ order.hallName || order.hall_name || '未知影厅' }}</p>
                  <p class="order-detail">场次：{{ formatDateTime(order.startTime || order.start_time) }}</p>
                  <p class="order-detail">座位：{{ order.seats }}</p>
                </div>
                <div class="order-price-section">
                  <div class="red-text">￥{{ order.totalPrice || order.total_price }}</div>
                  <div class="order-status">{{ getStatusText(order.status) }}</div>
                </div>
              </div>
            </div>
          </div>

          <div v-else>
            <p style="text-align: center; color: #999; padding: 20px;">暂无订单</p>
          </div>

          <!-- 分页控件 -->
          <div v-if="orders.length > 0" class="pagination">
            <div class="page-item">
              <a href="javascript:void(0)" 
                 :class="['page-link', currentPage === 1 ? 'disabled' : '']"
                 @click="currentPage > 1 && loadOrders(currentPage - 1)">
                首页
              </a>
            </div>
            <div class="page-item">
              <a href="javascript:void(0)" 
                 :class="['page-link', currentPage === 1 ? 'disabled' : '']"
                 @click="currentPage > 1 && loadOrders(currentPage - 1)">
                上一页
              </a>
            </div>
            <div class="page-item">
              <span class="page-link" style="background-color: #f8f8f8; border: 1px solid #ddd; cursor: default;">
                {{ currentPage }} / {{ totalPages === 0 ? 1 : totalPages }}
              </span>
            </div>
            <div class="page-item">
              <a href="javascript:void(0)" 
                 :class="['page-link', currentPage === totalPages || totalPages === 0 ? 'disabled' : '']"
                 @click="currentPage < totalPages && loadOrders(currentPage + 1)">
                下一页
              </a>
            </div>
            <div class="page-item">
              <a href="javascript:void(0)" 
                 :class="['page-link', currentPage === totalPages || totalPages === 0 ? 'disabled' : '']"
                 @click="loadOrders(totalPages === 0 ? 1 : totalPages)">
                尾页
              </a>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { orderApi, userApi } from '@/api'
import { useUserStore } from '@/store/user'
import dayjs from 'dayjs'

const userStore = useUserStore()
const user = ref({
  username: '',
  role: '',
  createTime: '',
  avatar: ''
})

const orders = ref([])
const currentPage = ref(1)
const totalPages = ref(1)
const pageSize = 5

const formatDate = (datetime) => {
  return datetime ? dayjs(datetime).format('YYYY-MM-DD HH:mm') : ''
}

const formatDateTime = (datetime) => {
  return datetime ? dayjs(datetime).format('YYYY-MM-DD HH:mm:ss') : ''
}

const getStatusText = (status) => {
  const textMap = {
    'paid': '已支付',
    'cancelled': '已取消',
    'pending': '未支付'
  }
  return textMap[status] || status
}

const loadOrders = async (page = 1) => {
  try {
    const res = await orderApi.getOrderList(page, pageSize)
    if (res && res.data) {
      orders.value = res.data.records || []
      currentPage.value = res.data.current || page
      totalPages.value = res.data.pages || 0
    }
  } catch (error) {
    console.error('加载订单失败:', error)
  }
}

const loadUserInfo = async () => {
  try {
    const res = await userApi.getUserCenter()
    if (res && res.data) {
      const data = res.data
      user.value.username = data.username || data.userName || data.user_name || ''
      user.value.role = data.role || data.userRole || data.user_role || ''
      user.value.createTime = data.createTime || data.create_time || data.registerTime || ''
      user.value.avatar = data.avatar || ''
    }
  } catch (error) {
    console.error('加载用户信息失败:', error)
  }
}

const handleAvatarChange = async (e) => {
  const file = e.target.files[0]
  if (!file) return
  
  const allowedTypes = ['image/jpeg', 'image/png', 'image/jpg']
  if (!allowedTypes.includes(file.type)) {
    alert('请上传JPG或PNG格式的图片')
    return
  }

  try {
    const compressedBlob = await compressImage(file)
    if (compressedBlob.size > 1 * 1024 * 1024) {
      alert('图片大小不能超过1M')
      return
    }

    const reader = new FileReader()
    reader.onload = async function (e) {
      const avatarPreview = document.getElementById('avatarPreview')
      if (avatarPreview) {
        avatarPreview.src = e.target.result
      }
      await uploadAvatarToServer(e.target.result)
    }
    reader.readAsDataURL(compressedBlob)
  } catch (error) {
    console.error('头像处理失败:', error)
  }
}

const compressImage = (file, maxWidth = 800, quality = 0.8) => {
  return new Promise((resolve) => {
    const img = new Image()
    img.src = URL.createObjectURL(file)
    img.onload = function () {
      let width = img.width
      let height = img.height
      if (width > maxWidth) {
        height = Math.round((height * maxWidth) / width)
        width = maxWidth
      }
      const canvas = document.createElement('canvas')
      canvas.width = width
      canvas.height = height
      const ctx = canvas.getContext('2d')
      ctx.drawImage(img, 0, 0, width, height)
      canvas.toBlob((blob) => resolve(blob), 'image/jpeg', quality)
    }
  })
}

const uploadAvatarToServer = async (base64Data) => {
  try {
    await userApi.updateAvatar({ avatarBase64: base64Data })
    alert('头像上传成功！')
    await loadUserInfo()
  } catch (error) {
    console.error('头像上传失败:', error)
    alert('头像上传失败，请重试')
  }
}

const handleLogout = async () => {
  try {
    await userApi.logout()
    userStore.logout()
    window.location.href = '/login'
  } catch (error) {
    console.error('登出失败:', error)
    userStore.logout()
    window.location.href = '/login'
  }
}

onMounted(() => {
  if (!userStore.isLoggedIn) {
    alert('请先登录')
    window.location.href = '/login'
    return
  }
  loadUserInfo()
  loadOrders()
})
</script>

<style scoped>
/* 容器样式 */
.user-center-container {
  width: 90%;
  max-width: 1200px;
  margin: 30px auto;
  padding-bottom: 50px;
}

/* 页面标题 */
.user-center-title {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  margin-bottom: 25px;
  border-left: 4px solid #ef4238;
  padding-left: 15px;
}

/* 个人信息主体布局 */
.user-info-wrapper {
  display: flex;
  flex-wrap: wrap;
  gap: 30px;
  background-color: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
  padding: 30px;
}

/* 左侧头像区域 */
.avatar-section {
  flex: 0 0 280px;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.avatar-container {
  position: relative;
  width: 160px;
  height: 160px;
  border-radius: 50%;
  overflow: hidden;
  border: 4px solid #f8f8f8;
  box-shadow: 0 0 15px rgba(0, 0, 0, 0.08);
  margin-bottom: 15px;
}

.avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.avatar-container:hover .avatar-img {
  transform: scale(1.05);
}

.avatar-upload-btn {
  position: absolute;
  bottom: 0;
  right: 0;
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background-color: #ef4238;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  box-shadow: 0 2px 8px rgba(239, 66, 56, 0.3);
  transition: background-color 0.3s ease;
}

.avatar-upload-btn:hover {
  background-color: #e03a32;
}

.avatar-upload-input {
  display: none;
}

/* 快捷操作按钮 */
.quick-actions {
  display: flex;
  flex-direction: column;
  gap: 12px;
  width: 100%;
}

.action-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 10px 15px;
  border-radius: 8px;
  font-size: 14px;
  text-decoration: none;
  transition: all 0.3s ease;
  border: none;
  cursor: pointer;
}

.action-btn i {
  margin-right: 8px;
  font-size: 16px;
}

.order-btn {
  background-color: #f8f9fa;
  color: #333;
  border: 1px solid #eee;
}

.order-btn:hover {
  background-color: #f0f0f0;
  border-color: #ddd;
}

.logout-btn {
  background-color: #fff5f5;
  color: #ef4238;
  border: 1px solid #fecaca;
}

.logout-btn:hover {
  background-color: #ffebeb;
  border-color: #f87171;
}

/* 右侧信息表单区域 */
.info-form-section {
  flex: 1;
  min-width: 300px;
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 1px solid #f0f0f0;
}

/* 账户基础信息 */
.user-base-info {
  margin-bottom: 30px;
}

.info-row {
  display: flex;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f8f8f8;
}

.info-label {
  width: 100px;
  font-size: 14px;
  color: #666;
}

.info-value {
  font-size: 14px;
  color: #333;
}

/* 表单样式 */
.user-edit-form {
  background-color: #fafafa;
  border-radius: 8px;
  padding: 25px;
}

/* 订单列表样式 */
.order-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.order-item {
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 20px;
  background-color: #fff;
  transition: box-shadow 0.3s ease;
}

.order-item:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.order-header {
  display: flex;
  justify-content: space-between;
  border-bottom: 1px solid #eee;
  padding-bottom: 10px;
  margin-bottom: 10px;
}

.order-id {
  color: #999;
  font-size: 14px;
}

.order-time {
  color: #999;
  font-size: 14px;
}

.order-content {
  display: flex;
}

.order-movie-info {
  flex: 1;
}

.order-movie-title {
  font-size: 16px;
  font-weight: 500;
  margin-bottom: 8px;
  color: #333;
}

.order-detail {
  font-size: 14px;
  color: #666;
  margin-bottom: 4px;
}

.order-price-section {
  width: 100px;
  text-align: right;
}

.red-text {
  color: #ef4238;
  font-weight: bold;
  font-size: 18px;
}

.order-status {
  margin-top: 10px;
  font-size: 14px;
  color: #666;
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
  cursor: pointer;
}

.page-link:hover {
  border-color: #ef4238;
  color: #ef4238;
}

.page-link.disabled {
  color: #999;
  cursor: not-allowed;
  background-color: #f8f8f8;
}

/* 响应式适配 */
@media (max-width: 768px) {
  .user-info-wrapper {
    padding: 20px;
  }

  .avatar-section {
    flex: 0 0 100%;
    margin-bottom: 20px;
  }

  .order-content {
    flex-direction: column;
  }

  .order-price-section {
    width: auto;
    text-align: left;
    margin-top: 10px;
  }
}
</style>
