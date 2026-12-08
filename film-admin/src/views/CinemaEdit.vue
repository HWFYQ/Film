<template>
  <div class="fade-in">
    <div class="card shadow-sm">
      <div class="card-header">
        <h6 class="m-0 font-weight-bold">{{ isEdit ? '编辑影院' : '添加影院' }}</h6>
        <button class="btn btn-secondary btn-sm" @click="goBack">
          <i class="fas fa-arrow-left"></i> 返回
        </button>
      </div>
      <div class="card-body">
        <form @submit.prevent="save" class="needs-validation" novalidate>
          <div class="row">
            <div class="col-md-6">
              <div class="form-group">
                <label for="name">影院名称 *</label>
                <input
                  type="text"
                  id="name"
                  class="form-control"
                  placeholder="请输入影院名称"
                  v-model="form.name"
                  required
                />
              </div>

              <div class="form-group">
                <label for="brand">品牌</label>
                <input
                  type="text"
                  id="brand"
                  class="form-control"
                  placeholder="如：万达、博纳、CGV"
                  v-model="form.brand"
                />
              </div>

              <div class="form-group">
                <label for="district">区域 *</label>
                <input
                  type="text"
                  id="district"
                  class="form-control"
                  placeholder="如：朝阳区、海淀区"
                  v-model="form.district"
                  required
                />
              </div>

              <div class="form-group">
                <label for="address">地址 *</label>
                <input
                  type="text"
                  id="address"
                  class="form-control"
                  placeholder="请输入详细地址"
                  v-model="form.address"
                  required
                />
              </div>

              <div class="form-group">
                <label for="phone">联系电话 *</label>
                <input
                  type="tel"
                  id="phone"
                  class="form-control"
                  placeholder="请输入联系电话"
                  v-model="form.phone"
                  required
                />
              </div>
            </div>

            <div class="col-md-6">
              <div class="form-group">
                <label for="coverImage">封面图片 URL</label>
                <input
                  type="text"
                  id="coverImage"
                  class="form-control"
                  placeholder="如：static/images/cinemas/wanda.jpg"
                  v-model="form.coverImage"
                />
              </div>

              <div class="form-group">
                <label for="hallType">影厅类型</label>
                <input
                  type="text"
                  id="hallType"
                  class="form-control"
                  placeholder="多个类型请用逗号分隔，如：IMAX,激光厅"
                  v-model="form.hallType"
                />
              </div>

              <div class="form-group">
                <label for="services">影院服务</label>
                <input
                  type="text"
                  id="services"
                  class="form-control"
                  placeholder="多项服务用逗号分隔，如：免费停车,零食售卖,充电宝"
                  v-model="form.services"
                />
              </div>

              <div class="form-group">
                <label for="showDateRange">上映日期范围</label>
                <textarea
                  id="showDateRange"
                  class="form-control"
                  rows="3"
                  placeholder="多个日期用逗号分隔，如：2026-06-20,2026-06-21,2026-06-22"
                  v-model="form.showDateRange"
                ></textarea>
                <small class="form-text text-muted">输入该影院可用的上映日期，用逗号分隔</small>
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
import { reactive, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { adminApi } from '../api'

const route = useRoute()
const router = useRouter()

const isEdit = computed(() => !!route.params.id)

const form = reactive({
  name: '',
  brand: '',
  district: '',
  address: '',
  phone: '',
  coverImage: '',
  hallType: '',
  services: '',
  showDateRange: ''
})

const loadCinema = async () => {
  if (!isEdit.value) return
  try {
    const response = await adminApi.cinema.get(route.params.id)
    if (response && response.data) {
      const cinema = response.data
      Object.assign(form, cinema)
    }
  } catch (error) {
    console.error('加载影院信息失败:', error)
  }
}

const save = async () => {
  try {
    let response
    if (isEdit.value) {
      response = await adminApi.cinema.update({ ...form, id: route.params.id })
    } else {
      response = await adminApi.cinema.add(form)
    }
    if (response && response.code === 200) {
      alert(isEdit.value ? '修改成功' : '添加成功')
      router.push('/cinema/list')
    } else {
      alert(response?.message || '操作失败')
    }
  } catch (error) {
    console.error('保存失败:', error)
    alert('保存失败')
  }
}

const goBack = () => {
  router.push('/cinema/list')
}

onMounted(() => {
  loadCinema()
})
</script>
