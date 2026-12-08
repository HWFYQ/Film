<template>
  <div class="login-container">
    <!-- 左侧装饰区域 -->
    <div class="login-left">
      <div class="login-left-bg">
        <!-- 装饰圆形 -->
        <div class="decoration-circle circle-1"></div>
        <div class="decoration-circle circle-2"></div>
        <div class="decoration-circle circle-3"></div>
        <div class="decoration-circle circle-4"></div>
        <div class="decoration-circle circle-5"></div>
      </div>
      
      <!-- Logo -->
      <div class="left-logo">
        <div class="logo-icon">
          <i class="fas fa-film"></i>
        </div>
        <span class="logo-text">猫眼电影管理后台</span>
      </div>
      
      <!-- 插画区域 -->
      <div class="illustration-area">
        <div class="illustration">
          <svg viewBox="0 0 400 300" class="login-illustration">
            <!-- 背景装饰 -->
            <defs>
              <linearGradient id="blueGrad" x1="0%" y1="0%" x2="100%" y2="100%">
                <stop offset="0%" style="stop-color:#4f8cff;stop-opacity:1" />
                <stop offset="100%" style="stop-color:#6b8cff;stop-opacity:1" />
              </linearGradient>
              <linearGradient id="lightBlueGrad" x1="0%" y1="0%" x2="100%" y2="100%">
                <stop offset="0%" style="stop-color:#a8c6ff;stop-opacity:1" />
                <stop offset="100%" style="stop-color:#c4d8ff;stop-opacity:1" />
              </linearGradient>
              <filter id="shadow" x="-20%" y="-20%" width="140%" height="140%">
                <feDropShadow dx="0" dy="8" stdDeviation="12" flood-color="#4f8cff" flood-opacity="0.2"/>
              </filter>
            </defs>
            
            <!-- 笔记本电脑 -->
            <rect x="80" y="140" width="160" height="100" rx="8" fill="url(#lightBlueGrad)" filter="url(#shadow)"/>
            <rect x="90" y="150" width="140" height="75" rx="4" fill="#fff"/>
            
            <!-- 屏幕内容 -->
            <rect x="100" y="165" width="50" height="35" rx="3" fill="#e8f0ff"/>
            <rect x="160" y="165" width="60" height="8" rx="2" fill="#c4d8ff"/>
            <rect x="160" y="178" width="40" height="6" rx="2" fill="#e8f0ff"/>
            <rect x="160" y="188" width="50" height="6" rx="2" fill="#e8f0ff"/>
            
            <!-- 键盘底座 -->
            <path d="M60 240 L260 240 L250 255 L70 255 Z" fill="url(#blueGrad)"/>
            <rect x="70" y="240" width="180" height="8" fill="#6b8cff"/>
            
            <!-- 文件夹 -->
            <g transform="translate(220, 100)">
              <rect x="0" y="20" width="80" height="60" rx="6" fill="url(#blueGrad)" filter="url(#shadow)"/>
              <rect x="0" y="10" width="30" height="15" rx="3" fill="#6b8cff"/>
              <circle cx="55" cy="50" r="12" fill="#fff" fill-opacity="0.9"/>
              <path d="M50 50 L55 55 L65 45" stroke="#4f8cff" stroke-width="3" fill="none" stroke-linecap="round" stroke-linejoin="round"/>
            </g>
            
            <!-- 漂浮的文件 -->
            <g class="floating-file" transform="translate(40, 60)">
              <rect x="0" y="0" width="45" height="55" rx="4" fill="#fff" filter="url(#shadow)"/>
              <rect x="8" y="12" width="29" height="4" rx="2" fill="#c4d8ff"/>
              <rect x="8" y="22" width="22" height="4" rx="2" fill="#e8f0ff"/>
              <rect x="8" y="32" width="25" height="4" rx="2" fill="#e8f0ff"/>
            </g>
            
            <!-- 另一个漂浮的文件 -->
            <g class="floating-file-2" transform="translate(280, 180)">
              <rect x="0" y="0" width="40" height="50" rx="4" fill="#fff" filter="url(#shadow)"/>
              <rect x="6" y="10" width="28" height="3" rx="1.5" fill="#c4d8ff"/>
              <rect x="6" y="18" width="20" height="3" rx="1.5" fill="#e8f0ff"/>
              <rect x="6" y="26" width="24" height="3" rx="1.5" fill="#e8f0ff"/>
            </g>
            
            <!-- 连接箭头 -->
            <path class="connection-line" d="M140 110 Q180 90 210 110" stroke="#a8c6ff" stroke-width="2" fill="none" stroke-dasharray="6,4"/>
          </svg>
        </div>
      </div>
      
    </div>
    
    <!-- 右侧登录区域 -->
    <div class="login-right">
      <!-- 顶部工具栏 -->
      <div class="login-header">
        <div class="header-tools">
          <button class="tool-btn" title="语言">
            <i class="fas fa-globe"></i>
          </button>
          <button class="tool-btn" title="主题">
            <i class="fas fa-moon"></i>
          </button>
        </div>
      </div>
      
      <!-- 登录表单区域 -->
      <div class="login-form-wrapper">
        <div class="login-form-container">
          <h1 class="form-title">欢迎回来</h1>
          <p class="form-subtitle">输入您的账号和密码登录</p>
          
          <form @submit.prevent="handleLogin" class="login-form">
            <!-- 角色显示 -->
            <div class="form-item">
              <div class="role-display">
                <div class="role-icon">
                  <i class="fas fa-user-shield"></i>
                </div>
                <span class="role-text">管理员</span>
              </div>
            </div>
            
            <!-- 用户名 -->
            <div class="form-item">
              <div class="input-wrapper">
                <input 
                  type="text" 
                  v-model="form.username"
                  placeholder="请输入用户名"
                  class="custom-input"
                  required
                />
              </div>
            </div>
            
            <!-- 密码 -->
            <div class="form-item">
              <div class="input-wrapper">
                <input 
                  :type="showPassword ? 'text' : 'password'"
                  v-model="form.password"
                  placeholder="请输入密码"
                  class="custom-input"
                  required
                />
                <button 
                  type="button" 
                  class="password-toggle"
                  @click="showPassword = !showPassword"
                >
                  <i :class="showPassword ? 'fas fa-eye' : 'fas fa-eye-slash'"></i>
                </button>
              </div>
            </div>
            
            <!-- 滑块验证码 -->
            <div class="form-item">
              <div class="slider-captcha" ref="sliderCaptcha">
                <div class="slider-track" :class="{ 'slider-success': sliderSuccess }">
                  <span class="slider-text" v-if="!sliderSuccess">按住滑块拖动</span>
                  <span class="slider-text success-text" v-else>
                    <i class="fas fa-check-circle"></i> 验证成功
                  </span>
                  <div class="slider-bg" :style="{ width: sliderWidth + 'px' }"></div>
                </div>
                <div 
                  class="slider-btn" 
                  :class="{ 'slider-success': sliderSuccess }"
                  :style="{ left: sliderWidth + 'px' }"
                  @mousedown="startDrag"
                  @touchstart="startDrag"
                >
                  <i class="fas fa-angle-double-right"></i>
                </div>
              </div>
            </div>
            
            <!-- 记住密码 & 忘记密码 -->
            <div class="form-item form-options">
              <label class="remember-me">
                <input type="checkbox" v-model="form.rememberMe" />
                <span class="checkbox-custom"></span>
                <span class="remember-text">记住密码</span>
              </label>
              <a href="#" class="forgot-link">忘记密码</a>
            </div>
            
            <!-- 登录按钮 -->
            <button 
              type="submit" 
              class="login-btn"
              :disabled="loading || !sliderSuccess"
            >
              <span v-if="loading" class="loading-wrapper">
                <i class="fas fa-spinner fa-spin"></i>
                登录中...
              </span>
              <span v-else>登录</span>
            </button>
            
            <!-- 错误提示 -->
            <div v-if="errorMessage" class="error-message">
              <i class="fas fa-exclamation-circle"></i>
              {{ errorMessage }}
            </div>
            
            <!-- 注册链接 -->
            <div class="register-link">
              <span>还没有账号？</span>
              <a href="#" class="link-text">注册</a>
            </div>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { adminApi } from '../api'

const router = useRouter()
const loading = ref(false)
const errorMessage = ref('')
const showPassword = ref(false)

// 滑块验证码相关
const sliderCaptcha = ref(null)
const sliderWidth = ref(0)
const sliderSuccess = ref(false)
const isDragging = ref(false)
const startX = ref(0)
const trackWidth = ref(0)

const form = reactive({
  role: 'admin',
  username: '',
  password: '',
  rememberMe: false
})

// 滑块拖动开始
const startDrag = (e) => {
  if (sliderSuccess.value) return
  isDragging.value = true
  startX.value = e.type.includes('touch') ? e.touches[0].clientX : e.clientX
  trackWidth.value = sliderCaptcha.value.offsetWidth - 40 // 减去滑块宽度
  
  document.addEventListener('mousemove', onDrag)
  document.addEventListener('mouseup', endDrag)
  document.addEventListener('touchmove', onDrag)
  document.addEventListener('touchend', endDrag)
}

// 滑块拖动中
const onDrag = (e) => {
  if (!isDragging.value) return
  e.preventDefault()
  
  const clientX = e.type.includes('touch') ? e.touches[0].clientX : e.clientX
  let moveX = clientX - startX.value
  
  // 限制拖动范围
  if (moveX < 0) moveX = 0
  if (moveX > trackWidth.value) moveX = trackWidth.value
  
  sliderWidth.value = moveX
  
  // 验证成功条件（拖动到最右侧）
  if (moveX >= trackWidth.value - 5) {
    sliderSuccess.value = true
    isDragging.value = false
    removeDragListeners()
  }
}

// 滑块拖动结束
const endDrag = () => {
  isDragging.value = false
  // 如果未成功，滑块回弹
  if (!sliderSuccess.value) {
    sliderWidth.value = 0
  }
  removeDragListeners()
}

// 移除事件监听
const removeDragListeners = () => {
  document.removeEventListener('mousemove', onDrag)
  document.removeEventListener('mouseup', endDrag)
  document.removeEventListener('touchmove', onDrag)
  document.removeEventListener('touchend', endDrag)
}

// 登录处理
const handleLogin = async () => {
  if (!sliderSuccess.value) {
    errorMessage.value = '请先完成滑块验证'
    return
  }
  
  loading.value = true
  errorMessage.value = ''

  try {
    const response = await adminApi.login({
      username: form.username,
      password: form.password,
      role: form.role
    })
    if (response.code === 200) {
      localStorage.setItem('adminToken', response.data.token)
      if (form.rememberMe) {
        localStorage.setItem('adminUser', JSON.stringify({
          username: form.username,
          role: form.role
        }))
      }
      router.push('/welcome')
    } else {
      errorMessage.value = response.message || '登录失败'
      // 重置滑块
      sliderSuccess.value = false
      sliderWidth.value = 0
    }
  } catch (error) {
    errorMessage.value = '登录失败，请检查网络或账号信息'
    // 重置滑块
    sliderSuccess.value = false
    sliderWidth.value = 0
  } finally {
    loading.value = false
  }
}

// 页面加载时检查是否有记住的用户
onMounted(() => {
  const savedUser = localStorage.getItem('adminUser')
  if (savedUser) {
    const user = JSON.parse(savedUser)
    form.username = user.username || ''
    form.role = user.role || 'super'
    form.rememberMe = true
  }
})

onUnmounted(() => {
  removeDragListeners()
})
</script>

<style scoped>
/* ============ 整体布局 ============ */
.login-container {
  display: flex;
  min-height: 100vh;
  width: 100%;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', sans-serif;
}

/* ============ 左侧区域 ============ */
.login-left {
  flex: 1;
  position: relative;
  background: linear-gradient(135deg, #f0f5ff 0%, #e6efff 50%, #f5f0ff 100%);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.login-left-bg {
  position: absolute;
  inset: 0;
  overflow: hidden;
}

/* 装饰圆形 */
.decoration-circle {
  position: absolute;
  border-radius: 50%;
  background: linear-gradient(135deg, rgba(79, 140, 255, 0.1), rgba(107, 140, 255, 0.05));
}

.circle-1 {
  width: 400px;
  height: 400px;
  top: -100px;
  right: -100px;
}

.circle-2 {
  width: 300px;
  height: 300px;
  bottom: 10%;
  left: -80px;
}

.circle-3 {
  width: 150px;
  height: 150px;
  top: 40%;
  right: 15%;
  background: rgba(79, 140, 255, 0.08);
}

.circle-4 {
  width: 80px;
  height: 80px;
  top: 20%;
  left: 20%;
  background: rgba(79, 140, 255, 0.06);
}

.circle-5 {
  width: 60px;
  height: 60px;
  bottom: 30%;
  right: 25%;
  background: rgba(139, 92, 246, 0.06);
}

/* Logo */
.left-logo {
  position: relative;
  z-index: 10;
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 32px 40px;
}

.logo-icon {
  width: 40px;
  height: 40px;
  background: linear-gradient(135deg, #4f8cff, #6b8cff);
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 20px;
}

.logo-text {
  font-size: 18px;
  font-weight: 600;
  color: #1a1a2e;
}

/* 插画区域 */
.illustration-area {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  padding-bottom: 140px;
  z-index: 10;
}

.illustration {
  width: 60%;
  max-width: 500px;
}

.login-illustration {
  width: 100%;
  height: auto;
}

/* 漂浮动画 */
@keyframes float {
  0%, 100% { transform: translate(40px, 60px) translateY(0px); }
  50% { transform: translate(40px, 60px) translateY(-10px); }
}

@keyframes float2 {
  0%, 100% { transform: translate(280px, 180px) translateY(0px); }
  50% { transform: translate(280px, 180px) translateY(-8px); }
}

.floating-file {
  animation: float 4s ease-in-out infinite;
}

.floating-file-2 {
  animation: float2 3.5s ease-in-out infinite;
}

.connection-line {
  animation: dash 2s linear infinite;
}

@keyframes dash {
  to { stroke-dashoffset: -20; }
}



/* ============ 右侧区域 ============ */
.login-right {
  width: 520px;
  min-width: 520px;
  background: #fff;
  display: flex;
  flex-direction: column;
}

/* 顶部工具栏 */
.login-header {
  padding: 24px 40px;
  display: flex;
  justify-content: flex-end;
}

.header-tools {
  display: flex;
  gap: 12px;
}

.tool-btn {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  border: none;
  background: transparent;
  color: #6b7280;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s;
}

.tool-btn:hover {
  background: #f3f4f6;
  color: #1a1a2e;
}

/* 登录表单区域 */
.login-form-wrapper {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 60px 60px;
}

.login-form-container {
  width: 100%;
  max-width: 360px;
}

.form-title {
  font-size: 32px;
  font-weight: 700;
  color: #1a1a2e;
  margin-bottom: 8px;
}

.form-subtitle {
  font-size: 14px;
  color: #6b7280;
  margin-bottom: 32px;
}

.login-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* 角色显示 */
.role-display {
  position: relative;
  display: flex;
  align-items: center;
  height: 48px;
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  padding: 0 16px;
}

.role-icon {
  color: #9ca3af;
  margin-right: 12px;
  font-size: 16px;
}

.role-text {
  font-size: 14px;
  color: #1a1a2e;
}

/* 输入框 */
.input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
}

.custom-input {
  width: 100%;
  height: 48px;
  padding: 0 40px 0 16px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  font-size: 14px;
  color: #1a1a2e;
  background: #fff;
  transition: all 0.3s;
  outline: none;
}

.custom-input::placeholder {
  color: #9ca3af;
}

.custom-input:hover,
.custom-input:focus {
  border-color: #4f8cff;
}

.password-toggle {
  position: absolute;
  right: 16px;
  top: 50%;
  transform: translateY(-50%);
  border: none;
  background: transparent;
  color: #9ca3af;
  cursor: pointer;
  font-size: 16px;
  padding: 4px;
  transition: color 0.3s;
}

.password-toggle:hover {
  color: #6b7280;
}

/* 滑块验证码 */
.slider-captcha {
  position: relative;
  height: 48px;
  user-select: none;
}

.slider-track {
  position: absolute;
  inset: 0;
  background: #f3f4f6;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  transition: all 0.3s;
}

.slider-track.slider-success {
  background: #dcfce7;
}

.slider-text {
  font-size: 14px;
  color: #9ca3af;
  z-index: 2;
  position: relative;
}

.slider-text.success-text {
  color: #22c55e;
  display: flex;
  align-items: center;
  gap: 6px;
}

.slider-bg {
  position: absolute;
  left: 0;
  top: 0;
  height: 100%;
  background: linear-gradient(90deg, #4f8cff, #6b8cff);
  border-radius: 8px;
  transition: width 0.1s;
}

.slider-btn {
  position: absolute;
  left: 0;
  top: 0;
  width: 48px;
  height: 48px;
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #9ca3af;
  cursor: pointer;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  transition: all 0.1s;
  z-index: 10;
}

.slider-btn:hover {
  color: #4f8cff;
}

.slider-btn.slider-success {
  background: #22c55e;
  border-color: #22c55e;
  color: #fff;
}

/* 选项区域 */
.form-options {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.remember-me {
  display: flex;
  align-items: center;
  cursor: pointer;
  font-size: 14px;
}

.remember-me input {
  display: none;
}

.checkbox-custom {
  width: 16px;
  height: 16px;
  border: 2px solid #d1d5db;
  border-radius: 4px;
  margin-right: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
}

.remember-me input:checked + .checkbox-custom {
  background: #4f8cff;
  border-color: #4f8cff;
}

.remember-me input:checked + .checkbox-custom::after {
  content: '\2713';
  color: #fff;
  font-size: 11px;
  font-weight: bold;
}

.remember-text {
  color: #4b5563;
}

.forgot-link {
  font-size: 14px;
  color: #4f8cff;
  text-decoration: none;
  transition: color 0.3s;
}

.forgot-link:hover {
  color: #3b7de9;
}

/* 登录按钮 */
.login-btn {
  height: 48px;
  background: linear-gradient(135deg, #4f8cff, #6b8cff);
  border: none;
  border-radius: 8px;
  color: #fff;
  font-size: 16px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 4px 12px rgba(79, 140, 255, 0.3);
}

.login-btn:hover:not(:disabled) {
  transform: translateY(-1px);
  box-shadow: 0 6px 16px rgba(79, 140, 255, 0.4);
}

.login-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.loading-wrapper {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

/* 错误提示 */
.error-message {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 16px;
  background: #fef2f2;
  border: 1px solid #fecaca;
  border-radius: 8px;
  color: #dc2626;
  font-size: 14px;
}

/* 注册链接 */
.register-link {
  text-align: center;
  font-size: 14px;
  color: #6b7280;
}

.link-text {
  color: #4f8cff;
  text-decoration: none;
  font-weight: 500;
}

.link-text:hover {
  color: #3b7de9;
}

/* ============ 响应式 ============ */
@media (max-width: 992px) {
  .login-left {
    display: none;
  }
  
  .login-right {
    width: 100%;
    min-width: auto;
  }
}

@media (max-width: 480px) {
  .login-form-wrapper {
    padding: 0 24px 40px;
  }
  
  .login-header {
    padding: 16px 24px;
  }
  
  .form-title {
    font-size: 28px;
  }
}
</style>
