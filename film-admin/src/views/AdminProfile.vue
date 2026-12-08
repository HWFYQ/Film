<template>
  <div class="profile-page">
    <!-- 加载中 -->
    <div class="page-loading" v-if="pageLoading">
      <i class="fas fa-spinner fa-spin"></i>
      <span>加载中...</span>
    </div>

    <!-- 加载失败 -->
    <div class="page-error" v-else-if="loadError">
      <i class="fas fa-exclamation-triangle"></i>
      <p>{{ loadError }}</p>
      <button class="btn btn-primary" @click="loadAdminInfo">
        <i class="fas fa-redo"></i> 重新加载
      </button>
    </div>

    <template v-else>
    <!-- ============ 顶部个人信息卡片 ============ -->
    <div class="profile-header-card">
      <div class="profile-bg"></div>
      <div class="profile-header-content">
        <div class="profile-avatar-wrapper">
          <div class="profile-avatar">
            <i class="fas fa-user-shield"></i>
          </div>
          <div class="profile-status-dot"></div>
        </div>
        <div class="profile-info">
          <h2 class="profile-name">{{ profile.username }}</h2>
          <p class="profile-role">
            <i class="fas fa-crown"></i>
            {{ profile.roleName }}
          </p>
          <p class="profile-email" v-if="profile.email">
            <i class="fas fa-envelope"></i>
            {{ profile.email }}
          </p>
          <p class="profile-phone" v-if="profile.phone">
            <i class="fas fa-phone-alt"></i>
            {{ profile.phoneMasked || profile.phone }}
          </p>
        </div>
        <div class="profile-meta">
          <div class="meta-item">
            <span class="meta-label">账号ID</span>
            <span class="meta-value">{{ profile.id }}</span>
          </div>
          <div class="meta-item">
            <span class="meta-label">注册时间</span>
            <span class="meta-value">{{ formatCreateTime(profile.createTime) }}</span>
          </div>
          <div class="meta-item">
            <span class="meta-label">账号状态</span>
            <span class="meta-value status-active">
              <span class="status-dot"></span>正常
            </span>
          </div>
        </div>
      </div>
    </div>

    <!-- ============ 内容区域 ============ -->
    <div class="profile-content">
      <!-- 左侧：基本信息 + 修改密码 -->
      <div class="profile-left">
        <!-- 基本信息 -->
        <div class="info-card">
          <div class="card-title">
            <i class="fas fa-id-card"></i>
            <span>基本信息</span>
          </div>
          <div class="info-list">
            <div class="info-row">
              <span class="info-label">用户名</span>
              <span class="info-value">{{ profile.username }}</span>
            </div>
            <div class="info-row">
              <span class="info-label">角色</span>
              <span class="info-value">
                <span class="role-tag">{{ profile.roleName }}</span>
              </span>
            </div>
            <div class="info-row">
              <span class="info-label">邮箱</span>
              <span class="info-value">{{ profile.email || '未设置' }}</span>
            </div>
            <div class="info-row">
              <span class="info-label">手机号</span>
              <span class="info-value">{{ profile.phoneMasked || profile.phone || '未设置' }}</span>
            </div>
            <div class="info-row">
              <span class="info-label">注册时间</span>
              <span class="info-value">{{ formatCreateTime(profile.createTime) || '未知' }}</span>
            </div>
            <div class="info-row info-row-action">
              <button class="btn btn-outline-primary btn-sm" @click="editBasicInfo">
                <i class="fas fa-edit"></i> 编辑资料
              </button>
            </div>
          </div>
        </div>

        <!-- 修改密码 -->
        <div class="info-card">
          <div class="card-title">
            <i class="fas fa-lock"></i>
            <span>修改密码</span>
          </div>
          <form class="password-form" @submit.prevent="handleChangePassword">
            <!-- 当前密码 -->
            <div class="form-group">
              <label class="form-label">当前密码</label>
              <div class="input-wrapper">
                <input
                  :type="showOldPwd ? 'text' : 'password'"
                  class="form-input"
                  v-model="passwordForm.oldPassword"
                  placeholder="请输入当前密码"
                  required
                />
                <button type="button" class="input-icon-btn" @click="showOldPwd = !showOldPwd">
                  <i :class="showOldPwd ? 'fas fa-eye' : 'fas fa-eye-slash'"></i>
                </button>
              </div>
            </div>

            <!-- 新密码 -->
            <div class="form-group">
              <label class="form-label">新密码</label>
              <div class="input-wrapper">
                <input
                  :type="showNewPwd ? 'text' : 'password'"
                  class="form-input"
                  v-model="passwordForm.newPassword"
                  placeholder="请输入新密码（至少6位）"
                  minlength="6"
                  required
                />
                <button type="button" class="input-icon-btn" @click="showNewPwd = !showNewPwd">
                  <i :class="showNewPwd ? 'fas fa-eye' : 'fas fa-eye-slash'"></i>
                </button>
              </div>
              <!-- 密码强度指示 -->
              <div class="password-strength" v-if="passwordForm.newPassword">
                <div class="strength-bar">
                  <div
                    class="strength-fill"
                    :class="'strength-' + passwordStrength.level"
                    :style="{ width: passwordStrength.percent + '%' }"
                  ></div>
                </div>
                <span class="strength-text" :class="'text-' + passwordStrength.level">
                  {{ passwordStrength.label }}
                </span>
              </div>
            </div>

            <!-- 确认新密码 -->
            <div class="form-group">
              <label class="form-label">确认新密码</label>
              <div class="input-wrapper">
                <input
                  :type="showConfirmPwd ? 'text' : 'password'"
                  class="form-input"
                  v-model="passwordForm.confirmPassword"
                  placeholder="请再次输入新密码"
                  required
                />
                <button type="button" class="input-icon-btn" @click="showConfirmPwd = !showConfirmPwd">
                  <i :class="showConfirmPwd ? 'fas fa-eye' : 'fas fa-eye-slash'"></i>
                </button>
              </div>
              <p class="form-hint error" v-if="passwordMismatch">
                <i class="fas fa-exclamation-circle"></i> 两次输入的密码不一致
              </p>
            </div>

            <!-- 提交按钮 -->
            <button
              type="submit"
              class="btn btn-primary btn-block"
              :disabled="pwdLoading || passwordMismatch"
            >
              <span v-if="pwdLoading">
                <i class="fas fa-spinner fa-spin"></i> 修改中...
              </span>
              <span v-else>
                <i class="fas fa-check"></i> 确认修改
              </span>
            </button>

            <!-- 成功/失败提示 -->
            <div v-if="pwdMessage" class="form-message" :class="pwdSuccess ? 'msg-success' : 'msg-error'">
              <i :class="pwdSuccess ? 'fas fa-check-circle' : 'fas fa-exclamation-circle'"></i>
              {{ pwdMessage }}
            </div>
          </form>
        </div>
      </div>

      <!-- 右侧：账号安全 + 操作日志 -->
      <div class="profile-right">
        <!-- 账号安全 -->
        <div class="info-card">
          <div class="card-title">
            <i class="fas fa-shield-alt"></i>
            <span>账号安全</span>
          </div>
          <div class="security-list">
            <div class="security-item">
              <div class="security-info">
                <i class="fas fa-key security-icon icon-green"></i>
                <div>
                  <div class="security-name">登录密码</div>
                  <div class="security-desc">建议定期更换密码以保证安全</div>
                </div>
              </div>
              <span class="security-status safe">安全</span>
            </div>
            <div class="security-item">
              <div class="security-info">
                <i class="fas fa-mobile-alt security-icon icon-blue"></i>
                <div>
                  <div class="security-name">手机绑定</div>
                  <div class="security-desc" v-if="profile.phone">已绑定手机号 {{ profile.phoneMasked || profile.phone }}</div>
                  <div class="security-desc" v-else>暂未绑定手机号</div>
                </div>
              </div>
              <span class="security-status safe" v-if="profile.phone">已绑定</span>
              <span class="security-status warn" v-else>未绑定</span>
            </div>
            <div class="security-item">
              <div class="security-info">
                <i class="fas fa-envelope security-icon icon-purple"></i>
                <div>
                  <div class="security-name">邮箱绑定</div>
                  <div class="security-desc" v-if="profile.email">已绑定邮箱 {{ profile.email }}</div>
                  <div class="security-desc" v-else>暂未绑定邮箱</div>
                </div>
              </div>
              <span class="security-status safe" v-if="profile.email">已绑定</span>
              <span class="security-status warn" v-else>未绑定</span>
            </div>
            <div class="security-item">
              <div class="security-info">
                <i class="fas fa-shield-virus security-icon icon-orange"></i>
                <div>
                  <div class="security-name">两步验证</div>
                  <div class="security-desc">开启后登录需要短信验证码</div>
                </div>
              </div>
              <span class="security-status warn">未开启</span>
            </div>
          </div>
        </div>

        <!-- 最近操作日志 -->
        <div class="info-card">
          <div class="card-title">
            <i class="fas fa-history"></i>
            <span>最近操作</span>
          </div>
          <div class="log-list">
            <div class="log-item" v-for="(log, index) in operationLogs" :key="index">
              <div class="log-dot" :class="'log-' + log.type"></div>
              <div class="log-content">
                <div class="log-title">{{ log.title }}</div>
                <div class="log-time">{{ log.time }}</div>
              </div>
            </div>
          </div>
        </div>

        <!-- 快捷操作 -->
        <div class="info-card">
          <div class="card-title">
            <i class="fas fa-bolt"></i>
            <span>快捷操作</span>
          </div>
          <div class="quick-actions">
            <button class="quick-btn" @click="$router.push('/welcome')">
              <i class="fas fa-tachometer-alt"></i>
              <span>后台首页</span>
            </button>
            <button class="quick-btn" @click="$router.push('/movie/list')">
              <i class="fas fa-film"></i>
              <span>电影管理</span>
            </button>
            <button class="quick-btn" @click="$router.push('/order/list')">
              <i class="fas fa-shopping-cart"></i>
              <span>订单管理</span>
            </button>
            <button class="quick-btn" @click="$router.push('/user/list')">
              <i class="fas fa-users"></i>
              <span>用户管理</span>
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- ============ 编辑资料弹窗 ============ -->
    <div class="modal-overlay" v-if="showEditModal" @click.self="showEditModal = false">
      <div class="modal-dialog">
        <div class="modal-header">
          <h3>编辑个人资料</h3>
          <button class="modal-close" @click="showEditModal = false">
            <i class="fas fa-times"></i>
          </button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label class="form-label">用户名</label>
            <input type="text" class="form-input" v-model="editForm.username" disabled />
          </div>
          <div class="form-group">
            <label class="form-label">邮箱</label>
            <input type="email" class="form-input" v-model="editForm.email" placeholder="请输入邮箱" />
          </div>
          <div class="form-group">
            <label class="form-label">手机号</label>
            <input type="text" class="form-input" v-model="editForm.phone" placeholder="请输入手机号" maxlength="11" />
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-outline-secondary" @click="showEditModal = false">取消</button>
          <button class="btn btn-primary" @click="saveProfile" :disabled="editLoading">
            <i v-if="editLoading" class="fas fa-spinner fa-spin"></i>
            <i v-else class="fas fa-save"></i>
            {{ editLoading ? '保存中...' : '保存' }}
          </button>
        </div>
      </div>
    </div>
    </template>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { adminApi } from '../api/index.js'

// ============ 加载状态 ============
const pageLoading = ref(true)
const loadError = ref('')

// ============ 个人资料（来自数据库） ============
const profile = reactive({
  id: null,
  username: '',
  role: '',
  roleName: '',
  email: '',
  phone: '',
  phoneMasked: '',
  avatar: '',
  createTime: ''
})

// 从API加载管理员信息
const loadAdminInfo = async () => {
  pageLoading.value = true
  loadError.value = ''
  try {
    const res = await adminApi.getCurrentAdmin()
    if (res.code === 200 && res.data) {
      const user = res.data
      profile.id = user.id || null
      profile.username = user.username || ''
      profile.role = user.role || ''
      profile.email = user.email || ''
      profile.phone = user.phone || ''
      profile.createTime = user.createTime || ''
      
      // 角色名称映射
      if (user.role === 'super') {
        profile.roleName = '超级管理员'
      } else {
        profile.roleName = '管理员'
      }
      
      // 手机号脱敏
      if (user.phone && user.phone.length === 11) {
        profile.phoneMasked = user.phone.substring(0, 3) + '****' + user.phone.substring(7)
      } else {
        profile.phoneMasked = user.phone || ''
      }
    } else {
      loadError.value = res.message || '获取管理员信息失败'
    }
  } catch (e) {
    loadError.value = e.message || '请求失败，请检查网络'
  } finally {
    pageLoading.value = false
  }
}

// ============ 编辑资料弹窗 ============
const showEditModal = ref(false)
const editLoading = ref(false)
const editForm = reactive({
  username: '',
  email: '',
  phone: ''
})

const editBasicInfo = () => {
  editForm.username = profile.username
  editForm.email = profile.email || ''
  editForm.phone = profile.phone || ''
  showEditModal.value = true
}

const saveProfile = async () => {
  editLoading.value = true
  try {
    const res = await adminApi.updateProfile({
      email: editForm.email,
      phone: editForm.phone
    })
    if (res.code === 200) {
      profile.email = editForm.email
      profile.phone = editForm.phone
      if (editForm.phone && editForm.phone.length === 11) {
        profile.phoneMasked = editForm.phone.substring(0, 3) + '****' + editForm.phone.substring(7)
      }
      showEditModal.value = false
      alert('个人资料已更新！')
    } else {
      alert(res.message || '更新失败')
    }
  } catch (e) {
    alert(e.message || '更新失败，请检查网络')
  } finally {
    editLoading.value = false
  }
}

// ============ 修改密码 ============
const showOldPwd = ref(false)
const showNewPwd = ref(false)
const showConfirmPwd = ref(false)
const pwdLoading = ref(false)
const pwdMessage = ref('')
const pwdSuccess = ref(false)

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const passwordMismatch = computed(() => {
  return passwordForm.confirmPassword && passwordForm.newPassword !== passwordForm.confirmPassword
})

// 密码强度计算
const passwordStrength = computed(() => {
  const pwd = passwordForm.newPassword
  if (!pwd) return { level: '', percent: 0, label: '' }

  let score = 0
  if (pwd.length >= 6) score++
  if (pwd.length >= 10) score++
  if (/[a-z]/.test(pwd) && /[A-Z]/.test(pwd)) score++
  if (/\d/.test(pwd)) score++
  if (/[!@#$%^&*(),.?":{}|<>]/.test(pwd)) score++

  if (score <= 2) return { level: 'weak', percent: 33, label: '弱' }
  if (score <= 3) return { level: 'medium', percent: 66, label: '中等' }
  return { level: 'strong', percent: 100, label: '强' }
})

const handleChangePassword = async () => {
  if (!passwordForm.oldPassword) {
    pwdMessage.value = '请输入当前密码'
    pwdSuccess.value = false
    return
  }
  if (passwordForm.newPassword.length < 6) {
    pwdMessage.value = '新密码至少需要6位字符'
    pwdSuccess.value = false
    return
  }
  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    pwdMessage.value = '两次输入的密码不一致'
    pwdSuccess.value = false
    return
  }
  if (passwordForm.oldPassword === passwordForm.newPassword) {
    pwdMessage.value = '新密码不能与当前密码相同'
    pwdSuccess.value = false
    return
  }

  pwdLoading.value = true
  pwdMessage.value = ''

  try {
    const res = await adminApi.changePassword({
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    })
    if (res.code === 200) {
      pwdSuccess.value = true
      pwdMessage.value = '密码修改成功！'
      passwordForm.oldPassword = ''
      passwordForm.newPassword = ''
      passwordForm.confirmPassword = ''
    } else {
      pwdSuccess.value = false
      pwdMessage.value = res.message || '密码修改失败'
    }
  } catch (e) {
    pwdSuccess.value = false
    pwdMessage.value = e.message || '密码修改失败，请检查网络'
  } finally {
    pwdLoading.value = false
  }
}

// ============ 最近操作日志（前端会话记录） ============
const operationLogs = ref([
  { type: 'login', title: '登录后台管理系统', time: formatTime(new Date()) },
])

// ============ 工具函数 ============
function formatTime(date) {
  return date.toLocaleString('zh-CN', {
    year: 'numeric', month: '2-digit', day: '2-digit',
    hour: '2-digit', minute: '2-digit', hour12: false
  })
}

function formatCreateTime(timeStr) {
  if (!timeStr) return ''
  const date = new Date(timeStr)
  return date.toLocaleString('zh-CN', {
    year: 'numeric', month: '2-digit', day: '2-digit',
    hour: '2-digit', minute: '2-digit', second: '2-digit', hour12: false
  })
}

// ============ 初始化 ============
onMounted(() => {
  loadAdminInfo()
})
</script>

<style scoped>
/* ============ 加载与错误状态 ============ */
.page-loading,
.page-error {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 20px;
  color: #8c9ba5;
  font-size: 15px;
  gap: 12px;
}

.page-loading i {
  font-size: 32px;
  color: #4f8cff;
}

.page-error i {
  font-size: 40px;
  color: #ea4335;
}

.page-error p {
  color: #5a6c7d;
  margin: 0;
}

.profile-page {
  padding: 20px;
  background: #f5f7fa;
  min-height: 100vh;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', sans-serif;
}

/* ============ 顶部个人信息卡片 ============ */
.profile-header-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
  margin-bottom: 20px;
  position: relative;
}

.profile-bg {
  height: 100px;
  background: linear-gradient(135deg, #a8c5ff 0%, #b8d4ff 50%, #d4c4ff 100%);
}

.profile-header-content {
  display: flex;
  align-items: flex-end;
  gap: 24px;
  padding: 0 24px 24px;
  margin-top: -30px;
}

.profile-avatar-wrapper {
  position: relative;
  flex-shrink: 0;
  margin-top: -50px;
}

.profile-avatar {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background: linear-gradient(135deg, #8ab4f8, #a0c4ff);
  display: flex;
  align-items: center;
  justify-content: center;
  border: 4px solid #fff;
  box-shadow: 0 4px 12px rgba(130, 170, 240, 0.3);
}

.profile-avatar i {
  font-size: 36px;
  color: #fff;
}

.profile-status-dot {
  position: absolute;
  bottom: 4px;
  right: 4px;
  width: 16px;
  height: 16px;
  border-radius: 50%;
  background: #34a853;
  border: 3px solid #fff;
}

.profile-info {
  flex: 1;
}

.profile-name {
  font-size: 22px;
  font-weight: 700;
  color: #1a1a2e;
  margin: 0 0 4px;
}

.profile-role {
  font-size: 13px;
  color: #8c9ba5;
  margin: 0 0 4px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.profile-role i {
  color: #fbbc04;
  font-size: 12px;
}

.profile-email {
  font-size: 13px;
  color: #8c9ba5;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 6px;
}

.profile-phone {
  font-size: 13px;
  color: #8c9ba5;
  margin: 2px 0 0;
  display: flex;
  align-items: center;
  gap: 6px;
}

.profile-meta {
  display: flex;
  gap: 32px;
  flex-shrink: 0;
}

.meta-item {
  text-align: center;
}

.meta-label {
  display: block;
  font-size: 12px;
  color: #8c9ba5;
  margin-bottom: 4px;
}

.meta-value {
  display: block;
  font-size: 14px;
  color: #1a1a2e;
  font-weight: 500;
}

.status-active {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  color: #34a853 !important;
}

.status-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #34a853;
}

/* ============ 内容区域 ============ */
.profile-content {
  display: grid;
  grid-template-columns: 1fr 380px;
  gap: 20px;
}

.profile-left,
.profile-right {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* ============ 信息卡片 ============ */
.info-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
}

.card-title {
  font-size: 15px;
  font-weight: 600;
  color: #1a1a2e;
  margin-bottom: 16px;
  display: flex;
  align-items: center;
  gap: 8px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f2f5;
}

.card-title i {
  color: #4f8cff;
  font-size: 16px;
}

/* ============ 基本信息列表 ============ */
.info-list {
  display: flex;
  flex-direction: column;
}

.info-row {
  display: flex;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f8f9fa;
}

.info-row:last-child {
  border-bottom: none;
}

.info-label {
  width: 80px;
  font-size: 13px;
  color: #8c9ba5;
  flex-shrink: 0;
}

.info-value {
  font-size: 14px;
  color: #1a1a2e;
  font-weight: 500;
}

.role-tag {
  display: inline-block;
  padding: 2px 10px;
  border-radius: 4px;
  background: #f0f4ff;
  color: #4f8cff;
  font-size: 12px;
}

.info-row-action {
  padding-top: 16px;
}

/* ============ 按钮样式 ============ */
.btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 8px 20px;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  border: 1px solid transparent;
  transition: all 0.3s;
  font-family: inherit;
}

.btn-sm {
  padding: 6px 14px;
  font-size: 13px;
}

.btn-primary {
  background: linear-gradient(135deg, #7aaaf0, #8ab4f8);
  color: #fff;
  border: none;
  box-shadow: 0 2px 8px rgba(120, 170, 240, 0.3);
}

.btn-primary:hover:not(:disabled) {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(79, 140, 255, 0.4);
}

.btn-primary:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-block {
  width: 100%;
  padding: 12px;
}

.btn-outline-primary {
  background: #fff;
  color: #4f8cff;
  border: 1px solid #4f8cff;
}

.btn-outline-primary:hover {
  background: #f0f4ff;
}

.btn-outline-secondary {
  background: #fff;
  color: #5a6c7d;
  border: 1px solid #e8ecf1;
}

.btn-outline-secondary:hover {
  background: #f5f7fa;
}

/* ============ 修改密码表单 ============ */
.password-form {
  margin-top: 4px;
}

.form-group {
  margin-bottom: 16px;
}

.form-label {
  display: block;
  font-size: 13px;
  color: #5a6c7d;
  margin-bottom: 6px;
  font-weight: 500;
}

.input-wrapper {
  position: relative;
}

.form-input {
  width: 100%;
  height: 42px;
  padding: 0 40px 0 14px;
  border: 1px solid #e8ecf1;
  border-radius: 8px;
  font-size: 14px;
  color: #1a1a2e;
  background: #fff;
  outline: none;
  transition: all 0.3s;
  font-family: inherit;
  box-sizing: border-box;
}

.form-input:hover {
  border-color: #c4d8ff;
}

.form-input:focus {
  border-color: #4f8cff;
  box-shadow: 0 0 0 3px rgba(79, 140, 255, 0.1);
}

.form-input:disabled {
  background: #f5f7fa;
  color: #8c9ba5;
  cursor: not-allowed;
}

.form-textarea {
  height: auto;
  padding: 10px 14px;
  resize: vertical;
  min-height: 80px;
}

.input-icon-btn {
  position: absolute;
  right: 8px;
  top: 50%;
  transform: translateY(-50%);
  border: none;
  background: transparent;
  color: #b0bec5;
  cursor: pointer;
  font-size: 14px;
  padding: 4px;
  transition: color 0.3s;
}

.input-icon-btn:hover {
  color: #5a6c7d;
}

.form-hint {
  font-size: 12px;
  margin: 4px 0 0;
  display: flex;
  align-items: center;
  gap: 4px;
}

.form-hint.error {
  color: #ea4335;
}

.form-message {
  margin-top: 12px;
  padding: 10px 14px;
  border-radius: 8px;
  font-size: 13px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.msg-success {
  background: #e6f4ea;
  color: #34a853;
  border: 1px solid #ceead6;
}

.msg-error {
  background: #fce8e6;
  color: #ea4335;
  border: 1px solid #f5c6c2;
}

/* 密码强度 */
.password-strength {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-top: 8px;
}

.strength-bar {
  flex: 1;
  height: 4px;
  background: #f0f2f5;
  border-radius: 2px;
  overflow: hidden;
}

.strength-fill {
  height: 100%;
  border-radius: 2px;
  transition: width 0.3s;
}

.strength-weak {
  background: #ea4335;
}

.strength-medium {
  background: #fbbc04;
}

.strength-strong {
  background: #34a853;
}

.strength-text {
  font-size: 12px;
  font-weight: 500;
  min-width: 36px;
}

.text-weak {
  color: #ea4335;
}

.text-medium {
  color: #e8a838;
}

.text-strong {
  color: #34a853;
}

/* ============ 账号安全 ============ */
.security-list {
  display: flex;
  flex-direction: column;
}

.security-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 0;
  border-bottom: 1px solid #f8f9fa;
}

.security-item:last-child {
  border-bottom: none;
}

.security-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.security-icon {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
}

.icon-green {
  background: #e6f4ea;
  color: #34a853;
}

.icon-blue {
  background: #e8f0fe;
  color: #4285f4;
}

.icon-purple {
  background: #f3e8fd;
  color: #9c27b0;
}

.icon-orange {
  background: #fef7e0;
  color: #e8a838;
}

.security-name {
  font-size: 14px;
  color: #1a1a2e;
  font-weight: 500;
  margin-bottom: 2px;
}

.security-desc {
  font-size: 12px;
  color: #8c9ba5;
}

.security-status {
  font-size: 12px;
  font-weight: 500;
  padding: 4px 10px;
  border-radius: 4px;
}

.security-status.safe {
  background: #e6f4ea;
  color: #34a853;
}

.security-status.warn {
  background: #fef7e0;
  color: #e8a838;
}

/* ============ 操作日志 ============ */
.log-list {
  display: flex;
  flex-direction: column;
}

.log-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 12px 0;
  border-bottom: 1px solid #f8f9fa;
}

.log-item:last-child {
  border-bottom: none;
}

.log-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  margin-top: 5px;
  flex-shrink: 0;
}

.log-login {
  background: #4285f4;
}

.log-edit {
  background: #fbbc04;
}

.log-delete {
  background: #ea4335;
}

.log-add {
  background: #34a853;
}

.log-content {
  flex: 1;
  min-width: 0;
}

.log-title {
  font-size: 13px;
  color: #1a1a2e;
  margin-bottom: 4px;
}

.log-time {
  font-size: 11px;
  color: #b0bec5;
}

/* ============ 快捷操作 ============ */
.quick-actions {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
}

.quick-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px;
  border: 1px solid #e8ecf1;
  border-radius: 8px;
  background: #fff;
  color: #5a6c7d;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.3s;
  font-family: inherit;
}

.quick-btn:hover {
  background: #f0f4ff;
  border-color: #4f8cff;
  color: #4f8cff;
}

.quick-btn i {
  font-size: 14px;
}

/* ============ 编辑资料弹窗 ============ */
.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  backdrop-filter: blur(4px);
}

.modal-dialog {
  background: #fff;
  border-radius: 12px;
  width: 480px;
  max-width: 90vw;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15);
  animation: modalIn 0.3s ease;
}

@keyframes modalIn {
  from {
    opacity: 0;
    transform: translateY(-20px) scale(0.95);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

.modal-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 24px 0;
}

.modal-header h3 {
  margin: 0;
  font-size: 18px;
  color: #1a1a2e;
}

.modal-close {
  width: 32px;
  height: 32px;
  border: none;
  background: #f5f7fa;
  border-radius: 8px;
  color: #8c9ba5;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
}

.modal-close:hover {
  background: #e8ecf1;
  color: #1a1a2e;
}

.modal-body {
  padding: 20px 24px;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 0 24px 20px;
}

/* ============ 响应式 ============ */
@media (max-width: 1100px) {
  .profile-content {
    grid-template-columns: 1fr;
  }

  .profile-header-content {
    flex-wrap: wrap;
  }

  .profile-meta {
    width: 100%;
    justify-content: flex-start;
    margin-top: 16px;
    padding-top: 16px;
    border-top: 1px solid #f0f2f5;
  }
}

@media (max-width: 600px) {
  .profile-header-content {
    flex-direction: column;
    align-items: flex-start;
    text-align: center;
  }

  .profile-meta {
    justify-content: center;
    gap: 20px;
  }

  .profile-avatar-wrapper {
    align-self: center;
  }
}
</style>
