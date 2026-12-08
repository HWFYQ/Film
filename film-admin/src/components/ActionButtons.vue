<template>
  <div class="d-flex gap-2">
    <button 
      v-if="showEdit"
      class="btn btn-info btn-sm mr-2" 
      @click="$emit('edit')"
    >
      <i class="fas fa-edit"></i> 编辑
    </button>
    <button 
      v-if="showStatus"
      class="btn btn-warning btn-sm mr-2 toggle-status-btn" 
      @click="$emit('toggleStatus')"
    >
      <i class="fas fa-power-off"></i> 
      {{ statusText }}
    </button>
    <button 
      v-if="showDelete"
      class="btn btn-danger btn-sm" 
      @click="$emit('delete')"
    >
      <i class="fas fa-trash"></i> 删除
    </button>
    <button 
      v-if="showView"
      class="btn btn-info btn-sm mr-2" 
      @click="$emit('view')"
    >
      <i class="fas fa-eye"></i> 查看
    </button>
  </div>
</template>

<script setup>
defineProps({
  showEdit: {
    type: Boolean,
    default: false
  },
  showDelete: {
    type: Boolean,
    default: false
  },
  showStatus: {
    type: Boolean,
    default: false
  },
  showView: {
    type: Boolean,
    default: false
  },
  statusText: {
    type: String,
    default: '切换状态'
  }
})

defineEmits(['edit', 'delete', 'toggleStatus', 'view'])
</script>