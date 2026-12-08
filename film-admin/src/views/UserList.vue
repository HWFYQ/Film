<template>
  <div class="fade-in">
    <!-- ========== 顶部操作栏 ========== -->
    <div class="card shadow mb-4">
      <div class="card-header py-3 d-flex flex-row align-items-center justify-content-between">
        <h6 class="m-0 font-weight-bold text-primary page-title">
          <i class="fas fa-users mr-2"></i>用户管理
        </h6>
        <div v-show="showSearchPanel" class="header-search-row">
          <div class="search-inline-item">
            <label>用户名</label>
            <input type="text" class="search-inline-input" placeholder="输入用户名" v-model="advSearchForm.username" @keyup.enter="doAdvancedSearch" />
          </div>
          <div class="search-inline-item">
            <label>手机号</label>
            <input type="text" class="search-inline-input" placeholder="输入手机号" v-model="advSearchForm.phone" @keyup.enter="doAdvancedSearch" />
          </div>
          <div class="search-inline-item">
            <label>邮箱</label>
            <input type="text" class="search-inline-input" placeholder="输入邮箱" v-model="advSearchForm.email" @keyup.enter="doAdvancedSearch" />
          </div>
          <div class="header-search-actions">
            <button class="btn-search-reset" @click="resetAdvancedSearch"><i class="fas fa-redo"></i></button>
            <button class="btn-search-go" @click="doAdvancedSearch"><i class="fas fa-search"></i></button>
          </div>
        </div>
      </div>

      <!-- ========== 工具栏（标题栏下方，表格上方） ========== -->
      <div class="d-flex align-items-center justify-content-between px-4 py-2">
        <button class="btn-add-user" @click="openAddDialog">
          <i class="fas fa-plus mr-1"></i>新增用户
        </button>
        <div class="toolbar-actions">
          <button class="btn-tool" title="搜索" @click="toggleSearchPanel">
            <i class="fas fa-search"></i>
          </button>
          <button class="btn-tool" title="刷新" @click="loadUsers">
            <i class="fas fa-sync-alt"></i>
          </button>
          <button class="btn-tool" title="设置">
            <i class="fas fa-cog"></i>
          </button>
        </div>
      </div>

      <!-- ========== 数据表格 ========== -->
      <div class="card-body p-0">
        <div class="table-responsive">
          <table class="table user-table mb-0" width="100%" cellspacing="0">
            <thead>
              <tr>
                <th style="width: 60px;">
                  <label class="checkbox-wrapper">
                    <input type="checkbox" :checked="allChecked" @change="toggleAll" />
                    <span class="checkmark"></span>
                  </label>
                </th>
                <th style="width: 80px;">序号</th>
                <th style="width: 25%;">用户名</th>
                <th style="width: 18%;">手机号</th>
                <th style="width: 12%;">状态</th>
                <th style="width: 18%;">创建日期</th>
                <th style="width: 15%;">操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-if="loading">
                <td colspan="7" class="text-center py-5">
                  <div class="spinner-border text-primary" role="status">
                    <span class="sr-only">加载中...</span>
                  </div>
                  <p class="mt-2 text-muted">数据加载中...</p>
                </td>
              </tr>
              <tr v-else-if="users.length === 0">
                <td colspan="7" class="text-center py-5">
                  <div class="empty-state">
                    <i class="fas fa-user-slash fa-3x text-gray-300 mb-3"></i>
                    <p class="text-muted">暂无用户数据</p>
                  </div>
                </td>
              </tr>
              <tr v-for="(user, index) in users" :key="user.id" v-else>
                <!-- 复选框 -->
                <td class="text-center">
                  <label class="checkbox-wrapper">
                    <input type="checkbox" :checked="selectedIds.has(user.id)" @change="toggleSelect(user.id)" />
                    <span class="checkmark"></span>
                  </label>
                </td>
                <!-- 序号 -->
                <td class="text-center">
                  <span class="index-badge">{{ (currentPage - 1) * pageSize + index + 1 }}</span>
                </td>
                <!-- 用户名 -->
                <td class="user-info-cell">
                  <div class="user-info-wrapper">
                    <div class="user-avatar-circle">
                      <img v-if="user.avatar && !isDefaultAvatar(user.avatar)" :src="getAvatarUrl(user.avatar)" :alt="user.username" />
                      <span v-else class="avatar-text">{{ getAvatarLetter(user.username) }}</span>
                    </div>
                    <div class="user-detail">
                      <span class="user-name-text">{{ user.username }}</span>
                      <span class="user-email-text">{{ user.email || '未设置邮箱' }}</span>
                    </div>
                  </div>
                </td>
                <!-- 手机号 -->
                <td class="text-center">
                  <span class="phone-text">{{ formatPhone(user.phone) }}</span>
                </td>
                <!-- 状态 -->
                <td class="text-center">
                  <span class="status-badge status-online">Active</span>
                </td>
                <!-- 创建日期 -->
                <td class="text-center">
                  <span class="date-text">{{ formatDate(user.createTime) }}</span>
                </td>
                <!-- 操作 -->
                <td class="text-center">
                  <div class="action-btns">
                    <button class="btn-action btn-edit" @click="openEditDialog(user)" title="编辑">
                      <i class="fas fa-edit"></i>
                    </button>
                    <button
                      v-if="user.role !== 'admin'"
                      class="btn-action btn-delete"
                      @click="handleDelete(user.id)"
                      title="删除"
                    >
                      <i class="fas fa-trash-alt"></i>
                    </button>
                    <button v-else class="btn-action btn-disabled" disabled title="管理员不可删除">
                      <i class="fas fa-lock"></i>
                    </button>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <!-- ========== 分页 ========== -->
        <div v-if="totalPages > 0" class="row align-items-center mt-3">
          <div class="col-md-6">
            <div class="dataTables_info">
              显示 {{ (currentPage - 1) * pageSize + 1 }} 到
              <span v-if="currentPage * pageSize > total">{{ total }}</span>
              <span v-else>{{ currentPage * pageSize }}</span>
              条，共 {{ total }} 条
            </div>
          </div>
          <div class="col-md-6">
            <nav aria-label="Page navigation">
              <ul class="pagination justify-content-end mb-0">
                <li class="page-item" :class="{ disabled: currentPage === 1 }">
                  <button class="page-link" @click="goToPage(1)" :disabled="currentPage === 1">首页</button>
                </li>
                <li class="page-item" :class="{ disabled: currentPage === 1 }">
                  <button class="page-link" @click="goToPage(currentPage - 1)" :disabled="currentPage === 1">上一页</button>
                </li>
                <li class="page-item disabled">
                  <button class="page-link" disabled>{{ currentPage }} / {{ totalPages }}</button>
                </li>
                <li class="page-item" :class="{ disabled: currentPage === totalPages }">
                  <button class="page-link" @click="goToPage(currentPage + 1)" :disabled="currentPage === totalPages">下一页</button>
                </li>
                <li class="page-item" :class="{ disabled: currentPage === totalPages }">
                  <button class="page-link" @click="goToPage(totalPages)" :disabled="currentPage === totalPages">尾页</button>
                </li>
              </ul>
            </nav>
          </div>
        </div>
      </div>
    </div>

    <!-- ========== 新增用户弹窗 ========== -->
    <div class="modal-overlay" v-if="addVisible" @click.self="closeAddDialog">
      <div class="modal-dialog">
        <div class="modal-header">
          <h5 class="modal-title">新增用户</h5>
          <button class="modal-close" @click="closeAddDialog">
            <i class="fas fa-times"></i>
          </button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>用户名 <span class="required">*</span></label>
            <input type="text" class="form-control" :class="{ 'is-invalid': addErrors.username }" v-model="addForm.username" placeholder="请输入用户名" />
            <span class="error-tip" v-if="addErrors.username">{{ addErrors.username }}</span>
          </div>
          <div class="form-group">
            <label>密码 <span class="required">*</span></label>
            <input type="password" class="form-control" :class="{ 'is-invalid': addErrors.password }" v-model="addForm.password" placeholder="请输入密码（至少6位）" />
            <span class="error-tip" v-if="addErrors.password">{{ addErrors.password }}</span>
          </div>
          <div class="form-group">
            <label>邮箱</label>
            <input type="text" class="form-control" :class="{ 'is-invalid': addErrors.email }" v-model="addForm.email" placeholder="请输入邮箱" @blur="validateEmail" @input="validateEmailInput" />
            <span class="error-tip" v-if="addErrors.email">{{ addErrors.email }}</span>
          </div>
          <div class="form-group">
            <label>手机号</label>
            <input type="text" class="form-control" :class="{ 'is-invalid': addErrors.phone }" v-model="addForm.phone" placeholder="请输入手机号" maxlength="11" @blur="validatePhone" @input="validatePhoneInput" />
            <span class="error-tip" v-if="addErrors.phone">{{ addErrors.phone }}</span>
          </div>
          <div class="form-group">
            <label>角色</label>
            <select class="form-control" v-model="addForm.role">
              <option value="user">普通用户</option>
              <option value="admin">管理员</option>
            </select>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn-cancel" @click="closeAddDialog">取消</button>
          <button class="btn-save" @click="submitAdd" :disabled="addLoading">
            <i v-if="addLoading" class="fas fa-spinner fa-spin mr-1"></i>
            {{ addLoading ? '创建中...' : '确认创建' }}
          </button>
        </div>
      </div>
    </div>

    <!-- ========== 编辑用户弹窗 ========== -->
    <div class="modal-overlay" v-if="editVisible" @click.self="closeEditDialog">
      <div class="modal-dialog">
        <div class="modal-header">
          <h5 class="modal-title">编辑用户信息</h5>
          <button class="modal-close" @click="closeEditDialog">
            <i class="fas fa-times"></i>
          </button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>用户名</label>
            <input type="text" class="form-control" v-model="editForm.username" placeholder="请输入用户名" />
          </div>
          <div class="form-group">
            <label>邮箱</label>
            <input type="email" class="form-control" v-model="editForm.email" placeholder="请输入邮箱" />
          </div>
          <div class="form-group">
            <label>手机号</label>
            <input type="text" class="form-control" v-model="editForm.phone" placeholder="请输入手机号" />
          </div>
          <div class="form-group">
            <label>角色</label>
            <select class="form-control" v-model="editForm.role">
              <option value="user">普通用户</option>
              <option value="admin">管理员</option>
            </select>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn-cancel" @click="closeEditDialog">取消</button>
          <button class="btn-save" @click="submitEdit" :disabled="editLoading">
            <i v-if="editLoading" class="fas fa-spinner fa-spin mr-1"></i>
            {{ editLoading ? '保存中...' : '保存' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { adminApi } from '../api'

// ========== 状态定义 ==========
const users = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(9)
const loading = ref(false)

// 高级搜索
const showSearchPanel = ref(false)
const advSearchForm = ref({
  username: '',
  phone: '',
  email: ''
})

// 多选
const selectedIds = ref(new Set())

// 新增弹窗
const addVisible = ref(false)
const addLoading = ref(false)
const addForm = ref({
  username: '',
  password: '',
  email: '',
  phone: '',
  role: 'user'
})
const addErrors = ref({
  username: '',
  password: '',
  email: '',
  phone: ''
})

// 编辑弹窗
const editVisible = ref(false)
const editLoading = ref(false)
const editForm = ref({
  id: null,
  username: '',
  email: '',
  phone: '',
  role: 'user'
})

// ========== 计算属性 ==========
const totalPages = computed(() => Math.max(1, Math.ceil(total.value / pageSize.value)))

// ========== 全选/多选 ==========
const allChecked = computed(() => {
  return users.value.length > 0 && selectedIds.value.size === users.value.length
})

const toggleAll = () => {
  if (allChecked.value) {
    selectedIds.value = new Set()
  } else {
    selectedIds.value = new Set(users.value.map(u => u.id))
  }
}

const toggleSelect = (id) => {
  const next = new Set(selectedIds.value)
  if (next.has(id)) {
    next.delete(id)
  } else {
    next.add(id)
  }
  selectedIds.value = next
}

// ========== 方法：数据加载 ==========
const loadUsers = async () => {
  loading.value = true
  try {
    const response = await adminApi.user.list({
      page: currentPage.value,
      pageSize: pageSize.value,
      username: advSearchForm.value.username.trim(),
      phone: advSearchForm.value.phone.trim(),
      email: advSearchForm.value.email.trim()
    })
    if (response.code === 200) {
      const list = response.data.list || []
      // 按用户名首字母排序（支持中文拼音排序）
      list.sort((a, b) => {
        const nameA = (a.username || '').toString()
        const nameB = (b.username || '').toString()
        return nameA.localeCompare(nameB, 'zh-CN')
      })
      users.value = list
      total.value = response.data.total || 0
    } else {
      alert(response.message || '加载失败')
    }
  } catch (error) {
    console.error('加载用户列表失败:', error)
    alert('网络错误，加载用户列表失败')
  } finally {
    loading.value = false
  }
}

const toggleSearchPanel = () => {
  showSearchPanel.value = !showSearchPanel.value
}

const doAdvancedSearch = () => {
  currentPage.value = 1
  selectedIds.value = new Set()
  loadUsers()
}

// 高级搜索：重置
const resetAdvancedSearch = () => {
  advSearchForm.value = { username: '', phone: '', email: '' }
  currentPage.value = 1
  selectedIds.value = new Set()
  loadUsers()
}

const goToPage = (page) => {
  if (page < 1 || page > totalPages.value) return
  currentPage.value = page
  selectedIds.value = new Set()
  loadUsers()
}

// ========== 方法：新增用户 ==========
const openAddDialog = () => {
  addForm.value = {
    username: '',
    password: '',
    email: '',
    phone: '',
    role: 'user'
  }
  addErrors.value = { username: '', password: '', email: '', phone: '' }
  addVisible.value = true
}

const closeAddDialog = () => {
  addVisible.value = false
  addLoading.value = false
}

const submitAdd = async () => {
  // 清除旧错误
  addErrors.value = { username: '', password: '', email: '', phone: '' }
  let valid = true

  // 验证用户名
  if (!addForm.value.username.trim()) {
    addErrors.value.username = '请输入用户名'
    valid = false
  } else if (addForm.value.username.trim().length < 2) {
    addErrors.value.username = '用户名至少2个字符'
    valid = false
  } else if (!/^[a-zA-Z0-9_\u4e00-\u9fa5]+$/.test(addForm.value.username.trim())) {
    addErrors.value.username = '用户名只能包含中英文、数字和下划线'
    valid = false
  }

  // 验证密码
  if (!addForm.value.password.trim()) {
    addErrors.value.password = '请输入密码'
    valid = false
  } else if (addForm.value.password.trim().length < 6) {
    addErrors.value.password = '密码长度不能少于6位'
    valid = false
  }

  // 验证邮箱（非必填，但填了就要校验格式）
  const emailVal = addForm.value.email.trim()
  if (emailVal && !/^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/.test(emailVal)) {
    addErrors.value.email = '邮箱格式不正确'
    valid = false
  }

  // 验证手机号（非必填，但填了就要校验格式）
  const phoneVal = addForm.value.phone.trim()
  if (phoneVal && !/^1\d{10}$/.test(phoneVal)) {
    addErrors.value.phone = '请输入正确的11位手机号'
    valid = false
  }

  if (!valid) return

  addLoading.value = true
  try {
    const response = await adminApi.user.add({
      username: addForm.value.username.trim(),
      password: addForm.value.password.trim(),
      email: addForm.value.email.trim(),
      phone: addForm.value.phone.trim(),
      role: addForm.value.role
    })
    if (response.code === 200) {
      alert('新增用户成功')
      closeAddDialog()
      loadUsers()
    } else {
      alert(response.message || '新增失败')
    }
  } catch (error) {
    console.error('新增用户失败:', error)
    alert(error.message || '网络错误，新增失败')
  } finally {
    addLoading.value = false
  }
}

// 即时验证：邮箱失焦
const validateEmail = () => {
  const val = addForm.value.email.trim()
  if (val && !/^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/.test(val)) {
    addErrors.value.email = '邮箱格式不正确'
  } else {
    addErrors.value.email = ''
  }
}
// 即时验证：邮箱输入时自动清除错误（不清空就不显示新错误）
const validateEmailInput = () => {
  const val = addForm.value.email.trim()
  if (!val || /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/.test(val)) {
    addErrors.value.email = ''
  }
}

// 即时验证：手机号失焦
const validatePhone = () => {
  const val = addForm.value.phone.trim()
  if (val && !/^1\d{10}$/.test(val)) {
    addErrors.value.phone = '请输入正确的11位手机号'
  } else {
    addErrors.value.phone = ''
  }
}
// 即时验证：手机号输入时自动清除错误（不清空就不显示新错误）
const validatePhoneInput = () => {
  const val = addForm.value.phone.trim()
  if (!val || /^1\d{10}$/.test(val)) {
    addErrors.value.phone = ''
  }
}

// ========== 方法：编辑 ==========
const openEditDialog = (user) => {
  editForm.value = {
    id: user.id,
    username: user.username || '',
    email: user.email || '',
    phone: user.phone || '',
    role: user.role || 'user'
  }
  editVisible.value = true
}

const closeEditDialog = () => {
  editVisible.value = false
  editLoading.value = false
}

const submitEdit = async () => {
  if (!editForm.value.username.trim()) {
    alert('请输入用户名')
    return
  }
  editLoading.value = true
  try {
    const response = await adminApi.user.update({
      id: editForm.value.id,
      username: editForm.value.username.trim(),
      email: editForm.value.email.trim(),
      phone: editForm.value.phone.trim(),
      role: editForm.value.role
    })
    if (response.code === 200) {
      alert('更新成功')
      closeEditDialog()
      loadUsers()
    } else {
      alert(response.message || '更新失败')
    }
  } catch (error) {
    console.error('更新用户失败:', error)
    alert('网络错误，更新失败')
  } finally {
    editLoading.value = false
  }
}

// ========== 方法：删除 ==========
const handleDelete = async (id) => {
  if (!confirm('确定要删除该用户吗？此操作不可恢复。')) return
  try {
    const response = await adminApi.user.delete(id)
    if (response.code === 200) {
      alert('删除成功')
      // 如果当前页只剩一条数据且不是第一页，回退一页
      if (users.value.length === 1 && currentPage.value > 1) {
        currentPage.value--
      }
      loadUsers()
    } else {
      alert(response.message || '删除失败')
    }
  } catch (error) {
    console.error('删除用户失败:', error)
    alert('删除失败，请稍后重试')
  }
}

// ========== 工具方法 ==========
const getAvatarUrl = (avatar) => {
  if (!avatar) return ''
  if (avatar.startsWith('http')) return avatar
  if (avatar.startsWith('data:')) return avatar
  return '/' + avatar
}

const isDefaultAvatar = (avatar) => {
  return !avatar || avatar === 'default_avatar.png' || avatar === ''
}

const getAvatarLetter = (username) => {
  if (!username) return 'U'
  return username.charAt(0).toUpperCase()
}

const formatPhone = (phone) => {
  if (!phone) return '未绑定'
  // 手机号中间4位脱敏
  if (/^\d{11}$/.test(phone)) {
    return phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
  }
  return phone
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  try {
    const date = new Date(dateStr)
    const y = date.getFullYear()
    const m = String(date.getMonth() + 1).padStart(2, '0')
    const d = String(date.getDate()).padStart(2, '0')
    return `${y}-${m}-${d}`
  } catch (e) {
    return dateStr
  }
}

// ========== 生命周期 ==========
onMounted(() => {
  loadUsers()
})
</script>

<style scoped>
/* ========== 搜索栏 ========== */
.btn-add-user {
  height: 38px;
  padding: 0 18px;
  border: 1px solid #4e73df;
  background: #fff;
  color: #4e73df;
  border-radius: 8px;
  font-size: 0.85rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
  display: inline-flex;
  align-items: center;
  white-space: nowrap;
}
.btn-add-user:hover {
  background: rgba(78, 115, 223, 0.08);
  color: #4e73df;
  box-shadow: 0 4px 12px rgba(78, 115, 223, 0.12);
}
.btn-add-user:active {
  background: #2e59d9;
  border-color: #2e59d9;
  color: #fff;
}

/* ========== 右侧工具栏按钮 ========== */
.toolbar-actions {
  display: flex;
  align-items: center;
  gap: 4px;
}
.btn-tool {
  width: 36px;
  height: 36px;
  border: none;
  background: transparent;
  color: #8c9ba5;
  border-radius: 8px;
  font-size: 0.85rem;
  cursor: pointer;
  transition: all 0.2s;
  display: inline-flex;
  align-items: center;
  justify-content: center;
}
.btn-tool:hover {
  background: rgba(78, 115, 223, 0.08);
  color: #4e73df;
}
.btn-tool:active {
  background: rgba(78, 115, 223, 0.15);
  color: #2e59d9;
}

/* ========== 标题栏内搜索行 ========== */
.header-search-row {
  display: flex;
  align-items: center;
  gap: 10px;
}
.search-inline-item {
  display: flex;
  align-items: center;
  gap: 6px;
}
.search-inline-item label {
  font-size: 0.78rem;
  font-weight: 600;
  color: #5a5c69;
  white-space: nowrap;
}
.search-inline-input {
  height: 32px;
  width: 130px;
  border: 1px solid #d1d3e2;
  border-radius: 6px;
  padding: 0 8px;
  font-size: 0.8rem;
  color: #5a5c69;
  background: #fff;
  transition: border-color 0.2s, box-shadow 0.2s;
}
.search-inline-input:focus {
  outline: none;
  border-color: #4e73df;
  box-shadow: 0 0 0 2px rgba(78, 115, 223, 0.15);
}
.search-inline-input::placeholder {
  color: #b7b9cc;
}
.header-search-actions {
  display: flex;
  gap: 6px;
}
.btn-search-reset {
  width: 32px;
  height: 32px;
  border: 1px solid #d1d3e2;
  background: #fff;
  color: #5a5c69;
  border-radius: 6px;
  font-size: 0.8rem;
  cursor: pointer;
  transition: all 0.2s;
  display: inline-flex;
  align-items: center;
  justify-content: center;
}
.btn-search-reset:hover {
  border-color: #4e73df;
  color: #4e73df;
}
.btn-search-go {
  width: 32px;
  height: 32px;
  border: none;
  background: #4e73df;
  color: #fff;
  border-radius: 6px;
  font-size: 0.8rem;
  cursor: pointer;
  transition: all 0.2s;
  display: inline-flex;
  align-items: center;
  justify-content: center;
}
.btn-search-go:hover {
  background: #2e59d9;
}

.required {
  color: #e74a3b;
  margin-left: 2px;
}

/* ========== 复选框 ========== */
.checkbox-wrapper {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  position: relative;
  width: 18px;
  height: 18px;
}
.checkbox-wrapper input[type="checkbox"] {
  position: absolute;
  opacity: 0;
  width: 0;
  height: 0;
  cursor: pointer;
}
.checkmark {
  width: 18px;
  height: 18px;
  border: 2px solid #d1d5db;
  border-radius: 4px;
  display: inline-block;
  transition: all 0.2s;
  background: #fff;
  flex-shrink: 0;
}
.checkbox-wrapper input:checked ~ .checkmark {
  background: var(--primary-color);
  border-color: var(--primary-color);
}
.checkbox-wrapper input:checked ~ .checkmark::after {
  content: '';
  position: absolute;
  left: 5px;
  top: 2px;
  width: 6px;
  height: 10px;
  border: solid #fff;
  border-width: 0 2px 2px 0;
  transform: rotate(45deg);
}
.checkbox-wrapper:hover .checkmark {
  border-color: var(--primary-color);
}

/* ========== 表格样式 ========== */
.page-title {
  font-size: 1.2rem;
  letter-spacing: 0.5px;
}
.user-table {
  color: #5a5c69;
  margin-bottom: 0;
}
.user-table thead th {
  background: #f8f9fc;
  color: #4e73df;
  font-size: 0.78rem;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  padding: 14px 16px;
  border-bottom: 2px solid #e3e6f0;
  border-top: none;
  text-align: center;
  vertical-align: middle;
}
.user-table tbody td {
  padding: 14px 16px;
  vertical-align: middle;
  border-top: 1px solid #e3e6f0;
}
.user-table tbody tr {
  transition: all 0.2s ease;
}
.user-table tbody tr:hover {
  background-color: #f6f9ff;
}

/* 序号 */
.index-badge {
  display: inline-flex;
  align-items: center;
  margin-left: 8px;
  justify-content: center;
  width: 30px;
  height: 30px;
  border-radius: 6px;
  background: #f0f2f5;
  color: #6c757d;
  font-size: 0.8rem;
  font-weight: 600;
}

/* 用户信息列 */
.user-info-cell {
  text-align: left !important;
  padding-left: 120px !important;
}
.user-info-wrapper {
  display: flex;
  align-items: center;
  gap: 12px;
}
.user-avatar-circle {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  overflow: hidden;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.user-avatar-circle img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.avatar-text {
  color: #fff;
  font-size: 1rem;
  font-weight: 700;
}
.user-detail {
  display: flex;
  flex-direction: column;
  gap: 2px;
}
.user-name-text {
  font-size: 0.9rem;
  font-weight: 600;
  color: #2c3e50;
}
.user-email-text {
  font-size: 0.75rem;
  color: #8c9ba5;
}

/* 手机号 */
.phone-text {
  font-size: 0.9rem;
  color: #5a5c69;
}

/* 状态标签 */
.status-badge {
  display: inline-block;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 0.78rem;
  font-weight: 600;
  letter-spacing: 0.3px;
}
.status-online {
  background: #e8f8ee;
  color: #1cc88a;
}
.status-offline {
  background: #f0f2f5;
  color: #858796;
}
.status-error {
  background: #fde8e8;
  color: #e74a3b;
}
.status-cancelled {
  background: #2d2d3f;
  color: #fff;
}

/* 日期 */
.date-text {
  font-size: 0.9rem;
  color: #6c757d;
}

/* 操作按钮 */
.action-btns {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
}
.btn-action {
  width: 32px;
  height: 32px;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 0.82rem;
  transition: all 0.2s;
}
.btn-edit {
  background: #ebf2ff;
  color: #4e73df;
}
.btn-edit:hover {
  background: #4e73df;
  color: #fff;
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(78, 115, 223, 0.3);
}
.btn-delete {
  background: #fde8e8;
  color: #e74a3b;
}
.btn-delete:hover {
  background: #e74a3b;
  color: #fff;
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(231, 74, 59, 0.3);
}
.btn-disabled {
  background: #f0f2f5;
  color: #c0c8d0;
  cursor: not-allowed;
}

/* 空状态 */
.empty-state {
  padding: 20px;
}
.empty-state i {
  display: block;
  margin-bottom: 10px;
}



/* ========== 弹窗 ========== */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.45);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  animation: fadeIn 0.2s ease;
}
@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}
.modal-dialog {
  background: #fff;
  border-radius: 12px;
  width: 460px;
  max-width: 90vw;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15);
  animation: slideUp 0.25s ease;
}
@keyframes slideUp {
  from { opacity: 0; transform: translateY(30px); }
  to { opacity: 1; transform: translateY(0); }
}
.modal-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 24px;
  border-bottom: 1px solid #e3e6f0;
}
.modal-title {
  font-size: 1.05rem;
  font-weight: 700;
  color: #2c3e50;
  margin: 0;
}
.modal-close {
  width: 32px;
  height: 32px;
  border: none;
  background: #f0f2f5;
  border-radius: 8px;
  cursor: pointer;
  color: #6c757d;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  transition: all 0.2s;
}
.modal-close:hover {
  background: #e8eaed;
  color: #333;
}
.modal-body {
  padding: 24px;
}
.modal-body .form-group {
  margin-bottom: 16px;
}
.modal-body .form-group:last-child {
  margin-bottom: 0;
}
.modal-body label {
  display: block;
  font-size: 0.82rem;
  font-weight: 600;
  color: #495057;
  margin-bottom: 6px;
}
.modal-body .form-control {
  width: 100%;
  height: 40px;
  padding: 8px 12px;
  font-size: 0.88rem;
  border: 1px solid #dee2e6;
  border-radius: 8px;
  color: #495057;
  transition: border-color 0.2s, box-shadow 0.2s;
  box-sizing: border-box;
  outline: none;
}
.modal-body .form-control:focus {
  border-color: #4e73df;
  box-shadow: 0 0 0 3px rgba(78, 115, 223, 0.15);
}
.modal-body .form-control.is-invalid {
  border-color: #e74a3b;
}
.modal-body .form-control.is-invalid:focus {
  box-shadow: 0 0 0 3px rgba(231, 74, 59, 0.15);
}
.error-tip {
  display: block;
  margin-top: 4px;
  font-size: 0.78rem;
  color: #e74a3b;
}
select.form-control {
  appearance: none;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='12' height='12' viewBox='0 0 12 12'%3E%3Cpath d='M6 8L1 3h10z' fill='%236c757d'/%3E%3C/svg%3E");
  background-repeat: no-repeat;
  background-position: right 12px center;
  padding-right: 32px;
  cursor: pointer;
}
.modal-footer {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 10px;
  padding: 16px 24px;
  border-top: 1px solid #e3e6f0;
}
.btn-cancel {
  height: 38px;
  padding: 0 20px;
  border: 1px solid #dee2e6;
  background: #fff;
  border-radius: 8px;
  color: #495057;
  font-size: 0.88rem;
  cursor: pointer;
  transition: all 0.2s;
}
.btn-cancel:hover {
  background: #f0f2f5;
}
.btn-save {
  height: 38px;
  padding: 0 24px;
  border: none;
  background: var(--primary-color);
  border-radius: 8px;
  color: #fff;
  font-size: 0.88rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
  display: flex;
  align-items: center;
  gap: 4px;
}
.btn-save:hover:not(:disabled) {
  background: #2e59d9;
  box-shadow: 0 4px 12px rgba(78, 115, 223, 0.35);
}
.btn-save:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

/* ========== 响应式 ========== */
@media (max-width: 768px) {
  .user-info-wrapper {
    gap: 8px;
  }
  .user-avatar-circle {
    width: 32px;
    height: 32px;
  }
}
</style>
