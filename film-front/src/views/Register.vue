<template>
  <div class="register-container">
    <!-- 粒子背景 -->
    <div class="particles" id="particles"></div>

    <!-- 注册卡片 -->
    <div class="register-card">
      <!-- 顶部装饰线 -->
      <div class="card-header"></div>

      <!-- 标题区域 -->
      <div class="register-title">
        <h2>用户注册</h2>
        <p>注册后即可享受购票、收藏等专属服务</p>
      </div>

      <!-- 登录/注册切换标签 -->
      <div class="tab-switch">
        <a
          href="javascript:void(0)"
          class="tab-item"
          @click="goLogin"
        >登录</a>
        <a
          href="javascript:void(0)"
          class="tab-item active"
        >注册</a>
      </div>

      <!-- 注册成功提示 -->
      <div v-if="successMsg" class="success-message">
        <i class="fa-solid fa-check-circle"></i>
        <span>{{ successMsg }}</span>
      </div>

      <!-- 注册表单 -->
      <form @submit.prevent="handleRegister" class="register-form">
        <!-- 用户名 -->
        <div class="form-group">
          <input
            type="text"
            v-model="formData.username"
            class="form-input"
            placeholder="请设置用户名"
            autocomplete="off"
            @blur="validateField('username')"
            @focus="onFocus('username')"
          />
          <i class="form-icon fa-solid fa-user"></i>
          <span class="error-tip" v-if="errors.username">{{ errors.username }}</span>
        </div>

        <!-- 密码 -->
        <div class="form-group password-group">
          <input
            :type="showPassword ? 'text' : 'password'"
            v-model="formData.password"
            class="form-input password-input"
            placeholder="请设置密码（6-20位）"
            autocomplete="off"
            @blur="validateField('password')"
            @focus="onFocus('password')"
          />
          <i class="form-icon fa-solid fa-lock"></i>
          <button
            type="button"
            class="password-eye"
            @click="togglePassword('password', 'showPassword')"
          >
            <i :class="showPassword ? 'fa-solid fa-eye' : 'fa-solid fa-eye-slash'"></i>
          </button>
          <span class="error-tip" v-if="errors.password">{{ errors.password }}</span>
        </div>

        <!-- 确认密码 -->
        <div class="form-group password-group">
          <input
            :type="showConfirm ? 'text' : 'password'"
            v-model="formData.confirmPassword"
            class="form-input password-input"
            placeholder="请确认密码"
            autocomplete="off"
            @blur="validateField('confirmPassword')"
            @focus="onFocus('confirmPassword')"
          />
          <i class="form-icon fa-solid fa-shield-halved"></i>
          <button
            type="button"
            class="password-eye"
            @click="togglePassword('confirmPassword', 'showConfirm')"
          >
            <i :class="showConfirm ? 'fa-solid fa-eye' : 'fa-solid fa-eye-slash'"></i>
          </button>
          <span class="error-tip" v-if="errors.confirmPassword">{{ errors.confirmPassword }}</span>
        </div>

        <!-- 邮箱 -->
        <div class="form-group">
          <input
            type="text"
            v-model="formData.email"
            class="form-input"
            placeholder="请输入邮箱"
            autocomplete="off"
            @blur="validateField('email')"
            @focus="onFocus('email')"
          />
          <i class="form-icon fa-solid fa-envelope"></i>
          <span class="error-tip" v-if="errors.email">{{ errors.email }}</span>
        </div>

        <!-- 手机号 -->
        <div class="form-group">
          <input
            type="text"
            v-model="formData.phone"
            class="form-input"
            placeholder="请输入手机号"
            autocomplete="off"
            @blur="validateField('phone')"
            @focus="onFocus('phone')"
          />
          <i class="form-icon fa-solid fa-mobile-screen-button"></i>
          <span class="error-tip" v-if="errors.phone">{{ errors.phone }}</span>
        </div>

        <!-- 验证码 -->
        <div class="form-group code-group">
          <input
            type="text"
            v-model="formData.verifyCode"
            class="form-input code-input"
            placeholder="验证码"
            autocomplete="off"
            maxlength="6"
            @blur="validateField('verifyCode')"
            @focus="onFocus('verifyCode')"
          />
          <i class="form-icon fa-solid fa-key"></i>
          <button
            type="button"
            class="send-code-btn"
            :disabled="countdown > 0 || !formData.phone.trim()"
            @click="sendVerifyCode"
          >{{ countdown > 0 ? `${countdown}s后重发` : '发送验证码' }}</button>
          <span class="error-tip" v-if="errors.verifyCode">{{ errors.verifyCode }}</span>
        </div>

        <!-- 服务条款 -->
        <div class="form-group agree-group">
          <input type="checkbox" id="agree" v-model="formData.agree" />
          <label for="agree">
            我已阅读并同意
            <a href="javascript:void(0)" class="agreement-link" @click.stop>《服务条款》</a>
            和
            <a href="javascript:void(0)" class="agreement-link" @click.stop>《隐私政策》</a>
          </label>
          <span class="error-tip agree-error" v-if="errors.agree">{{ errors.agree }}</span>
        </div>

        <!-- 注册按钮 -->
        <button type="submit" class="register-btn">
          完成注册
          <i class="fa-solid fa-arrow-right"></i>
        </button>

        <!-- 已有账号 -->
        <div class="login-link">
          已有账号？<a href="javascript:void(0)" @click="goLogin">立即登录</a>
        </div>
      </form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { userApi } from '@/api'

const router = useRouter()

const formData = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  email: '',
  phone: '',
  verifyCode: '',
  agree: false
})

const errors = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  email: '',
  phone: '',
  verifyCode: '',
  agree: ''
})

const showPassword = ref(false)
const showConfirm = ref(false)
const successMsg = ref('')
const countdown = ref(0)  // 验证码倒计时
let countdownTimer = null

const goLogin = () => {
  router.push('/login')
}

// 发送验证码
const sendVerifyCode = async () => {
  if (!formData.phone.trim()) {
    errors.phone = '请先输入手机号'
    setInputStyle('phone', true)
    return
  }
  try {
    const res = await userApi.sendCode(formData.phone.trim())
    // 开发环境：后端返回了验证码，自动填入提示用户
    if (res.data) {
      formData.verifyCode = res.data
      errors.verifyCode = ''
    }
    // 开始60秒倒计时
    countdown.value = 60
    countdownTimer = setInterval(() => {
      countdown.value--
      if (countdown.value <= 0) {
        clearInterval(countdownTimer)
        countdownTimer = null
      }
    }, 1000)
  } catch (e) {
    errors.verifyCode = '验证码发送失败，请稍后重试'
  }
}

const togglePassword = (field, refName) => {
  if (refName === 'showPassword') {
    showPassword.value = !showPassword.value
  } else {
    showConfirm.value = !showConfirm.value
  }
}

const setInputStyle = (field, hasError) => {
  const selectors = {
    username: 'input[placeholder="请设置用户名"]',
    password: 'input[placeholder="请设置密码（6-20位）"]',
    confirmPassword: 'input[placeholder="请确认密码"]',
    email: 'input[placeholder="请输入邮箱"]',
    phone: 'input[placeholder="请输入手机号"]',
    verifyCode: 'input[placeholder="验证码"]'
  }
  const input = document.querySelector(selectors[field])
  if (!input) return
  input.style.borderColor = hasError ? '#ef4238' : '#e5e5e5'
}

const validateField = (field) => {
  let errorMsg = ''

  if (field === 'username') {
    if (!formData.username.trim()) {
      errorMsg = '请设置用户名'
    }
  } else if (field === 'password') {
    if (!formData.password) {
      errorMsg = '请设置密码'
    } else if (formData.password.length < 6 || formData.password.length > 20) {
      errorMsg = '密码长度需在6-20位之间'
    }
  } else if (field === 'confirmPassword') {
    if (!formData.confirmPassword) {
      errorMsg = '请确认密码'
    } else if (formData.confirmPassword !== formData.password) {
      errorMsg = '两次输入的密码不一致'
    }
  } else if (field === 'email') {
    if (!formData.email.trim()) {
      errorMsg = '请输入邮箱'
    } else {
      const emailReg = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/
      if (!emailReg.test(formData.email.trim())) {
        errorMsg = '邮箱格式无效，请输入正确邮箱'
      }
    }
  } else if (field === 'phone') {
    if (!formData.phone.trim()) {
      errorMsg = '请输入手机号'
    }
  } else if (field === 'verifyCode') {
    if (!formData.verifyCode.trim()) {
      errorMsg = '请输入验证码'
    } else if (formData.verifyCode.trim().length < 4) {
      errorMsg = '验证码格式不正确'
    }
  }

  errors[field] = errorMsg
  setInputStyle(field, !!errorMsg)
}

const onFocus = (field) => {
  errors[field] = ''
  setInputStyle(field, false)
}

const handleRegister = async () => {
  // 1. 校验所有字段
  let isPass = true
  ;['username', 'password', 'confirmPassword', 'email', 'phone', 'verifyCode'].forEach(field => {
    validateField(field)
    if (errors[field]) isPass = false
  })

  // 2. 校验服务条款
  if (!formData.agree) {
    errors.agree = '请阅读并同意服务条款和隐私政策'
    isPass = false
  } else {
    errors.agree = ''
  }

  if (!isPass) return

  try {
    await userApi.register({
      username: formData.username,
      password: formData.password,
      confirmPassword: formData.confirmPassword,
      phone: formData.phone,
      email: formData.email,
      verifyCode: formData.verifyCode
    })

    successMsg.value = '注册成功'
    setTimeout(() => {
      router.push('/')
    }, 1200)
  } catch (error) {
    console.error('注册失败:', error)
    const msg = error.response?.data?.message || error.message || '注册失败'
    if (msg.includes('验证码')) {
      errors.verifyCode = msg
      setInputStyle('verifyCode', true)
    } else if (msg.includes('手机号')) {
      errors.phone = msg
      setInputStyle('phone', true)
    } else if (msg.includes('邮箱')) {
      errors.email = msg
      setInputStyle('email', true)
    } else if (msg.includes('用户名') || msg.includes('账号') || msg.includes('已存在')) {
      errors.username = msg
      setInputStyle('username', true)
    } else {
      errors.username = msg
      setInputStyle('username', true)
    }
  }
}

// 初始化粒子背景
const initParticles = () => {
  const particles = document.getElementById('particles')
  if (!particles) return
  const particleCount = 30
  for (let i = 0; i < particleCount; i++) {
    const particle = document.createElement('div')
    particle.className = 'particle'
    const size = Math.random() * 6 + 2
    const left = Math.random() * 100
    const top = Math.random() * 100
    const delay = Math.random() * 20
    particle.style.width = size + 'px'
    particle.style.height = size + 'px'
    particle.style.left = left + '%'
    particle.style.top = top + '%'
    particle.style.animationDelay = delay + 's'
    particles.appendChild(particle)
  }
}

onMounted(() => {
  initParticles()
})
</script>

<style scoped>
/* 注册页面全局样式 - 1:1还原JSP原版 */
.register-container {
  width: 100%;
  min-height: calc(100vh - 220px);
  background: linear-gradient(120deg, #fff8f8 0%, #f8f8f8 100%);
  position: relative;
  overflow: hidden;
  padding: 40px 0;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* 粒子背景 */
.particles {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 0;
}
.particle {
  position: absolute;
  border-radius: 50%;
  background: rgba(239, 66, 56, 0.15);
  box-shadow: 0 0 8px rgba(239, 66, 56, 0.2);
  animation: float 20s infinite linear;
}
@keyframes float {
  0% { transform: translate(0, 0) rotate(0deg); }
  25% { transform: translate(30px, -20px) rotate(90deg); }
  50% { transform: translate(0, -40px) rotate(180deg); }
  75% { transform: translate(-30px, -20px) rotate(270deg); }
  100% { transform: translate(0, 0) rotate(360deg); }
}

/* 注册卡片（毛玻璃效果） */
.register-card {
  width: 100%;
  max-width: 420px;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(10px);
  border-radius: 16px;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.08);
  padding: 40px 30px;
  position: relative;
  z-index: 10;
  border: 1px solid rgba(239, 66, 56, 0.1);
}

/* 卡片顶部装饰线 */
.card-header {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 4px;
  background: linear-gradient(90deg, #ef4238, #d83026);
  border-top-left-radius: 16px;
  border-top-right-radius: 16px;
}

/* 标题区域 */
.register-title {
  text-align: center;
  margin-bottom: 25px;
  margin-top: 10px;
}
.register-title h2 {
  font-size: 24px;
  color: #333;
  font-weight: 700;
  margin: 0 0 8px;
}
.register-title p {
  font-size: 13px;
  color: #999;
  letter-spacing: 0.5px;
  margin: 0;
}

/* 登录/注册切换标签 */
.tab-switch {
  display: flex;
  justify-content: center;
  margin-bottom: 25px;
  border-bottom: 1px solid #f0f0f0;
}
.tab-item {
  padding: 0 18px 12px;
  font-size: 16px;
  color: #666;
  text-decoration: none;
  position: relative;
  transition: color 0.2s ease;
  cursor: pointer;
}
.tab-item.active {
  color: #ef4238;
}
.tab-item.active::after {
  content: '';
  position: absolute;
  bottom: -1px;
  left: 0;
  width: 100%;
  height: 2px;
  background-color: #ef4238;
  border-radius: 2px;
}
.tab-item:hover:not(.active) {
  color: #ef4238;
}

/* 注册成功提示 */
.success-message {
  display: flex;
  align-items: center;
  color: #4CAF50;
  font-size: 13px;
  margin-bottom: 20px;
  padding: 8px 12px;
  background-color: #f0fff4;
  border-radius: 6px;
  border: 1px solid #c6f6d5;
}
.success-message i {
  margin-right: 6px;
  font-size: 14px;
}

/* 表单 */
.register-form {
  width: 100%;
}
.form-group {
  position: relative;
  margin-bottom: 22px;
}
.form-input {
  width: 100%;
  height: 46px;
  padding: 0 16px 0 44px;
  border: 1px solid #e5e5e5;
  border-radius: 8px;
  font-size: 14px;
  color: #333;
  box-sizing: border-box;
  transition: all 0.2s ease;
  background-color: #fff;
  outline: none;
  font-family: inherit;
}
.form-input:focus {
  border-color: #ef4238;
  box-shadow: 0 0 0 2px rgba(239, 66, 56, 0.15);
}
.form-icon {
  position: absolute;
  left: 16px;
  top: 50%;
  transform: translateY(-50%);
  color: #999;
  font-size: 18px;
  transition: color 0.2s ease;
}
.form-input:focus + .form-icon {
  color: #ef4238;
}

/* 密码眼睛按钮 */
.password-group {
  position: relative;
}
.code-group {
  position: relative;
}
.password-eye {
  position: absolute;
  right: 130px;
  top: 50%;
  transform: translateY(-50%);
  background: transparent;
  border: none;
  color: #999;
  font-size: 16px;
  cursor: pointer;
  transition: color 0.2s ease;
  padding: 4px;
}
.password-eye:hover {
  color: #ef4238;
}

/* 验证码输入框和发送按钮 */
.code-input {
  padding-right: 120px !important;
}
.send-code-btn {
  position: absolute;
  right: 10px;
  top: 50%;
  transform: translateY(-50%);
  background: transparent;
  border: 1px solid #ef4238;
  color: #ef4238;
  font-size: 13px;
  padding: 6px 14px;
  border-radius: 20px;
  cursor: pointer;
  white-space: nowrap;
  transition: all 0.2s ease;
  font-family: inherit;
}
.send-code-btn:hover:not(:disabled) {
  background: #ef4238;
  color: #fff;
}
.send-code-btn:disabled {
  border-color: #ccc;
  color: #999;
  cursor: not-allowed;
}

/* 错误提示 */
.error-tip {
  display: block;
  margin-top: 6px;
  margin-left: 44px;
  font-size: 12px;
  color: #ef4238;
  line-height: 1.4;
}
.agree-error {
  margin-left: 0;
  margin-top: 8px;
}

/* 服务条款 */
.agree-group {
  display: flex;
  align-items: flex-start;
  margin-bottom: 28px;
  flex-wrap: wrap;
}
.agree-group input {
  margin-top: 3px;
  margin-right: 8px;
  accent-color: #ef4238;
  transform: scale(0.95);
  cursor: pointer;
}
.agree-group label {
  font-size: 12px;
  color: #666;
  line-height: 1.5;
  cursor: pointer;
  flex: 1;
}
.agreement-link {
  color: #ef4238;
  text-decoration: none;
}
.agreement-link:hover {
  text-decoration: underline;
}

/* 注册按钮 */
.register-btn {
  width: 100%;
  height: 48px;
  background: linear-gradient(135deg, #ef4238 0%, #d83026 100%);
  color: #fff;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  box-shadow: 0 4px 12px rgba(239, 66, 56, 0.2);
  font-family: inherit;
}
.register-btn:hover {
  background: linear-gradient(135deg, #d83026 0%, #c52820 100%);
  box-shadow: 0 6px 16px rgba(239, 66, 56, 0.3);
  transform: translateY(-2px);
}
.register-btn i {
  font-size: 14px;
}

/* 已有账号 */
.login-link {
  text-align: center;
  margin-top: 20px;
  font-size: 13px;
  color: #666;
}
.login-link a {
  color: #ef4238;
  text-decoration: none;
  font-weight: 500;
  cursor: pointer;
}
.login-link a:hover {
  text-decoration: underline;
}

/* 响应式 */
@media (max-width: 480px) {
  .register-card {
    width: 92%;
    padding: 35px 20px;
  }
  .form-input {
    padding: 0 14px 0 40px;
  }
  .form-icon {
    left: 14px;
    font-size: 16px;
  }
  .error-tip {
    margin-left: 40px;
  }
}
</style>
