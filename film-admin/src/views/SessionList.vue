<template>
  <div class="fade-in">
    <div class="card shadow mb-4">
      <div class="card-header py-3 d-flex flex-row align-items-center justify-content-between">
        <h6 class="m-0 font-weight-bold text-primary page-title"><i class="fas fa-clock mr-2"></i>场次管理</h6>
        <div v-show="showSearchPanel" class="header-search-row">
          <div class="search-inline-item">
            <label>电影名称</label>
            <input type="text" class="search-inline-input" placeholder="输入电影名称" v-model="advSearchForm.movieTitle" @keyup.enter="doAdvancedSearch" />
          </div>
          <div class="search-inline-item">
            <label>影院名称</label>
            <input type="text" class="search-inline-input" placeholder="输入影院名称" v-model="advSearchForm.cinemaName" @keyup.enter="doAdvancedSearch" />
          </div>
          <div class="header-search-actions">
            <button class="btn-search-reset" @click="resetAdvancedSearch"><i class="fas fa-redo"></i></button>
            <button class="btn-search-go" @click="doAdvancedSearch"><i class="fas fa-search"></i></button>
          </div>
        </div>
      </div>
      <div class="d-flex align-items-center justify-content-between px-4 py-2">
        <button class="btn-add-user" @click="goToAdd"><i class="fas fa-plus mr-1"></i>新增场次</button>
        <div class="toolbar-actions">
          <button class="btn-tool" title="搜索" @click="toggleSearchPanel"><i class="fas fa-search"></i></button>
          <button class="btn-tool" title="刷新" @click="loadSessions"><i class="fas fa-sync-alt"></i></button>
          <button class="btn-tool" title="设置"><i class="fas fa-cog"></i></button>
        </div>
      </div>
      <div class="card-body p-0">
        <div class="table-responsive">
          <table class="table list-table mb-0" width="100%" cellspacing="0">
            <thead>
              <tr>
                <th>电影</th><th>影院</th><th>放映厅</th><th>开始时间</th><th>结束时间</th><th>价格</th><th>语言</th><th style="width:120px">操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-if="loading"><td colspan="8" class="text-center py-5"><div class="spinner-border text-primary" role="status"><span class="sr-only">加载中...</span></div><p class="mt-2 text-muted">数据加载中...</p></td></tr>
              <tr v-else-if="sessions.length===0"><td colspan="8" class="text-center py-5"><div class="empty-state"><i class="fas fa-clock fa-3x text-gray-300 mb-3"></i><p class="text-muted">暂无场次数据</p></div></td></tr>
              <tr v-for="session in sessions" :key="session.id" v-else>
                <td class="font-weight-bold text-dark">{{ session.movieTitle || '-' }}</td>
                <td>{{ session.cinemaName || '-' }}</td>
                <td>{{ session.hallName || '-' }}</td>
                <td><span class="date-text">{{ formatTime(session.startTime) }}</span></td>
                <td><span class="date-text">{{ formatTime(session.endTime) }}</span></td>
                <td class="text-center"><span class="price-badge">{{ session.price }}</span></td>
                <td>{{ session.lang || '国语' }}</td>
                <td class="text-center"><div class="action-btns">
                  <button class="btn-action btn-edit" @click="goToEdit(session.id)" title="编辑"><i class="fas fa-edit"></i></button>
                  <button class="btn-action btn-delete" @click="deleteSession(session.id)" title="删除"><i class="fas fa-trash-alt"></i></button>
                </div></td>
              </tr>
            </tbody>
          </table>
        </div>
        <div v-if="totalPages>0" class="row align-items-center mt-3">
          <div class="col-md-6"><div class="dataTables_info">显示 {{(currentPage-1)*pageSize+1}} 到 <span v-if="currentPage*pageSize>total">{{total}}</span><span v-else>{{currentPage*pageSize}}</span> 条，共 {{total}} 条</div></div>
          <div class="col-md-6"><nav aria-label="Page navigation"><ul class="pagination justify-content-end mb-0">
            <li class="page-item" :class="{disabled:currentPage===1}"><button class="page-link" @click="goToPage(1)" :disabled="currentPage===1">首页</button></li>
            <li class="page-item" :class="{disabled:currentPage===1}"><button class="page-link" @click="goToPage(currentPage-1)" :disabled="currentPage===1">上一页</button></li>
            <li class="page-item disabled"><button class="page-link" disabled>{{currentPage}}/{{totalPages}}</button></li>
            <li class="page-item" :class="{disabled:currentPage===totalPages}"><button class="page-link" @click="goToPage(currentPage+1)" :disabled="currentPage===totalPages">下一页</button></li>
            <li class="page-item" :class="{disabled:currentPage===totalPages}"><button class="page-link" @click="goToPage(totalPages)" :disabled="currentPage===totalPages">尾页</button></li>
          </ul></nav></div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { adminApi } from '../api'
const sessions = ref([]), total = ref(0), currentPage = ref(1), pageSize = ref(10), loading = ref(false)
const showSearchPanel = ref(false)
const advSearchForm = ref({
  movieTitle: '',
  cinemaName: ''
})
const totalPages = computed(() => Math.max(1, Math.ceil(total.value / pageSize.value)))
const formatTime = (t) => { if (!t) return '-'; const d = new Date(t); return d.toLocaleString('zh-CN',{year:'numeric',month:'2-digit',day:'2-digit',hour:'2-digit',minute:'2-digit'}) }
const loadSessions = async () => {
  loading.value = true
  try { const r = await adminApi.session.list({ page: currentPage.value, movieTitle: advSearchForm.value.movieTitle.trim(), cinemaName: advSearchForm.value.cinemaName.trim() }); if (r.code===200) { sessions.value = r.data.list||[]; total.value = r.data.total||0 } } catch(e){ console.error(e) }
  finally { loading.value = false }
}
const toggleSearchPanel = () => { showSearchPanel.value = !showSearchPanel.value }
const doAdvancedSearch = () => { currentPage.value = 1; loadSessions() }
const resetAdvancedSearch = () => { advSearchForm.value = { movieTitle: '', cinemaName: '' }; currentPage.value = 1; loadSessions() }
const goToPage = (p) => { if(p<1)p=1; if(p>totalPages.value)p=totalPages.value; currentPage.value=p }
watch(currentPage, loadSessions)
const goToAdd = () => { window.location.href = '/session/edit' }
const goToEdit = (id) => { window.location.href = `/session/edit/${id}` }
const deleteSession = async (id) => {
  if (!confirm('确定删除吗？')) return
  try { const r = await adminApi.session.delete(id); if (r.code===200) loadSessions(); else alert('删除失败：'+(r.message||'未知错误')) } catch(e){ console.error(e); alert('删除失败') }
}
onMounted(() => { loadSessions() })
</script>

<style scoped>
.page-title { font-size:1.2rem; letter-spacing:0.5px }
.btn-add-user { height:38px; padding:0 18px; border:1px solid #4e73df; background:#fff; color:#4e73df; border-radius:8px; font-size:0.85rem; font-weight:600; cursor:pointer; transition:all 0.2s; display:inline-flex; align-items:center; white-space:nowrap }
.btn-add-user:hover { background:rgba(78,115,223,0.08); box-shadow:0 4px 12px rgba(78,115,223,0.12) }
.toolbar-actions { display:flex; align-items:center; gap:4px }
.btn-tool { width:36px; height:36px; border:none; background:transparent; color:#8c9ba5; border-radius:8px; font-size:0.85rem; cursor:pointer; transition:all 0.2s; display:inline-flex; align-items:center; justify-content:center }
.btn-tool:hover { background:rgba(78,115,223,0.08); color:#4e73df }
.list-table { color:#5a5c69; margin-bottom:0 }
.list-table thead th { background:#f8f9fc; color:#4e73df; font-size:0.78rem; font-weight:700; text-transform:uppercase; letter-spacing:0.5px; padding:14px 16px; border-bottom:2px solid #e3e6f0; border-top:none; text-align:center; vertical-align:middle }
.list-table tbody td { padding:14px 16px; vertical-align:middle; border-top:1px solid #e3e6f0 }
.list-table tbody tr { transition:all 0.2s ease }
.list-table tbody tr:hover { background-color:#f6f9ff }
.date-text { font-size:0.9rem; color:#6c757d }
.price-badge { display:inline-flex; align-items:center; justify-content:center; min-width:50px; height:28px; border-radius:14px; background:#ebf2ff; color:#4e73df; font-size:0.85rem; font-weight:600 }
.action-btns { display:flex; align-items:center; justify-content:center; gap:6px }
.btn-action { width:32px; height:32px; border:none; border-radius:8px; cursor:pointer; display:flex; align-items:center; justify-content:center; font-size:0.82rem; transition:all 0.2s }
.btn-edit { background:#ebf2ff; color:#4e73df }
.btn-edit:hover { background:#4e73df; color:#fff; transform:translateY(-1px); box-shadow:0 2px 8px rgba(78,115,223,0.3) }
.btn-delete { background:#fde8e8; color:#e74a3b }
.btn-delete:hover { background:#e74a3b; color:#fff; transform:translateY(-1px); box-shadow:0 2px 8px rgba(231,74,59,0.3) }
.empty-state { padding:20px }
.empty-state i { display:block; margin-bottom:10px }

/* ========== 标题栏内搜索行 ========== */
.header-search-row { display:flex; align-items:center; gap:10px }
.search-inline-item { display:flex; align-items:center; gap:6px }
.search-inline-item label { font-size:0.78rem; font-weight:600; color:#5a5c69; white-space:nowrap }
.search-inline-input { height:32px; width:130px; border:1px solid #d1d3e2; border-radius:6px; padding:0 8px; font-size:0.8rem; color:#5a5c69; background:#fff; transition:border-color 0.2s, box-shadow 0.2s }
.search-inline-input:focus { outline:none; border-color:#4e73df; box-shadow:0 0 0 2px rgba(78,115,223,0.15) }
.search-inline-input::placeholder { color:#b7b9cc }
.header-search-actions { display:flex; gap:6px }
.btn-search-reset { width:32px; height:32px; border:1px solid #d1d3e2; background:#fff; color:#5a5c69; border-radius:6px; font-size:0.8rem; cursor:pointer; transition:all 0.2s; display:inline-flex; align-items:center; justify-content:center }
.btn-search-reset:hover { border-color:#4e73df; color:#4e73df }
.btn-search-go { width:32px; height:32px; border:none; background:#4e73df; color:#fff; border-radius:6px; font-size:0.8rem; cursor:pointer; transition:all 0.2s; display:inline-flex; align-items:center; justify-content:center }
.btn-search-go:hover { background:#2e59d9 }
</style>
