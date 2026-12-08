<template>
  <div class="login-container">
    <div class="login-box">
      <!-- 顶部标题 -->
      <div class="login-header">
        <h3>欢迎加入我们</h3>
        <p>登录或注册以获取更多精彩内容</p>
      </div>
      <!-- 登录/注册切换标签 -->
      <div class="tab-switch">
        <a
          href="javascript:void(0)"
          class="tab-item active"
        >登录</a>
        <a
          href="javascript:void(0)"
          class="tab-item"
          @click="goRegister"
        >注册</a>
      </div>
      <!-- 登录表单 -->
      <form @submit.prevent="handleLogin" class="login-form">
        <!-- 账号输入框 -->
        <div class="form-group">
          <input
            type="text"
            v-model="formData.account"
            class="form-input"
            placeholder="请输入手机号、用户名或邮箱"
            autocomplete="off"
            @blur="validateField('account')"
            @focus="onFocus('account')"
          />
          <i class="form-icon fa-solid fa-user"></i>
          <span class="error-tip" v-if="errors.account">{{ errors.account }}</span>
        </div>
        <!-- 密码输入框 -->
        <div class="form-group">
          <input
            type="password"
            v-model="formData.password"
            class="form-input"
            placeholder="请输入密码"
            @blur="validateField('password')"
            @focus="onFocus('password')"
          />
          <i class="form-icon fa-solid fa-lock"></i>
          <span class="error-tip" v-if="errors.password">{{ errors.password }}</span>
        </div>
        <!-- 验证码区域 -->
        <div class="form-group">
          <div class="verify-group">
            <div class="verify-input-wrap">
              <input
                type="text"
                v-model="formData.verifyCode"
                class="form-input verify-input"
                placeholder="验证码"
                autocomplete="off"
                maxlength="4"
                @blur="validateField('verifyCode')"
                @focus="onFocus('verifyCode')"
              />
              <i class="form-icon fa-solid fa-shield-halved"></i>
            </div>
            <img
              :src="verifyCodeImage"
              alt="验证码"
              class="verify-img"
              @click="refreshVerifyCode"
            />
            <button type="button" class="refresh-btn" @click="refreshVerifyCode" title="刷新验证码">
              <i class="fa-solid fa-sync-alt"></i>
            </button>
          </div>
          <span class="error-tip" v-if="errors.code">{{ errors.code }}</span>
        </div>
        <!-- 记住我 -->
        <div class="remember-me">
          <input type="checkbox" id="rememberMe" v-model="formData.rememberMe" />
          <label for="rememberMe">记住我</label>
        </div>
        <!-- 登录按钮 -->
        <button type="submit" class="login-btn">
          登录
          <i class="fa-solid fa-arrow-right"></i>
        </button>
        <!-- 注册链接 -->
        <div class="register-link-wrap">
          <a href="javascript:void(0)" class="register-link" @click="goRegister">
            还没有账号?立即注册
          </a>
        </div>
      </form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { userApi } from '@/api'
import { useUserStore } from '@/store/user'
import Cookies from 'js-cookie'

const router = useRouter()
const userStore = useUserStore()

const formData = reactive({
  account: '',
  password: '',
  verifyCode: '',
  rememberMe: false
})

const errors = reactive({
  account: '',
  password: '',
  code: ''
})

const verifyCodeImage = ref('')
const verifyToken = ref('')

const refreshVerifyCode = async () => {
  try {
    const res = await userApi.getVerifyCode()
    verifyCodeImage.value = res.data.image
    verifyToken.value = res.data.verifyToken
  } catch (error) {
    console.error('获取验证码失败:', error)
  }
}

const goRegister = () => {
  router.push('/register')
}

const setInputStyle = (field, hasError) => {
  const input = document.querySelector(`input[placeholder*="${field === 'account' ? '手机号' : field === 'password' ? '密码' : '验证码'}"]`)
  if (!input) return
  if (hasError) {
    input.style.borderColor = '#ef4238'
    input.style.boxShadow = '0 0 0 1px rgba(239, 66, 56, 0.2)'
  } else {
    input.style.borderColor = '#e5e5e5'
    input.style.boxShadow = 'none'
  }
}

const validateField = (field) => {
  let errorMsg = ''
  if (field === 'account') {
    if (!formData.account.trim()) {
      errorMsg = '请输入手机号、用户名或邮箱'
    } else if (formData.account.includes('@')) {
      const emailReg = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/
      if (!emailReg.test(formData.account.trim())) {
        errorMsg = '邮箱格式无效，请输入正确邮箱'
      }
    }
    errors.account = errorMsg
    setInputStyle('account', !!errorMsg)
  } else if (field === 'password') {
    if (!formData.password) {
      errorMsg = '请输入密码'
    }
    errors.password = errorMsg
    setInputStyle('password', !!errorMsg)
  } else if (field === 'verifyCode') {
    if (!formData.verifyCode.trim()) {
      errorMsg = '请输入验证码'
    }
    errors.code = errorMsg
    setInputStyle('verifyCode', !!errorMsg)
  }
}

const onFocus = (field) => {
  if (field === 'account') errors.account = ''
  if (field === 'password') errors.password = ''
  if (field === 'verifyCode') errors.code = ''
}

const handleLogin = async () => {
  // 全量校验
  let isPass = true
  ;['account', 'password', 'verifyCode'].forEach(field => {
    validateField(field)
    if (field === 'account' && errors.account) isPass = false
    if (field === 'password' && errors.password) isPass = false
    if (field === 'verifyCode' && errors.code) isPass = false
  })

  if (!isPass) return

  try {
    const res = await userApi.login({
      account: formData.account,
      password: formData.password,
      verifyCode: formData.verifyCode,
      rememberMe: formData.rememberMe ? 'on' : '',
      verifyToken: verifyToken.value
    })

    const { token, user } = res.data
    userStore.setToken(token)
    userStore.setUser(user)

    if (formData.rememberMe) {
      Cookies.set('token', token, { expires: 7 })
      Cookies.set('remember_account', formData.account, { expires: 7 })
      Cookies.set('remember_password', formData.password, { expires: 7 })
    } else {
      Cookies.set('token', token, { expires: 1 })
    }

    const redirectUrl = userStore.getRedirectUrl()
      router.push(redirectUrl || '/')
  } catch (error) {
    console.error('登录失败:', error)
    const msg = error.response?.data?.message || error.message || '登录失败'
    if (msg.includes('验证码')) {
      errors.code = msg
    } else if (msg.includes('密码')) {
      errors.password = msg
    } else {
      errors.account = msg
    }
    refreshVerifyCode()
  }
}

onMounted(() => {
  const rememberedAccount = Cookies.get('remember_account')
  if (rememberedAccount) {
    formData.account = rememberedAccount
    formData.password = Cookies.get('remember_password') || ''
    formData.rememberMe = true
  }
  refreshVerifyCode()
})
</script>

<style scoped>
/* 登录页面全局样式 - 1:1还原JSP原版 */
.login-container {
  width: 100%;
  min-height: calc(100vh - 220px);
  padding: 50px 0;
  background-color: #f8f8f8;
  background-image: linear-gradient(120deg, #fdfbfb 0%, #f8f8f8 100%);
  display: flex;
  align-items: center;
  justify-content: center;
}

.login-box {
  width: 350px;
  background-color: #fff;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  padding: 35px 28px;
  position: relative;
  overflow: hidden;
}

/* 顶部欢迎标题 */
.login-header {
  text-align: center;
  margin-bottom: 30px;
}
.login-header h3 {
  font-size: 20px;
  color: #333;
  font-weight: 600;
  margin: 0 0 6px;
}
.login-header p {
  font-size: 13px;
  color: #999;
  letter-spacing: 0.5px;
  margin: 0;
}

/* 登录/注册切换标签 */
.tab-switch {
  display: flex;
  justify-content: center;
  margin-bottom: 30px;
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

/* 表单样式 */
.login-form {
  width: 100%;
}
.form-group {
  position: relative;
  margin-bottom: 22px;
}
.form-input {
  width: 100%;
  height: 44px;
  padding: 0 14px 0 40px;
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
  left: 14px;
  top: 50%;
  transform: translateY(-50%);
  color: #999;
  font-size: 16px;
  transition: color 0.2s ease;
}
.form-input:focus + .form-icon {
  color: #ef4238;
}

/* 错误提示 */
.error-tip {
  display: block;
  margin-top: 6px;
  margin-left: 40px;
  font-size: 12px;
  color: #ef4238;
  line-height: 1.4;
}

/* 验证码区域 */
.verify-group {
  display: flex;
  align-items: center;
  gap: 10px;
}
.verify-input-wrap {
  position: relative;
  flex: 1;
}
.verify-input {
  width: 100%;
  height: 44px;
  padding: 0 14px 0 40px;
}
.verify-img {
  width: 100px;
  height: 44px;
  border-radius: 8px;
  cursor: pointer;
  object-fit: contain;
  background-color: #f5f5f5;
  border: 1px solid #e5e5e5;
  transition: all 0.2s ease;
}
.verify-img:hover {
  border-color: #ef4238;
  background-color: #fff;
}
.refresh-btn {
  width: 44px;
  height: 44px;
  border: 1px solid #e5e5e5;
  border-radius: 8px;
  background-color: #fff;
  color: #666;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s ease;
  padding: 0;
}
.refresh-btn:hover {
  background-color: #fff5f5;
  border-color: #ef4238;
  color: #ef4238;
  transform: rotate(15deg);
}
.refresh-btn i {
  font-size: 16px;
}

/* 记住我 */
.remember-me {
  font-size: 13px;
  color: #666;
  margin-bottom: 25px;
  display: flex;
  align-items: center;
}
.remember-me input {
  margin-right: 6px;
  accent-color: #ef4238;
  transform: scale(0.95);
  cursor: pointer;
}
.remember-me label {
  cursor: pointer;
  transition: color 0.2s ease;
}
.remember-me label:hover {
  color: #ef4238;
}

/* 登录按钮 */
.login-btn {
  width: 100%;
  height: 46px;
  background: linear-gradient(135deg, #ef4238 0%, #d83026 100%);
  color: #fff;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  box-shadow: 0 4px 12px rgba(239, 66, 56, 0.2);
  font-family: inherit;
}
.login-btn:hover {
  background: linear-gradient(135deg, #d83026 0%, #c52820 100%);
  box-shadow: 0 6px 16px rgba(239, 66, 56, 0.3);
  transform: translateY(-2px);
}
.login-btn i {
  font-size: 14px;
}

/* 注册链接 */
.register-link-wrap {
  text-align: center;
  margin-top: 20px;
  font-size: 13px;
}
.register-link {
  color: #ef4238;
  text-decoration: none;
  transition: all 0.2s ease;
  font-weight: 500;
  cursor: pointer;
}
.register-link:hover {
  text-decoration: underline;
  color: #d83026;
}

/* 响应式 */
@media (max-width: 400px) {
  .login-box {
    width: 92%;
    padding: 30px 20px;
  }
  .verify-group {
    gap: 8px;
  }
  .verify-img {
    width: 90px;
  }
}
</style>
