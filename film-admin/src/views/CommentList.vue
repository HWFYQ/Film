<template>
  <div class="fade-in">
    <!-- ========== 顶部操作栏 ========== -->
    <div class="card shadow mb-4">
      <div class="card-header py-3 d-flex flex-row align-items-center justify-content-between">
        <h6 class="m-0 font-weight-bold text-primary page-title">
          <i class="fas fa-comments mr-2"></i>评论管理
        </h6>
        <div v-show="showSearchPanel" class="header-search-row">
          <div class="search-inline-item">
            <label>用户</label>
            <input type="text" class="search-inline-input" placeholder="输入用户名" v-model="advSearchForm.username" @keyup.enter="doAdvancedSearch" />
          </div>
          <div class="search-inline-item">
            <label>电影</label>
            <input type="text" class="search-inline-input" placeholder="输入电影名称" v-model="advSearchForm.movieTitle" @keyup.enter="doAdvancedSearch" />
          </div>
          <div class="header-search-actions">
            <button class="btn-search-reset" @click="resetAdvancedSearch"><i class="fas fa-redo"></i></button>
            <button class="btn-search-go" @click="doAdvancedSearch"><i class="fas fa-search"></i></button>
          </div>
        </div>
      </div>

      <!-- ========== 工具栏 ========== -->
      <div class="d-flex align-items-center justify-content-between px-4 py-2">
        <button class="btn-add-comment" @click="openAddDialog">
          <i class="fas fa-plus mr-1"></i>新增评论
        </button>
        <div class="toolbar-actions">
          <button class="btn-tool" title="搜索" @click="toggleSearchPanel"><i class="fas fa-search"></i></button>
          <button class="btn-tool" title="刷新" @click="loadComments"><i class="fas fa-sync-alt"></i></button>
          <button class="btn-tool" title="设置"><i class="fas fa-cog"></i></button>
        </div>
      </div>

      <!-- ========== 数据表格 ========== -->
      <div class="card-body p-0">
        <div class="table-responsive">
          <table class="table list-table mb-0" width="100%" cellspacing="0">
            <thead>
              <tr>
                <th>用户</th><th>电影</th><th>内容</th><th>评分</th><th>时间</th><th style="width:120px">操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-if="loading"><td colspan="6" class="text-center py-5"><div class="spinner-border text-primary" role="status"><span class="sr-only">加载中...</span></div><p class="mt-2 text-muted">数据加载中...</p></td></tr>
              <tr v-else-if="comments.length===0"><td colspan="6" class="text-center py-5"><div class="empty-state"><i class="fas fa-comment-slash fa-3x text-gray-300 mb-3"></i><p class="text-muted">暂无评论数据</p></div></td></tr>
              <tr v-for="comment in comments" :key="comment.id" v-else>
                <td class="font-weight-bold text-dark">{{ comment.username || '-' }}</td>
                <td>{{ comment.movieTitle || '-' }}</td>
                <td class="text-truncate" style="max-width:260px;">{{ comment.content || '-' }}</td>
                <td class="text-center"><span class="rating-badge">{{ comment.score || '0' }}</span></td>
                <td><span class="date-text">{{ formatTime(comment.createTime) }}</span></td>
                <td class="text-center"><div class="action-btns">
                  <button class="btn-action btn-delete" @click="deleteComment(comment.id)" title="删除"><i class="fas fa-trash-alt"></i></button>
                </div></td>
              </tr>
            </tbody>
          </table>
        </div>
        <div v-if="totalPages>0" class="row align-items-center mt-3">
          <div class="col-md-6"><div class="dataTables_info">显示 {{(currentPage-1)*pageSize+1}} 到 <template v-if="currentPage*pageSize>total">{{total}}</template><template v-else>{{currentPage*pageSize}}</template> 条，共 {{total}} 条</div></div>
          <div class="col-md-6"><nav aria-label="Page navigation"><ul class="pagination justify-content-end mb-0">
            <li class="page-item" :class="{disabled:currentPage===1}"><button class="page-link" @click="goToPage(1)">首页</button></li>
            <li class="page-item" :class="{disabled:currentPage===1}"><button class="page-link" @click="prevPage">上一页</button></li>
            <li class="page-item disabled"><button class="page-link">{{currentPage}}/{{totalPages}}</button></li>
            <li class="page-item" :class="{disabled:currentPage===totalPages}"><button class="page-link" @click="nextPage">下一页</button></li>
            <li class="page-item" :class="{disabled:currentPage===totalPages}"><button class="page-link" @click="goToPage(totalPages)">尾页</button></li>
          </ul></nav></div>
        </div>
      </div>
    </div>

    <!-- ========== 新增评论弹窗 ========== -->
    <div class="modal-overlay" v-if="addVisible" @click.self="closeAddDialog">
      <div class="modal-dialog">
        <div class="modal-header">
          <h5 class="modal-title">新增评论</h5>
          <button class="modal-close" @click="closeAddDialog">
            <i class="fas fa-times"></i>
          </button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>电影 <span class="required">*</span></label>
            <select class="form-control" :class="{ 'is-invalid': addErrors.movieId }" v-model="addForm.movieId">
              <option value="">请选择电影</option>
              <option v-for="m in movieOptions" :key="m.id" :value="m.id">{{ m.title }}</option>
            </select>
            <span class="error-tip" v-if="addErrors.movieId">{{ addErrors.movieId }}</span>
          </div>
          <div class="form-group">
            <label>用户ID <span class="required">*</span></label>
            <input type="number" class="form-control" :class="{ 'is-invalid': addErrors.userId }" v-model.number="addForm.userId" placeholder="请输入用户ID" min="1" />
            <span class="error-tip" v-if="addErrors.userId">{{ addErrors.userId }}</span>
          </div>
          <div class="form-group">
            <label>评分 <span class="required">*</span></label>
            <input type="number" class="form-control" :class="{ 'is-invalid': addErrors.score }" v-model.number="addForm.score" placeholder="请输入评分（1-10）" min="1" max="10" step="0.1" />
            <span class="error-tip" v-if="addErrors.score">{{ addErrors.score }}</span>
          </div>
          <div class="form-group">
            <label>评论内容 <span class="required">*</span></label>
            <textarea class="form-control" :class="{ 'is-invalid': addErrors.content }" rows="4" v-model="addForm.content" placeholder="请输入评论内容" maxlength="500" style="height:auto; resize:vertical;"></textarea>
            <span class="error-tip" v-if="addErrors.content">{{ addErrors.content }}</span>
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
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { adminApi } from '../api'

const comments = ref([]), total = ref(0), currentPage = ref(1), pageSize = ref(10), loading = ref(false)
const showSearchPanel = ref(false)
const advSearchForm = ref({ username: '', movieTitle: '' })
const totalPages = computed(() => Math.max(1, Math.ceil(total.value / pageSize.value)))

const formatTime = (t) => {
  if (!t) return '-'
  const d = new Date(t)
  return d.toLocaleString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' })
}

// ===== 列表加载 =====
const loadComments = async () => {
  loading.value = true
  try {
    const r = await adminApi.comment.list({
      page: currentPage.value,
      username: advSearchForm.value.username.trim(),
      movieTitle: advSearchForm.value.movieTitle.trim()
    })
    if (r && r.code === 200) {
      comments.value = r.data.list; total.value = r.data.total; currentPage.value = r.data.page
    }
  } catch (e) { console.error(e) }
  finally { loading.value = false }
}

const loadMovieOptions = async () => {
  let all = [], p = 1
  while (true) {
    try {
      const r = await adminApi.movie.list({ page: p })
      if (r && r.code === 200) {
        const items = r.data.list || r.data || []
        all = [...all, ...items]
        if (p >= (r.data.totalPages || 1)) break
        p++
      } else break
    } catch (e) { console.error(e); break }
  }
  movieOptions.value = all
}

const toggleSearchPanel = () => { showSearchPanel.value = !showSearchPanel.value }
const doAdvancedSearch = () => { currentPage.value = 1; loadComments() }
const resetAdvancedSearch = () => { advSearchForm.value = { username: '', movieTitle: '' }; currentPage.value = 1; loadComments() }
const prevPage = () => { if (currentPage.value > 1) { currentPage.value--; loadComments() } }
const nextPage = () => { if (currentPage.value < totalPages.value) { currentPage.value++; loadComments() } }
const goToPage = (p) => { if (p >= 1 && p <= totalPages.value) { currentPage.value = p; loadComments() } }

const deleteComment = async (id) => {
  if (!confirm('确定删除该评论吗？')) return
  try {
    const r = await adminApi.comment.delete(id)
    if (r && r.code === 200) loadComments()
    else alert(r?.message || '删除失败')
  } catch (e) { console.error(e); alert('删除失败') }
}

// ===== 新增评论弹窗 =====
const addVisible = ref(false)
const addLoading = ref(false)
const movieOptions = ref([])
const addForm = reactive({ movieId: '', userId: '', score: '', content: '' })
const addErrors = reactive({ movieId: '', userId: '', score: '', content: '' })

const openAddDialog = () => {
  addForm.movieId = ''
  addForm.userId = ''
  addForm.score = ''
  addForm.content = ''
  addErrors.movieId = ''
  addErrors.userId = ''
  addErrors.score = ''
  addErrors.content = ''
  addVisible.value = true
}

const closeAddDialog = () => {
  addVisible.value = false
}

const submitAdd = async () => {
  // 验证
  let valid = true
  if (!addForm.movieId) { addErrors.movieId = '请选择电影'; valid = false } else { addErrors.movieId = '' }
  if (!addForm.userId || addForm.userId < 1) { addErrors.userId = '请输入有效的用户ID'; valid = false } else { addErrors.userId = '' }
  if (!addForm.score || addForm.score < 1 || addForm.score > 10) { addErrors.score = '请输入有效的评分（1-10）'; valid = false } else { addErrors.score = '' }
  if (!addForm.content.trim()) { addErrors.content = '请输入评论内容'; valid = false } else { addErrors.content = '' }
  if (!valid) return

  addLoading.value = true
  try {
    const r = await adminApi.comment.add({
      movieId: Number(addForm.movieId),
      userId: Number(addForm.userId),
      score: Number(addForm.score),
      content: addForm.content.trim()
    })
    if (r && r.code === 200) {
      alert('添加成功')
      closeAddDialog()
      loadComments()
    } else {
      alert(r?.message || '添加失败')
    }
  } catch (e) { console.error(e); alert('添加失败') }
  finally { addLoading.value = false }
}

onMounted(() => { loadComments(); loadMovieOptions() })
</script>

<style scoped>
.page-title { font-size: 1.2rem; letter-spacing: 0.5px }

.toolbar-actions { display: flex; align-items: center; gap: 4px }
.btn-tool { width: 36px; height: 36px; border: none; background: transparent; color: #8c9ba5; border-radius: 8px; font-size: 0.85rem; cursor: pointer; transition: all 0.2s; display: inline-flex; align-items: center; justify-content: center }
.btn-tool:hover { background: rgba(78, 115, 223, 0.08); color: #4e73df }

/* 新增按钮（与用户管理一致） */
.btn-add-comment {
  height: 38px;
  padding: 0 18px;
  border: 1px solid #4e73df;
  background: #fff;
  color: #4e73df;
  border-radius: 8px;
  font-size: 0.88rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
  display: inline-flex;
  align-items: center;
  white-space: nowrap;
}
.btn-add-comment:hover {
  background: rgba(78, 115, 223, 0.08);
  color: #4e73df;
  box-shadow: 0 4px 12px rgba(78, 115, 223, 0.12);
}
.btn-add-comment:active {
  background: #2e59d9;
  border-color: #2e59d9;
  color: #fff;
}

.list-table { color: #5a5c69; margin-bottom: 0 }
.list-table thead th { background: #f8f9fc; color: #4e73df; font-size: 0.78rem; font-weight: 700; text-transform: uppercase; letter-spacing: 0.5px; padding: 14px 16px; border-bottom: 2px solid #e3e6f0; border-top: none; text-align: center; vertical-align: middle }
.list-table tbody td { padding: 14px 16px; vertical-align: middle; border-top: 1px solid #e3e6f0 }
.list-table tbody tr { transition: all 0.2s ease }
.list-table tbody tr:hover { background-color: #f6f9ff }
.date-text { font-size: 0.9rem; color: #6c757d }
.rating-badge { display: inline-flex; align-items: center; justify-content: center; min-width: 36px; height: 28px; border-radius: 14px; color: #5a5c69; font-size: 0.82rem; font-weight: 600 }
.action-btns { display: flex; align-items: center; justify-content: center; gap: 6px }
.btn-action { width: 32px; height: 32px; border: none; border-radius: 8px; cursor: pointer; display: flex; align-items: center; justify-content: center; font-size: 0.82rem; transition: all 0.2s }
.btn-delete { background: #fde8e8; color: #e74a3b }
.btn-delete:hover { background: #e74a3b; color: #fff; transform: translateY(-1px); box-shadow: 0 2px 8px rgba(231, 74, 59, 0.3) }
.empty-state { padding: 20px }
.empty-state i { display: block; margin-bottom: 10px }

/* ========== 搜索栏 ========== */
.header-search-row { display: flex; align-items: center; gap: 10px }
.search-inline-item { display: flex; align-items: center; gap: 6px }
.search-inline-item label { font-size: 0.78rem; font-weight: 600; color: #5a5c69; white-space: nowrap }
.search-inline-input { height: 32px; width: 130px; border: 1px solid #d1d3e2; border-radius: 6px; padding: 0 8px; font-size: 0.8rem; color: #5a5c69; background: #fff; transition: border-color 0.2s, box-shadow 0.2s }
.search-inline-input:focus { outline: none; border-color: #4e73df; box-shadow: 0 0 0 2px rgba(78, 115, 223, 0.15) }
.search-inline-input::placeholder { color: #b7b9cc }
.header-search-actions { display: flex; gap: 6px }
.btn-search-reset { width: 32px; height: 32px; border: 1px solid #d1d3e2; background: #fff; color: #5a5c69; border-radius: 6px; font-size: 0.8rem; cursor: pointer; transition: all 0.2s; display: inline-flex; align-items: center; justify-content: center }
.btn-search-reset:hover { border-color: #4e73df; color: #4e73df }
.btn-search-go { width: 32px; height: 32px; border: none; background: #4e73df; color: #fff; border-radius: 6px; font-size: 0.8rem; cursor: pointer; transition: all 0.2s; display: inline-flex; align-items: center; justify-content: center }
.btn-search-go:hover { background: #2e59d9 }

/* ========== 弹窗（与用户管理完全一致） ========== */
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
.modal-body textarea.form-control {
  height: auto;
  min-height: 80px;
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
select.form-control {
  appearance: none;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='12' height='12' viewBox='0 0 12 12'%3E%3Cpath d='M6 8L1 3h10z' fill='%236c757d'/%3E%3C/svg%3E");
  background-repeat: no-repeat;
  background-position: right 12px center;
  padding-right: 32px;
  cursor: pointer;
}
.required {
  color: #e74a3b;
}
.error-tip {
  display: block;
  margin-top: 4px;
  font-size: 0.78rem;
  color: #e74a3b;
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
</style>
