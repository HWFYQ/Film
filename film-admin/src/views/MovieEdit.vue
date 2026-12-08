<template>
  <div class="fade-in">
    <div class="card shadow mb-4">
      <div class="card-header py-3 d-flex flex-row align-items-center justify-content-between">
        <h6 class="m-0 font-weight-bold text-primary">
          <i class="fas fa-film mr-2"></i>{{ isEdit ? '编辑电影' : '添加电影' }}
        </h6>
        <a href="#/movie/list" class="btn btn-sm btn-secondary shadow-sm" @click="goBack">
          <i class="fas fa-arrow-left fa-sm text-white-50"></i> 返回列表
        </a>
      </div>
      <div class="card-body">
        <form @submit.prevent="save" class="edit-form">
          <input type="hidden" v-model="form.id">

          <div class="row">
            <div class="col-md-6">
              <div class="form-group">
                <label><i class="fas fa-heading text-gray-400 mr-2"></i>电影名称</label>
                <input 
                  type="text" 
                  class="form-control" 
                  placeholder="请输入电影中文名称"
                  v-model="form.title"
                  required
                />
              </div>
            </div>
            <div class="col-md-6">
              <div class="form-group">
                <label><i class="fas fa-language text-gray-400 mr-2"></i>英文名称</label>
                <input 
                  type="text" 
                  class="form-control" 
                  placeholder="请输入电影英文名称"
                  v-model="form.englishTitle"
                />
              </div>
            </div>
          </div>

          <div class="row">
            <div class="col-md-6">
              <div class="form-group">
                <label><i class="fas fa-video text-gray-400 mr-2"></i>导演</label>
                <input 
                  type="text" 
                  class="form-control" 
                  placeholder="多个导演请用逗号分隔"
                  v-model="form.director"
                />
              </div>
            </div>
            <div class="col-md-6">
              <div class="form-group">
                <label><i class="fas fa-users text-gray-400 mr-2"></i>主演</label>
                <input 
                  type="text" 
                  class="form-control" 
                  placeholder="多个主演请用逗号分隔"
                  v-model="form.actors"
                />
              </div>
            </div>
          </div>

          <div class="row">
            <div class="col-md-4">
              <div class="form-group">
                <label><i class="fas fa-star text-gray-400 mr-2"></i>评分</label>
                <input 
                  type="number" 
                  step="0.1" 
                  class="form-control" 
                  v-model="form.rating"
                  required
                  min="0" 
                  max="10"
                />
              </div>
            </div>
            <div class="col-md-4">
              <div class="form-group">
                <label><i class="fas fa-clock text-gray-400 mr-2"></i>时长 (分钟)</label>
                <input 
                  type="number" 
                  class="form-control" 
                  v-model="form.duration"
                  required
                />
              </div>
            </div>
            <div class="col-md-4">
              <div class="form-group">
                <label><i class="fas fa-tags text-gray-400 mr-2"></i>类型</label>
                <input 
                  type="text" 
                  class="form-control" 
                  placeholder="如：动作, 爱情"
                  v-model="form.type"
                />
              </div>
            </div>
          </div>

          <div class="row">
            <div class="col-md-6">
              <div class="form-group">
                <label><i class="fas fa-globe-asia text-gray-400 mr-2"></i>地区</label>
                <input 
                  type="text" 
                  class="form-control" 
                  placeholder="如：中国大陆"
                  v-model="form.area"
                />
              </div>
            </div>
            <div class="col-md-6">
              <div class="form-group">
                <label><i class="fas fa-calendar-alt text-gray-400 mr-2"></i>上映日期</label>
                <input 
                  type="date" 
                  class="form-control" 
                  v-model="form.releaseDate"
                  required
                />
              </div>
            </div>
          </div>

          <div class="form-group">
            <label><i class="fas fa-image text-gray-400 mr-2"></i>封面图片URL</label>
            <div class="input-group">
              <input 
                type="text" 
                class="form-control" 
                id="coverImageInput" 
                placeholder="输入图片URL"
                v-model="form.coverImage"
              />
            </div>
            <small class="form-text text-muted">建议使用 300x400 像素的图片</small>
          </div>

          <div class="form-group">
            <label><i class="fas fa-align-left text-gray-400 mr-2"></i>简介</label>
            <textarea 
              rows="5" 
              class="form-control" 
              placeholder="请输入电影剧情简介..."
              v-model="form.description"
            ></textarea>
          </div>

          <hr>

          <div class="text-center">
            <button type="submit" class="btn btn-primary btn-icon-split btn-lg">
              <span class="icon text-white-50">
                <i class="fas fa-save"></i>
              </span>
              <span class="text">保存电影信息</span>
            </button>
          </div>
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
  id: '',
  title: '',
  englishTitle: '',
  director: '',
  actors: '',
  rating: '',
  duration: '',
  type: '',
  area: '',
  releaseDate: '',
  coverImage: '',
  description: ''
})

const loadMovie = async () => {
  if (!isEdit.value) return
  try {
    const response = await adminApi.movie.get(route.params.id)
    if (response && response.success !== false) {
      const movie = response.data || response
      Object.assign(form, movie)
    }
  } catch (error) {
    console.error('加载电影信息失败:', error)
  }
}

const save = async () => {
  try {
    let response
    if (isEdit.value) {
      response = await adminApi.movie.update({ ...form, id: route.params.id })
    } else {
      response = await adminApi.movie.add(form)
    }
    if (response && response.success !== false) {
      alert(isEdit.value ? '修改成功' : '添加成功')
      router.push('/movie/list')
    } else {
      alert(response?.msg || response?.message || '操作失败')
    }
  } catch (error) {
    console.error('保存失败:', error)
    alert('保存失败')
  }
}

const goBack = () => {
  router.push('/movie/list')
}

onMounted(() => {
  loadMovie()
})
</script>