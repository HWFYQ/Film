<template>
  <div class="movie-detail-page">
    <!-- 顶部Banner区域（动态设置背景图） -->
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
                  <span class="btn-action btn-score" @click="scrollToComment">
                    <i class="far fa-star"></i> 评分
                  </span>
                </div>
                <router-link v-if="isNowShowing" :to="`/cinema/select/${movie?.id}`" class="btn-action btn-buy-ticket">
                  <i class="fas fa-ticket-alt"></i> 特惠购票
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

    <!-- 主体内容区域 -->
    <div class="main-container">
      <div class="main-content">
        <!-- 标签页导航 -->
        <div class="nav-tabs">
          <div v-for="(tab, index) in tabs" :key="index" :class="['nav-item', { active: activeTab === index }]" @click="activeTab = index">
            {{ tab }}
          </div>
        </div>

        <!-- 剧情简介模块 -->
        <div class="module">
          <div class="module-title">剧情简介</div>
          <p>{{ movie?.description || '暂无剧情简介' }}</p>
        </div>

        <!-- 演职人员模块 -->
        <div class="module">
          <div class="module-title">
            演职人员
            <a href="#">全部 ></a>
          </div>
          <div class="cast-list">
            <div v-for="member in cast" :key="member.name" class="cast-item">
              <div class="cast-avatar">
                <img :src="getImageUrl(member.avatar)" :alt="member.name" @error="handleAvatarError">
              </div>
              <div class="cast-name" :title="member.name">{{ member.name }}</div>
              <div class="cast-role">{{ member.role }}</div>
            </div>
            <div v-if="!cast.length" style="width: 100%; text-align: center; padding: 30px; color: #999;">
              暂无演职人员信息
            </div>
          </div>
        </div>

        <!-- 奖项模块 -->
        <div class="module">
          <div class="module-title">奖项</div>
          <div style="width: 100%; text-align: center; padding: 30px; color: #999;">
            暂无奖项信息
          </div>
        </div>

        <!-- 图集模块 -->
        <div class="module">
          <div class="module-title">
            图集
            <a href="#">全部 ></a>
          </div>
          <div class="photo-list">
            <div v-for="(photo, index) in photos" :key="index" class="photo-item">
              <img :src="getImageUrl(photo)" alt="剧照" @error="handleImageError">
            </div>
            <div v-if="!photos.length" style="width: 100%; text-align: center; padding: 30px; color: #999;">
              暂无剧照
            </div>
          </div>
        </div>

        <!-- 评论模块 -->
        <div class="module" id="comment-section">
          <div class="module-title">热门评论</div>

          <!-- 评论发布表单（仅登录用户可见） -->
          <div v-if="isLoggedIn" class="comment-form">
            <div style="display: flex; margin-bottom: 10px; align-items: center;">
              <span style="margin-right: 10px; color: #333;">评分：</span>
              <input
                v-model="commentRating"
                type="number"
                class="form-control rating-input"
                min="1"
                max="10"
                step="0.1"
                placeholder="1~10 分，支持小数"
              />
              <span style="margin-left: 6px; color: #999; font-size: 12px;">{{ getRatingLabel(commentRating) }}</span>
            </div>
            <textarea v-model="commentContent" class="form-control" rows="3" placeholder="写下你的短评（不少于10字）..." required></textarea>
            <button type="button" class="comment-btn" @click="submitComment">发布短评</button>
          </div>

          <!-- 登录提示（未登录用户可见） -->
          <div v-else class="login-tip">
            <p>登录后可以发表评论和评分</p>
            <router-link to="/login" class="login-link">立即登录</router-link>
          </div>

          <!-- 评论列表 -->
          <div v-if="comments.length">
            <div v-for="comment in comments" :key="comment.id" class="comment-item">
              <div class="user-avatar">
                <img :src="getImageUrl('/static/images/default_avatar.png')">
              </div>
              <div class="comment-content">
                <div class="comment-header">
                  <span class="user-name">用户{{ comment.userId }}</span>
                  <span class="comment-time">{{ formatDateTime(comment.createTime) }}</span>
                </div>
                <div class="comment-score">
                  <i v-for="i in 10" :key="i" :class="i <= comment.score ? 'fas fa-star' : 'far fa-star'"></i>
                  <span style="margin-left: 5px;">{{ comment.score }}分</span>
                </div>
                <p class="comment-text">{{ comment.content }}</p>
              </div>
            </div>
          </div>
          <div v-else style="text-align: center; padding: 30px; color: #999;">
            <i class="far fa-comment-dots" style="font-size: 30px; margin-bottom: 10px;"></i>
            <p>暂无评论，快来抢沙发～</p>
          </div>
        </div>
      </div>

      <!-- 右侧侧边栏（相关电影） -->
      <div class="sidebar">
        <div class="module">
          <div class="module-title">相关电影</div>
          <div v-if="relatedMovies.length">
            <div v-for="rm in relatedMovies" :key="rm.id" class="related-movie-item">
              <div class="related-poster">
                <a :href="`/movie/detail/${rm.id}`" @click.prevent="goToMovieDetail(rm.id)">
                  <img :src="getImageUrl(rm.coverImage)" :alt="rm.title" @error="handleImageError">
                </a>
              </div>
              <div class="related-info">
                <h3>
                  <a :href="`/movie/detail/${rm.id}`" @click.prevent="goToMovieDetail(rm.id)">{{ rm.title }}</a>
                </h3>
                <p>{{ rm.rating && rm.rating > 0 ? rm.rating.toFixed(1) : '0.0' }}分</p>
                <div class="related-type">{{ rm.type }} | {{ rm.area }}</div>
              </div>
            </div>
          </div>
          <div v-else style="text-align: center; padding: 30px; color: #999;">
            暂无相关电影推荐
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { movieApi, commentApi, userApi } from '@/api'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const movie = ref(null)
const cast = ref([])
const photos = ref([])
const comments = ref([])
const relatedMovies = ref([])
const isWished = ref(false)
const commentContent = ref('')
const commentRating = ref(5.0)
const activeTab = ref(0)
const tabs = ['介绍', '演职人员', '奖项', '图集']

const isLoggedIn = computed(() => userStore.isLoggedIn)

const today = new Date().toISOString().split('T')[0]

const isNowShowing = computed(() => {
  if (!movie.value?.releaseDate) return false
  return movie.value.releaseDate <= today
})

const currentStatus = computed(() => {
  if (!movie.value?.releaseDate) return 'offline'
  if (movie.value.releaseDate <= today) return 'now-showing'
  return 'upcoming'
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

const formatDateTime = (datetime) => {
  if (!datetime) return ''
  const d = new Date(datetime)
  return d.getFullYear() + '-' +
    String(d.getMonth() + 1).padStart(2, '0') + '-' +
    String(d.getDate()).padStart(2, '0') + ' ' +
    String(d.getHours()).padStart(2, '0') + ':' +
    String(d.getMinutes()).padStart(2, '0')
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

const handleAvatarError = (e) => {
  e.target.src = '/static/images/default_avatar.png'
}

const getStarClass = (index) => {
  const rating = movie.value?.rating || 0
  const starRating = rating / 2
  if (index <= starRating) return 'fas fa-star'
  if (index - 0.5 <= starRating) return 'fas fa-star-half-alt'
  return 'far fa-star'
}

const loadData = async () => {
  try {
    const movieId = route.params.id
    const res = await movieApi.getMovieDetail(movieId)

    if (res && res.code === 200) {
      movie.value = res.data.movie
      cast.value = res.data.cast || []
      photos.value = res.data.photos || []
      comments.value = res.data.comments || []
      relatedMovies.value = res.data.relatedMovies || []
      // 后端 MovieController 返回的 isWished 是硬编码 false
      // 所以这里不依赖后端返回值，而是单独查询
    }
  } catch (error) {
    console.error('加载电影详情失败:', error)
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

const scrollToComment = () => {
  const commentSection = document.getElementById('comment-section')
  if (commentSection) {
    commentSection.scrollIntoView({ behavior: 'smooth', block: 'start' })
  }
}

const goToMovieDetail = (movieId) => {
  router.push(`/movie/detail/${movieId}`).catch(() => {
    window.location.href = `/movie/detail/${movieId}`
  })
}

const handleToggleWish = async () => {
  if (!isLoggedIn.value) {
    try {
      await ElMessageBox.confirm('请先登录后再操作', '提示', {
        confirmButtonText: '去登录',
        cancelButtonText: '取消',
        type: 'warning'
      })
      router.push('/login')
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

const getRatingLabel = (val) => {
  const score = parseFloat(val)
  if (score >= 9) return '力荐'
  if (score >= 7) return '推荐'
  if (score >= 5) return '还行'
  if (score >= 3) return '较差'
  return '很差'
}

const submitComment = async () => {
  const rating = parseFloat(commentRating.value)
  if (isNaN(rating) || rating < 1 || rating > 10) {
    alert('评分必须在 1~10 之间')
    return
  }
  if (!commentContent.value.trim() || commentContent.value.length < 10) {
    alert('请输入不少于10字的评论内容')
    return
  }

    try {
    await commentApi.addComment({
      movieId: movie.value.id,
      content: commentContent.value,
      score: rating
    })
    commentContent.value = ''
    commentRating.value = 5.0
    alert('评论成功')
    loadData()
  } catch (error) {
    console.error('提交评论失败:', error)
  }
}

onMounted(() => {
  loadData().then(() => checkWishStatus())
})

// 监听路由参数变化，当从相关电影跳转到另一个电影详情时重新加载
watch(() => route.params.id, (newId) => {
  if (newId) {
    // 重置状态
    activeTab.value = 0
    comments.value = []
    commentContent.value = ''
    isWished.value = false
    // 滚动到顶部
    window.scrollTo(0, 0)
    loadData().then(() => checkWishStatus())
  }
})
</script>

<style scoped>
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
.btn-wish.active {
    background: rgba(255, 255, 255, 0.4);
}
.btn-buy-ticket {
    background: #ef4238;
    color: #fff;
    width: 100%;
}
.btn-buy-ticket:hover {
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

/* 主体内容容器 */
.main-container {
    width: 1200px;
    margin: 0 auto;
    margin-top: 60px;
    display: flex;
}
.main-content {
    width: 730px;
    margin-right: 70px;
}
.sidebar {
    width: 360px;
}

/* 模块通用样式 */
.module {
    margin-bottom: 60px;
}
.module-title {
    font-size: 18px;
    color: #333;
    margin-bottom: 20px;
    padding-left: 10px;
    border-left: 4px solid #ef4238;
    display: flex;
    justify-content: space-between;
    align-items: flex-end;
}
.module-title a {
    font-size: 14px;
    color: #999;
    font-weight: normal;
    text-decoration: none;
}
.module-title a:hover {
    color: #ef4238;
}

/* 演职人员列表 */
.cast-list {
    display: flex;
    flex-wrap: wrap;
    margin: 0 -10px;
}
.cast-item {
    width: 128px;
    margin: 0 10px 20px;
    text-align: center;
}
.cast-avatar {
    width: 128px;
    height: 170px;
    background: #f0f0f0;
    overflow: hidden;
    margin-bottom: 8px;
}
.cast-avatar img {
    width: 100%;
    height: 100%;
    object-fit: cover;
}
.cast-name {
    font-size: 16px;
    color: #333;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
}
.cast-role {
    font-size: 14px;
    color: #666;
}

/* 剧照列表 */
.photo-list {
    display: flex;
    flex-wrap: wrap;
    margin: 0 -5px;
}
.photo-item {
    width: 140px;
    height: 93px;
    margin: 5px;
    overflow: hidden;
}
.photo-item img {
    width: 100%;
    height: 100%;
    object-fit: cover;
    transition: transform 0.3s;
}
.photo-item:hover img {
    transform: scale(1.1);
}

/* 相关电影 */
.related-movie-item {
    display: flex;
    margin-bottom: 20px;
    padding: 10px;
    border-radius: 4px;
    transition: background 0.3s;
    cursor: pointer;
}
.related-movie-item:hover {
    background: #f8f8f8;
}
.related-poster {
    width: 80px;
    height: 112px;
    margin-right: 15px;
}
.related-poster a {
    display: block;
    width: 100%;
    height: 100%;
}
.related-poster img {
    width: 100%;
    height: 100%;
    object-fit: cover;
    border-radius: 4px;
}
.related-info h3 {
    font-size: 16px;
    margin: 0 0 10px;
}
.related-info h3 a {
    color: #333;
    text-decoration: none;
}
.related-info h3 a:hover {
    color: #ef4238;
}
.related-info p {
    font-size: 14px;
    color: #ffb400;
    margin: 0;
}
.related-info .related-type {
    font-size: 12px;
    color: #999;
    margin-top: 5px;
}

/* 标签页导航 */
.nav-tabs {
    border-bottom: 1px solid #eee;
    margin-bottom: 30px;
    display: flex;
}
.nav-item {
    padding: 10px 30px;
    font-size: 18px;
    color: #333;
    cursor: pointer;
    position: relative;
    transition: color 0.3s;
}
.nav-item:hover {
    color: #ef4238;
}
.nav-item.active {
    color: #ef4238;
}
.nav-item.active:after {
    content: '';
    position: absolute;
    bottom: -1px;
    left: 50%;
    transform: translateX(-50%);
    width: 100%;
    height: 2px;
    background: #ef4238;
}

/* 评论区样式 */
#comment-section .comment-form {
    margin-bottom: 20px;
    background: #f8f8f8;
    padding: 20px;
    border-radius: 4px;
}
#comment-section .rating-input {
    width: 100px;
    padding: 8px 10px;
    border: 1px solid #ddd;
    border-radius: 4px;
    font-size: 14px;
    transition: border-color 0.3s;
}
#comment-section .rating-input:focus {
    border-color: #ef4238;
    outline: none;
}
/* 隐藏数字输入框的上下箭头 */
#comment-section .rating-input::-webkit-outer-spin-button,
#comment-section .rating-input::-webkit-inner-spin-button {
    -webkit-appearance: none;
    margin: 0;
}
#comment-section .rating-input[type="number"] {
    -moz-appearance: textfield;
}

#comment-section .comment-btn {
    background: #ef4238;
    color: #fff;
    border: none;
    padding: 8px 20px;
    border-radius: 20px;
    cursor: pointer;
    transition: background 0.3s;
}
#comment-section .comment-btn:hover {
    background: #d63025;
}
#comment-section .login-tip {
    margin-bottom: 20px;
    text-align: center;
    padding: 20px;
    background: #f8f8f8;
    border-radius: 4px;
}
#comment-section .login-tip p {
    margin-bottom: 10px;
    color: #666;
}
#comment-section .login-link {
    background: #ef4238;
    color: #fff;
    padding: 8px 20px;
    border-radius: 20px;
    text-decoration: none;
    font-size: 14px;
    display: inline-block;
}
#comment-section .comment-item {
    border-bottom: 1px solid #eee;
    padding: 20px 0;
    display: flex;
}
#comment-section .user-avatar {
    width: 50px;
    height: 50px;
    border-radius: 50%;
    overflow: hidden;
    margin-right: 15px;
    background: #eee;
}
#comment-section .user-avatar img {
    width: 100%;
    height: 100%;
    object-fit: cover;
}
#comment-section .comment-content {
    flex: 1;
}
#comment-section .comment-header {
    display: flex;
    justify-content: space-between;
    margin-bottom: 5px;
}
#comment-section .user-name {
    font-weight: bold;
    color: #333;
}
#comment-section .comment-time {
    color: #999;
    font-size: 12px;
}
#comment-section .comment-score {
    color: #ffb400;
    font-size: 14px;
    margin-bottom: 10px;
}
#comment-section .comment-text {
    color: #666;
    line-height: 1.6;
}

/* 剧情简介样式 */
.module p {
    line-height: 28px;
    font-size: 16px;
    color: #333;
    text-indent: 2em;
}
</style>