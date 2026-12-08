<template>
  <div class="row mb-4">
    <div class="col-md-6">
      <div class="search-input-group">
        <input 
          type="text" 
          class="search-input" 
          :placeholder="searchPlaceholder"
          v-model="keyword"
          @keyup.enter="handleSearch"
        />
        <button class="search-btn" @click="handleSearch">
          <i class="fas fa-search"></i>
        </button>
      </div>
    </div>
    <div class="col-md-6">
      <div class="d-flex gap-2">
        <select 
          v-for="select in selectOptions" 
          :key="select.key"
          class="form-control flex-1"
          v-model="searchParams[select.key]"
        >
          <option value="">{{ select.label }}</option>
          <option 
            v-for="option in select.options" 
            :key="option.value" 
            :value="option.value"
          >
            {{ option.label }}
          </option>
        </select>
        <button class="btn btn-primary" @click="handleSearch">
          <i class="fas fa-search"></i> 搜索
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'

const props = defineProps({
  searchPlaceholder: {
    type: String,
    default: '搜索...'
  },
  selectOptions: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['search'])

const keyword = ref('')
const searchParams = reactive({})

const handleSearch = () => {
  emit('search', {
    keyword: keyword.value,
    ...searchParams
  })
}
</script>
