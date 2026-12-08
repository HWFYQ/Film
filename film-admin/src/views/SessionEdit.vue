<template>
  <div class="fade-in">
    <div class="card shadow-sm">
      <div class="card-header">
        <h6 class="m-0 font-weight-bold">{{ isEdit ? '编辑场次' : '添加场次' }}</h6>
        <button class="btn btn-secondary btn-sm" @click="goBack">
          <i class="fas fa-arrow-left"></i> 返回
        </button>
      </div>
      <div class="card-body">
        <!-- 加载中遮罩 -->
        <div v-if="!pageReady" class="text-center py-5">
          <div class="spinner-border text-primary mb-3" role="status">
            <span class="sr-only">加载中...</span>
          </div>
          <p class="text-muted">正在加载数据，请稍候...</p>
        </div>

        <form v-else @submit.prevent="save" class="needs-validation" novalidate>
          <div class="row">
            <div class="col-md-6">
              <div class="form-group">
                <label for="movieId">电影 *</label>
                <select id="movieId" class="form-control" v-model="form.movieId" required>
                  <option value="">请选择电影</option>
                  <option v-for="movie in movies" :key="movie.id" :value="movie.id">
                    {{ movie.title }}
                  </option>
                </select>
              </div>

              <div class="form-group">
                <label for="cinemaId">影院 *</label>
                <select id="cinemaId" class="form-control" v-model="form.cinemaId" required>
                  <option value="">请选择影院</option>
                  <option v-for="cinema in cinemas" :key="cinema.id" :value="cinema.id">
                    {{ cinema.name }}
                  </option>
                </select>
              </div>

              <div class="form-group">
                <label for="hallId">放映厅 *</label>
                <select id="hallId" class="form-control" v-model="form.hallId" required>
                  <option value="">请选择放映厅</option>
                  <option v-for="hall in halls" :key="hall.id" :value="hall.id">
                    {{ hall.name }}
                  </option>
                </select>
              </div>

              <div class="form-group">
                <label for="startTime">开始时间 *</label>
                <input
                  type="datetime-local"
                  id="startTime"
                  class="form-control"
                  v-model="form.startTime"
                  required
                />
              </div>
            </div>

            <div class="col-md-6">
              <div class="form-group">
                <label for="endTime">结束时间 *</label>
                <input
                  type="datetime-local"
                  id="endTime"
                  class="form-control"
                  v-model="form.endTime"
                  required
                />
              </div>

              <div class="form-group">
                <label for="price">票价 *</label>
                <input
                  type="number"
                  id="price"
                  class="form-control"
                  placeholder="请输入票价"
                  v-model="form.price"
                  required
                  min="0"
                  step="0.01"
                />
              </div>

              <div class="form-group">
                <label for="lang">语言</label>
                <select id="lang" class="form-control" v-model="form.lang">
                  <option value="">请选择语言</option>
                  <option v-for="l in langOptions" :key="l" :value="l">{{ l }}</option>
                </select>
              </div>
            </div>
          </div>

          <button type="submit" class="btn btn-primary" :disabled="saving">
            <i class="fas fa-save"></i> {{ saving ? '保存中...' : '保存' }}
          </button>
          <button type="button" class="btn btn-secondary ml-2" @click="goBack">
            <i class="fas fa-times"></i> 取消
          </button>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { adminApi } from '../api'

const route = useRoute()
const router = useRouter()

const isEdit = computed(() => !!route.params.id)
const movies = ref([])
const cinemas = ref([])
const halls = ref([])
const allHalls = ref([])
const pageReady = ref(false)
const saving = ref(false)

// 语言选项：固定列表 + 动态包含数据库里的值
const LANG_PRESETS = ['国语', '英语', '日语', '韩语', '粤语', '其他']
const langOptions = computed(() => {
  const set = new Set(LANG_PRESETS)
  if (form.lang) set.add(form.lang)
  return [...set]
})

const form = reactive({
  movieId: '',
  cinemaId: '',
  hallId: '',
  startTime: '',
  endTime: '',
  price: '',
  lang: ''
})

// ===== 加载全部数据（不分页，参考 HallList.vue 的 loadCinemas 模式）=====

// 日期辅助：后端时间 → datetime-local 格式 "YYYY-MM-DDTHH:mm"（不经过 Date 时区转换）
const toDatetimeLocal = (value) => {
  if (!value) return ''
  // ISO 字符串格式："2024-06-28T18:00:00" 或 "2024-06-28T18:00" 或带时区的
  if (typeof value === 'string') return value.replace('Z', '').slice(0, 16)
  // Jackson 默认数组格式：[年, 月, 日, 时, 分, 秒]
  if (Array.isArray(value)) {
    const [y, m, d, h, min] = value
    return `${String(y).padStart(4, '0')}-${String(m).padStart(2, '0')}-${String(d).padStart(2, '0')}T${String(h || 0).padStart(2, '0')}:${String(min || 0).padStart(2, '0')}`
  }
  return ''
}

// 日期辅助：datetime-local 值 → ISO 字符串 (避免 toISOString 时区转换)
const toDatetimeISO = (val) => val ? val + ':00' : ''

const loadAll = async (apiListFn) => {
  let all = []
  let p = 1
  while (true) {
    try {
      const r = await apiListFn(p)
      if (r && r.code === 200) {
        const items = r.data.list || r.data || []
        all = [...all, ...items]
        const totalPages = r.data.totalPages || 1
        if (p >= totalPages) break
        p++
      } else {
        console.warn('分页加载异常:', r)
        break
      }
    } catch (e) {
      console.error('分页加载失败:', e)
      break
    }
  }
  return all
}

const loadMovies = async () => {
  try {
    movies.value = await loadAll(p => adminApi.movie.list({ page: p }))
  } catch (e) {
    console.error('加载电影列表失败:', e)
  }
}

const loadCinemas = async () => {
  try {
    cinemas.value = await loadAll(p => adminApi.cinema.list({ page: p }))
  } catch (e) {
    console.error('加载影院列表失败:', e)
  }
}

const loadAllHalls = async () => {
  try {
    allHalls.value = await loadAll(p => adminApi.hall.list({ page: p }))
  } catch (e) {
    console.error('加载放映厅列表失败:', e)
  }
}

const filterHalls = () => {
  if (form.cinemaId) {
    halls.value = allHalls.value.filter(h => h.cinemaId === form.cinemaId)
  } else {
    halls.value = []
  }
}

// 仅新增模式：监听影院变化
watch(() => form.cinemaId, () => {
  if (isEdit.value) return
  form.hallId = ''
  filterHalls()
})

const save = async () => {
  saving.value = true
  try {
    const data = {
      movieId: Number(form.movieId),
      hallId: Number(form.hallId),
      startTime: toDatetimeISO(form.startTime),
      endTime: toDatetimeISO(form.endTime),
      price: Number(form.price),
      lang: form.lang
    }
    let response
    if (isEdit.value) {
      response = await adminApi.session.update({ ...data, id: Number(route.params.id) })
    } else {
      response = await adminApi.session.add(data)
    }
    if (response && response.code === 200) {
      alert(isEdit.value ? '修改成功' : '添加成功')
      router.push('/session/list')
    } else {
      alert(response?.message || '操作失败')
    }
  } catch (error) {
    console.error('保存失败:', error)
    alert('保存失败')
  } finally {
    saving.value = false
  }
}

const goBack = () => {
  router.push('/session/list')
}

onMounted(async () => {
  // 并行加载所有下拉数据 + 编辑模式下同时加载场次详情
  const tasks = [loadMovies(), loadCinemas(), loadAllHalls()]

  if (isEdit.value) {
    const loadSession = async () => {
      try {
        const r = await adminApi.session.get(route.params.id)
        if (r && r.code === 200) {
          const session = r.data.session || r.data
          form.movieId = session.movieId
          form.hallId = session.hallId
          form.price = session.price
          form.lang = session.lang || ''
          form.startTime = toDatetimeLocal(session.startTime)
          form.endTime = toDatetimeLocal(session.endTime)
          return session
        }
      } catch (e) {
        console.error('加载场次详情失败:', e)
      }
      return null
    }
    tasks.push(loadSession())
  }

  await Promise.all(tasks)

  // 编辑模式：从放映厅反推影院（Session 表无 cinemaId 字段）
  if (isEdit.value) {
    const hall = allHalls.value.find(h => h.id === form.hallId)
    if (hall) {
      form.cinemaId = hall.cinemaId
      filterHalls()
    }
  }

  pageReady.value = true
})
</script>
