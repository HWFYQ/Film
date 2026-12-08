<template>
  <div class="fade-in">
    <div class="card shadow-sm">
      <div class="card-header">
        <h6 class="m-0 font-weight-bold">{{ isEdit ? '编辑放映厅' : '添加放映厅' }}</h6>
        <button class="btn btn-secondary btn-sm" @click="goBack">
          <i class="fas fa-arrow-left"></i> 返回
        </button>
      </div>
      <div class="card-body">
        <form @submit.prevent="save" class="needs-validation" novalidate>
          <div class="row">
            <div class="col-md-6">
              <div class="form-group">
                <label for="cinemaId">所属影院 *</label>
                <select id="cinemaId" class="form-control" v-model="form.cinemaId" required>
                  <option value="">请选择影院</option>
                  <option v-for="cinema in cinemas" :key="cinema.id" :value="cinema.id">
                    {{ cinema.name }}
                  </option>
                </select>
              </div>

              <div class="form-group">
                <label for="name">放映厅名称 *</label>
                <input
                  type="text"
                  id="name"
                  class="form-control"
                  placeholder="请输入放映厅名称"
                  v-model="form.name"
                  required
                />
              </div>
            </div>

            <div class="col-md-6">
              <div class="form-group">
                <label for="seatRows">行数 *</label>
                <input
                  type="number"
                  id="seatRows"
                  class="form-control"
                  placeholder="请输入行数"
                  v-model="form.seatRows"
                  required
                  min="1"
                />
              </div>

              <div class="form-group">
                <label for="seatCols">列数 *</label>
                <input
                  type="number"
                  id="seatCols"
                  class="form-control"
                  placeholder="请输入列数"
                  v-model="form.seatCols"
                  required
                  min="1"
                />
              </div>
            </div>
          </div>

          <button type="submit" class="btn btn-primary">
            <i class="fas fa-save"></i> 保存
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
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { adminApi } from '../api'

const route = useRoute()
const router = useRouter()

const isEdit = computed(() => !!route.params.id)
const cinemas = ref([])

const form = reactive({
  cinemaId: '',
  name: '',
  seatRows: '',
  seatCols: ''
})

const loadCinemas = async () => {
  try {
    const response = await adminApi.cinema.list({ page: 1, size: 100 })
    if (response && response.data) {
      cinemas.value = response.data.list
    }
  } catch (error) {
    console.error('加载影院列表失败:', error)
  }
}

const loadHall = async () => {
  if (!isEdit.value) return
  try {
    const response = await adminApi.hall.get(route.params.id)
    if (response && response.data && response.data.hall) {
      const hall = response.data.hall
      form.cinemaId = hall.cinemaId
      form.name = hall.name
      form.seatRows = hall.seatRows
      form.seatCols = hall.seatCols
      // 后端返回的 cinemas 优先使用
      if (response.data.cinemas) {
        cinemas.value = response.data.cinemas
      }
    }
  } catch (error) {
    console.error('加载放映厅信息失败:', error)
  }
}

const save = async () => {
  try {
    let response
    const data = {
      cinemaId: form.cinemaId,
      name: form.name,
      seatRows: Number(form.seatRows),
      seatCols: Number(form.seatCols)
    }
    if (isEdit.value) {
      response = await adminApi.hall.update({ ...data, id: Number(route.params.id) })
    } else {
      response = await adminApi.hall.add(data)
    }
    if (response && response.code === 200) {
      alert(isEdit.value ? '修改成功' : '添加成功')
      router.push('/hall/list')
    } else {
      alert(response?.message || '操作失败')
    }
  } catch (error) {
    console.error('保存失败:', error)
    alert('保存失败')
  }
}

const goBack = () => {
  router.push('/hall/list')
}

onMounted(() => {
  loadCinemas()
  loadHall()
})
</script>
