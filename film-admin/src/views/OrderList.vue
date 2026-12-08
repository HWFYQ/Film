<template>
  <div class="fade-in">
    <div class="card shadow mb-4">
      <div class="card-header py-3 d-flex flex-row align-items-center justify-content-between">
        <h6 class="m-0 font-weight-bold text-primary page-title"><i class="fas fa-receipt mr-2"></i>订单管理</h6>
        <div v-show="showSearchPanel" class="header-search-row">
          <div class="search-inline-item">
            <label>用户</label>
            <input type="text" class="search-inline-input" placeholder="输入用户名" v-model="advSearchForm.username" @keyup.enter="doAdvancedSearch" />
          </div>
          <div class="search-inline-item">
            <label>电影</label>
            <input type="text" class="search-inline-input" placeholder="输入电影名称" v-model="advSearchForm.movieTitle" @keyup.enter="doAdvancedSearch" />
          </div>
          <div class="search-inline-item">
            <label>状态</label>
            <select class="search-inline-input" v-model="advSearchForm.status" @change="doAdvancedSearch">
              <option value="">全部</option>
              <option value="pending">未支付</option>
              <option value="paid">已支付</option>
              <option value="cancelled">已取消</option>
              <option value="expired">已过期</option>
              <option value="completed">已完成</option>
            </select>
          </div>
          <div class="header-search-actions">
            <button class="btn-search-reset" @click="resetAdvancedSearch"><i class="fas fa-redo"></i></button>
            <button class="btn-search-go" @click="doAdvancedSearch"><i class="fas fa-search"></i></button>
          </div>
        </div>
      </div>
      <div class="d-flex align-items-center justify-content-between px-4 py-2">
        <div></div>
        <div class="toolbar-actions">
          <button class="btn-tool" title="搜索" @click="toggleSearchPanel"><i class="fas fa-search"></i></button>
          <button class="btn-tool" title="刷新" @click="loadOrders"><i class="fas fa-sync-alt"></i></button>
          <button class="btn-tool" title="设置"><i class="fas fa-cog"></i></button>
        </div>
      </div>
      <div class="card-body p-0">
        <div class="table-responsive">
          <table class="table list-table mb-0" width="100%" cellspacing="0">
            <thead>
              <tr>
                <th>用户</th><th>电影</th><th>影院/影厅</th><th>座位</th><th>金额</th><th>状态</th><th>下单时间</th><th style="width:120px">操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-if="loading"><td colspan="8" class="text-center py-5"><div class="spinner-border text-primary" role="status"><span class="sr-only">加载中...</span></div><p class="mt-2 text-muted">数据加载中...</p></td></tr>
              <tr v-else-if="orders.length===0"><td colspan="8" class="text-center py-5"><div class="empty-state"><i class="fas fa-receipt fa-3x text-gray-300 mb-3"></i><p class="text-muted">暂无订单数据</p></div></td></tr>
              <tr v-for="order in orders" :key="order.id" v-else>
                <td class="font-weight-bold text-dark">{{ order.username || '-' }}</td>
                <td>{{ order.movieTitle || '-' }}</td>
                <td>{{ order.cinemaName || '-' }} / {{ order.hallName || '-' }}</td>
                <td>{{ order.seats || '-' }}</td>
                <td class="text-center"><span class="price-badge">{{ order.totalPrice || '0' }}</span></td>
                <td class="text-center">
                  <span class="status-badge" :class="orderStatusClass(order.status)">{{ orderStatusText(order.status) }}</span>
                </td>
                <td><span class="date-text">{{ formatTime(order.createTime) }}</span></td>
                <td class="text-center"><div class="action-btns">
                  <button class="btn-action btn-delete" @click="deleteOrder(order.id)" title="删除"><i class="fas fa-trash-alt"></i></button>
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
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { adminApi } from '../api'
const orders = ref([]), total = ref(0), currentPage = ref(1), pageSize = ref(10), loading = ref(false)
const showSearchPanel = ref(false)
const advSearchForm = ref({
  username: '',
  movieTitle: '',
  status: ''
})
const totalPages = computed(() => Math.max(1, Math.ceil(total.value / pageSize.value)))
const formatTime = (t) => { if(!t) return '-'; const d=new Date(t); return d.toLocaleString('zh-CN',{year:'numeric',month:'2-digit',day:'2-digit',hour:'2-digit',minute:'2-digit'}) }
const orderStatusClass = (s) => {
  const map = { pending:'status-pending', paid:'status-online', cancelled:'status-cancelled', expired:'status-error', completed:'status-info' }
  return map[s] || 'status-offline'
}
const orderStatusText = (s) => {
  const map = { pending:'未支付', paid:'已支付', cancelled:'已取消', expired:'已过期', completed:'已完成' }
  return map[s] || s
}
const loadOrders = async () => {
  loading.value = true
  try { const r = await adminApi.order.list({ page: currentPage.value, username: advSearchForm.value.username.trim(), movieTitle: advSearchForm.value.movieTitle.trim(), status: advSearchForm.value.status }); if(r.code===200){ orders.value=r.data.list; total.value=r.data.total; currentPage.value=r.data.page } } catch(e){ console.error(e) }
  finally { loading.value = false }
}
const toggleSearchPanel = () => { showSearchPanel.value = !showSearchPanel.value }
const doAdvancedSearch = () => { currentPage.value = 1; loadOrders() }
const resetAdvancedSearch = () => { advSearchForm.value = { username: '', movieTitle: '', status: '' }; currentPage.value = 1; loadOrders() }
const prevPage = () => { if(currentPage.value>1){ currentPage.value--; loadOrders() } }
const nextPage = () => { if(currentPage.value<totalPages.value){ currentPage.value++; loadOrders() } }
const goToPage = (p) => { if(p>=1&&p<=totalPages.value){ currentPage.value=p; loadOrders() } }
const deleteOrder = async (id) => {
  if(!confirm('确定删除该订单吗？')) return
  try { const r = await adminApi.order.delete(id); if(r.code===200) loadOrders() } catch(e){ console.error(e) }
}
onMounted(() => { loadOrders() })
</script>

<style scoped>
.page-title { font-size:1.2rem; letter-spacing:0.5px }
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
.status-badge { display:inline-block; padding:4px 12px; border-radius:20px; font-size:0.78rem; font-weight:600; letter-spacing:0.3px }
.status-online { background:#e8f8ee; color:#1cc88a }
.status-offline { background:#f0f2f5; color:#858796 }
.status-pending { background:#fff3cd; color:#856404 }
.status-cancelled { background:#f0f2f5; color:#6c757d }
.status-error { background:#fde8e8; color:#e74a3b }
.status-info { background:#dbeefe; color:#36b9cc }
.action-btns { display:flex; align-items:center; justify-content:center; gap:6px }
.btn-action { width:32px; height:32px; border:none; border-radius:8px; cursor:pointer; display:flex; align-items:center; justify-content:center; font-size:0.82rem; transition:all 0.2s }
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
