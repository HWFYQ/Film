<template>
  <div class="user-center-container">
    <!-- 页面标题 -->
    <h2 class="user-center-title">个人中心</h2>

    <!-- 消息提示 -->
    <div v-if="alert.show" :class="['alert', alert.type]" @click="closeAlert">
      <i :class="alert.icon"></i>
      <span>{{ alert.message }}</span>
    </div>

    <!-- 个人信息主体 -->
    <div class="user-info-wrapper">
      <!-- 左侧头像区域 -->
      <div class="avatar-section">
        <div class="avatar-container">
          <img id="avatarPreview" :src="user.avatar || '/static/images/default-avatar.png'" alt="用户头像" class="avatar-img">
          <label for="avatarUpload" class="avatar-upload-btn">
            <i class="fa-solid fa-camera"></i>
            <input type="file" id="avatarUpload" accept="image/jpeg,image/png,image/jpg" class="avatar-upload-input" @change="handleAvatarUpload">
          </label>
        </div>

        <!-- 快捷操作 -->
        <div class="quick-actions">
          <button class="action-btn wish-btn" @click="showWishList">
            <i class="fa-solid fa-heart"></i>
            <span>我的收藏</span>
          </button>
          <button class="action-btn order-btn" @click="goToMyOrders">
            <i class="fa-solid fa-ticket"></i>
            <span>我的订单</span>
          </button>
          <button class="action-btn logout-btn" @click="handleLogout">
            <i class="fa-solid fa-sign-out"></i>
            <span>退出登录</span>
          </button>
        </div>
      </div>

      <!-- 右侧区域 -->
      <div class="info-form-section">
        <!-- 收藏列表视图 -->
        <div v-if="activeView === 'wishes'" class="wish-list-section">
          <div class="wish-list-header">
            <h3 class="section-title">我的收藏</h3>
            <button class="back-btn" @click="goBack">返回个人中心</button>
          </div>
          <div v-if="wishLoading" class="wish-loading">加载中...</div>
          <div v-else-if="wishList.length === 0" class="wish-empty">
            <i class="fa-solid fa-heart" style="font-size: 40px; color: #ccc; margin-bottom: 15px;"></i>
            <p>暂无收藏的电影</p>
            <p style="font-size: 12px; color: #999;">去电影详情页点击「想看」即可收藏</p>
          </div>
          <div v-else class="wish-list">
            <div v-for="wish in wishList" :key="wish.id" class="wish-item">
              <div class="wish-poster" @click="goToMovieDetail(wish.movieId)">
                <img :src="getImageUrl(wish.coverImage)" :alt="wish.title" @error="handleWishImageError">
              </div>
              <div class="wish-info">
                <h4 class="wish-title" @click="goToMovieDetail(wish.movieId)">{{ wish.title }}</h4>
                <p class="wish-meta">
                  <span v-if="wish.rating && wish.rating > 0" class="wish-rating">{{ wish.rating.toFixed(1) }}分</span>
                  <span v-if="wish.type" class="wish-type">{{ wish.type }}</span>
                  <span v-if="wish.duration">{{ wish.duration }}分钟</span>
                </p>
                <p class="wish-director" v-if="wish.director">导演：{{ wish.director }}</p>
                <p class="wish-actors" v-if="wish.actors">主演：{{ wish.actors }}</p>
                <p class="wish-time">收藏时间：{{ wish.createTime }}</p>
              </div>
              <div class="wish-actions">
                <button class="wish-action-btn buy-btn" @click="goToCinemaSelect(wish.movieId)">
                  <i class="fa-solid fa-ticket-alt"></i> 购票
                </button>
                <button class="wish-action-btn cancel-btn" @click="handleCancelWish(wish)">
                  <i class="fa-solid fa-trash-can"></i> 取消收藏
                </button>
              </div>
            </div>

            <!-- 分页控件 -->
            <div v-if="total > pageSize" class="pagination">
              <button class="page-btn" :disabled="currentPage === 1" @click="changePage(currentPage - 1)">上一页</button>
              <button
                v-for="p in pageNumbers"
                :key="p"
                :class="['page-btn', { active: currentPage === p }]"
                @click="changePage(p)"
              >{{ p }}</button>
              <button class="page-btn" :disabled="currentPage === totalPages" @click="changePage(currentPage + 1)">下一页</button>
              <span class="page-info">共 {{ total }} 条</span>
            </div>
          </div>
        </div>

        <!-- 账户信息表单（默认视图） -->
        <template v-else>
        <div class="user-base-info">
          <h3 class="section-title">账户信息</h3>
          <div class="info-row">
            <span class="info-label">用户名</span>
            <span class="info-value">{{ user.username }}</span>
          </div>
          <div class="info-row">
            <span class="info-label">角色</span>
            <span class="info-value">{{ user.role || '普通用户' }}</span>
          </div>
          <div class="info-row">
            <span class="info-label">注册时间</span>
            <span class="info-value">{{ formatDateTime(user.createTime) }}</span>
          </div>
        </div>

        <form @submit.prevent="handleSubmit" class="user-edit-form">
          <h3 class="section-title">资料设置</h3>
          <div class="form-group">
            <label for="email" class="form-label">邮箱</label>
            <input type="email" id="email" v-model="formData.email" class="form-input" placeholder="请输入邮箱">
          </div>
          <div class="form-group">
            <label for="phone" class="form-label">手机号</label>
            <input type="tel" id="phone" v-model="formData.phone" class="form-input" placeholder="请输入手机号">
          </div>

          <div class="password-section">
            <h3 class="section-title">修改密码</h3>
            <div class="form-group">
              <label for="oldPassword" class="form-label">原密码</label>
              <input type="password" id="oldPassword" v-model="formData.oldPassword" class="form-input" placeholder="请输入原密码">
            </div>
            <div class="form-group">
              <label for="newPassword" class="form-label">新密码</label>
              <input type="password" id="newPassword" v-model="formData.newPassword" class="form-input" placeholder="请输入新密码（6-16位）">
            </div>
            <div class="form-group">
              <label for="confirmPassword" class="form-label">确认新密码</label>
              <input type="password" id="confirmPassword" v-model="formData.confirmPassword" class="form-input" placeholder="请再次输入新密码">
            </div>
          </div>

          <button type="submit" class="submit-btn">保存修改</button>
        </form>
        </template>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { userApi } from '@/api'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

const activeView = ref('info') // 'info' 或 'wishes'
const wishList = ref([])
const wishLoading = ref(false)
const currentPage = ref(1)
const pageSize = 10
const total = ref(0)
const totalPages = ref(1)

const user = reactive({
  id: null,
  username: '',
  role: '',
  email: '',
  phone: '',
  avatar: '',
  createTime: ''
})

const formData = reactive({
  email: '',
  phone: '',
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const alert = reactive({
  show: false,
  type: '',
  message: '',
  icon: ''
})

const showAlert = (type, message) => {
  alert.type = `alert-${type}`
  alert.message = message
  alert.icon = type === 'success' ? 'fa-solid fa-circle-check' : 'fa-solid fa-circle-exclamation'
  alert.show = true
  setTimeout(() => {
    alert.show = false
  }, 3000)
}

const closeAlert = () => {
  alert.show = false
}

const formatDateTime = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}`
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

const handleAvatarUpload = async (e) => {
  const file = e.target.files[0]
  if (!file) return

  const allowedTypes = ['image/jpeg', 'image/png', 'image/jpg']
  if (!allowedTypes.includes(file.type)) {
    showAlert('error', '请上传JPG或PNG格式的图片')
    return
  }

  const compressedBlob = await compressImage(file)

  if (compressedBlob.size > 1 * 1024 * 1024) {
    showAlert('error', '图片大小不能超过1M')
    return
  }

  const reader = new FileReader()
  reader.onload = async function (e) {
    const avatarBase64 = e.target.result
    document.getElementById('avatarPreview').src = avatarBase64
    try {
      const res = await userApi.updateAvatar({ avatarBase64 })
      if (res.code === 200) {
        user.avatar = avatarBase64
        showAlert('success', '头像上传成功')
      } else {
        showAlert('error', res.message || '头像上传失败')
      }
    } catch (error) {
      console.error('头像上传失败:', error)
      showAlert('error', '头像上传失败，请重试')
    }
  }
  reader.readAsDataURL(compressedBlob)
}

const loadUserInfo = async () => {
  try {
    const res = await userApi.getUserCenter()
    if (res && res.data) {
      const data = res.data
      user.id = data.id || data.userId || null
      user.username = data.username || data.userName || data.user_name || ''
      user.role = data.role || data.userRole || data.user_role || ''
      user.email = data.email || ''
      user.phone = data.phone || data.mobile || data.user_phone || ''
      user.avatar = data.avatar || ''
      user.createTime = data.createTime || data.create_time || data.registerTime || data.register_time || ''
      
      formData.email = user.email || ''
      formData.phone = user.phone || ''
    }
  } catch (error) {
    console.error('加载用户信息失败:', error)
    if (error.response && error.response.status === 401) {
      alert('登录已失效，请重新登录')
      userStore.logout()
      router.push('/login')
    }
  }
}

const handleSubmit = async () => {
  const { oldPassword, newPassword, confirmPassword, email, phone } = formData

  if (oldPassword && oldPassword.trim()) {
    if (!newPassword || !confirmPassword) {
      showAlert('error', '请输入新密码')
      return
    }
    if (newPassword !== confirmPassword) {
      showAlert('error', '两次输入的新密码不一致')
      return
    }
    if (newPassword.length < 6 || newPassword.length > 16) {
      showAlert('error', '新密码长度需在6-16位之间')
      return
    }
  }

  let hasChanges = false
  const updateData = {}

  if (email && email.trim() && email !== user.email) {
    updateData.email = email
    hasChanges = true
  }
  if (phone && phone.trim() && phone !== user.phone) {
    updateData.phone = phone
    hasChanges = true
  }

  try {
    if (oldPassword && oldPassword.trim()) {
      const res = await userApi.changePassword({
        oldPassword,
        newPassword
      })
      if (res.code !== 200) {
        showAlert('error', res.message || '密码修改失败')
        return
      }
      showAlert('success', '密码修改成功')
    }

    if (hasChanges) {
      const res = await userApi.updateUserCenter(updateData)
      if (res.code === 200) {
        user.email = email || user.email
        user.phone = phone || user.phone
        showAlert('success', '资料保存成功')
      } else {
        showAlert('error', res.message || '资料保存失败')
        return
      }
    } else if (!oldPassword) {
      showAlert('success', '未修改任何内容，原有数据保持不变')
    }

    formData.oldPassword = ''
    formData.newPassword = ''
    formData.confirmPassword = ''
  } catch (error) {
    console.error('保存失败:', error)
    showAlert('error', error.response?.data?.message || '保存失败')
  }
}

const handleLogout = async () => {
  try {
    await userApi.logout()
    userStore.logout()
    router.push('/login')
  } catch (error) {
    console.error('登出失败:', error)
    userStore.logout()
    router.push('/login')
  }
}

// 获取图片URL
const getImageUrl = (url) => {
  if (!url) return '/static/images/default_movie.png'
  if (url.startsWith('http://') || url.startsWith('https://')) return url
  if (url.startsWith('/')) return url
  return '/' + url
}

// 图片加载失败
const handleWishImageError = (e) => {
  e.target.src = '/static/images/default_movie.png'
}

// 显示收藏列表
const showWishList = () => {
  activeView.value = 'wishes'
  currentPage.value = 1
  loadWishList()
}

// 返回个人中心
const goBack = () => {
  activeView.value = 'info'
}

// 加载收藏列表
const loadWishList = async () => {
  wishLoading.value = true
  try {
    const res = await userApi.getMyWishes(currentPage.value, pageSize)
    if (res && res.code === 200) {
      const data = res.data
      wishList.value = data.list || []
      total.value = data.total || 0
      totalPages.value = Math.ceil(total.value / pageSize) || 1
    }
  } catch (error) {
    console.error('加载收藏列表失败:', error)
  } finally {
    wishLoading.value = false
  }
}

// 切换页码
const changePage = (page) => {
  if (page < 1 || page > totalPages.value) return
  currentPage.value = page
  loadWishList()
}

// 计算显示的页码
const pageNumbers = computed(() => {
  const pages = []
  const maxShow = 5
  let start = Math.max(1, currentPage.value - Math.floor(maxShow / 2))
  let end = Math.min(totalPages.value, start + maxShow - 1)
  if (end - start + 1 < maxShow) {
    start = Math.max(1, end - maxShow + 1)
  }
  for (let i = start; i <= end; i++) {
    pages.push(i)
  }
  return pages
})

// 取消收藏
const handleCancelWish = async (wish) => {
  if (!confirm(`确定取消收藏「${wish.title}」吗？`)) return
  try {
    const res = await userApi.toggleWish(wish.movieId)
    if (res && res.code === 200) {
      // 如果当前页删空了且不是第一页，回到上一页
      if (wishList.value.length === 1 && currentPage.value > 1) {
        currentPage.value--
      }
      await loadWishList()
      showAlert('success', '已取消收藏')
    }
  } catch (error) {
    console.error('取消收藏失败:', error)
    showAlert('error', '操作失败，请重试')
  }
}

// 跳转到电影详情
const goToMovieDetail = (movieId) => {
  router.push(`/movie/detail/${movieId}`)
}

// 跳转到影院选择（购票）
const goToCinemaSelect = (movieId) => {
  router.push(`/cinema/select/${movieId}`)
}

// 跳转到我的订单
const goToMyOrders = () => {
  router.push('/order/my')
}

onMounted(() => {
  if (!userStore.isLoggedIn) {
    alert('请先登录')
    router.push('/login')
    return
  }
  loadUserInfo()
})
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
  font-family: 'PingFang SC', 'Microsoft YaHei', sans-serif;
}

body {
  background-color: #f5f5f5;
  color: #333;
}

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

/* 消息提示框 */
.alert {
  padding: 12px 16px;
  border-radius: 8px;
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  font-size: 14px;
  transition: opacity 0.5s ease, transform 0.5s ease;
  cursor: pointer;
}

.alert i {
  margin-right: 8px;
  font-size: 16px;
}

.alert-error {
  background-color: #fff3f3;
  border: 1px solid #f5c2c7;
  color: #b02a37;
}

.alert-success {
  background-color: #ecfdf3;
  border: 1px solid #badbcc;
  color: #146c43;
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

.wish-btn {
  background-color: #fff5f5;
  color: #ef4238;
  border: 1px solid #fecaca;
}

.wish-btn:hover {
  background-color: #ffe0e0;
  border-color: #f87171;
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

.form-group {
  margin-bottom: 20px;
}

.form-label {
  display: block;
  margin-bottom: 8px;
  font-size: 14px;
  color: #666;
  font-weight: 500;
}

.form-input {
  width: 100%;
  height: 42px;
  padding: 0 15px;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 14px;
  color: #333;
  transition: border-color 0.3s ease, box-shadow 0.3s ease;
}

.form-input:focus {
  outline: none;
  border-color: #ef4238;
  box-shadow: 0 0 0 2px rgba(239, 66, 56, 0.1);
}

/* 密码区域 */
.password-section {
  margin-top: 30px;
}

/* 提交按钮 */
.submit-btn {
  background-color: #ef4238;
  color: #fff;
  border: none;
  border-radius: 6px;
  padding: 12px 30px;
  font-size: 16px;
  font-weight: 500;
  cursor: pointer;
  transition: background-color 0.3s ease, transform 0.2s ease;
}

.submit-btn:hover {
  background-color: #e03a32;
  transform: translateY(-2px);
}

.submit-btn:active {
  transform: translateY(0);
}

/* 收藏列表样式 */
.wish-list-section {
  width: 100%;
}

.wish-list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.back-btn {
  background: none;
  border: 1px solid #ddd;
  padding: 6px 16px;
  border-radius: 6px;
  cursor: pointer;
  font-size: 13px;
  color: #666;
  transition: all 0.3s;
}

.back-btn:hover {
  border-color: #ef4238;
  color: #ef4238;
}

.wish-loading {
  text-align: center;
  padding: 50px;
  color: #999;
}

.wish-empty {
  text-align: center;
  padding: 60px 0;
  color: #999;
}

.wish-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.wish-item {
  display: flex;
  align-items: flex-start;
  padding: 16px;
  border: 1px solid #eee;
  border-radius: 10px;
  transition: box-shadow 0.3s;
  gap: 16px;
}

.wish-item:hover {
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.wish-poster {
  flex-shrink: 0;
  width: 90px;
  height: 120px;
  border-radius: 6px;
  overflow: hidden;
  cursor: pointer;
}

.wish-poster img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.wish-poster:hover img {
  transform: scale(1.08);
}

.wish-info {
  flex: 1;
  min-width: 0;
}

.wish-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0 0 8px;
  cursor: pointer;
  transition: color 0.2s;
}

.wish-title:hover {
  color: #ef4238;
}

.wish-meta {
  display: flex;
  gap: 12px;
  font-size: 13px;
  color: #666;
  margin: 0 0 6px;
}

.wish-rating {
  color: #ffb400;
  font-weight: 600;
}

.wish-director,
.wish-actors {
  font-size: 12px;
  color: #999;
  margin: 0 0 4px;
}

.wish-time {
  font-size: 11px;
  color: #bbb;
  margin: 4px 0 0;
}

.wish-actions {
  display: flex;
  flex-direction: column;
  gap: 8px;
  flex-shrink: 0;
}

.wish-action-btn {
  padding: 8px 18px;
  border-radius: 6px;
  font-size: 13px;
  cursor: pointer;
  border: none;
  transition: all 0.3s;
  white-space: nowrap;
}

.wish-action-btn.buy-btn {
  background-color: #ef4238;
  color: #fff;
}

.wish-action-btn.buy-btn:hover {
  background-color: #d63025;
}

.wish-action-btn.cancel-btn {
  background-color: #f8f9fa;
  color: #999;
  border: 1px solid #eee;
}

.wish-action-btn.cancel-btn:hover {
  background-color: #fff5f5;
  color: #ef4238;
  border-color: #fecaca;
}

/* 分页样式 */
.pagination {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  margin-top: 20px;
  padding: 10px 0;
}

.page-btn {
  min-width: 36px;
  height: 36px;
  padding: 0 10px;
  border: 1px solid #ddd;
  border-radius: 6px;
  background: #fff;
  color: #666;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s;
}

.page-btn:hover:not(:disabled):not(.active) {
  border-color: #ef4238;
  color: #ef4238;
}

.page-btn.active {
  background-color: #ef4238;
  border-color: #ef4238;
  color: #fff;
}

.page-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.page-info {
  margin-left: 10px;
  font-size: 12px;
  color: #999;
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

  .submit-btn {
    width: 100%;
  }
}
</style>