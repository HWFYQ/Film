<template>
  <div class="d-flex justify-content-between align-items-center mt-4">
    <div class="dataTables_info">
      显示第 {{ (pagination.currentPage - 1) * pagination.pageSize + 1 }} 到 {{ Math.min(pagination.currentPage * pagination.pageSize, pagination.total) }} 条，共 {{ pagination.total }} 条记录
    </div>
    <nav>
      <ul class="pagination">
        <li class="page-item" :class="{ disabled: pagination.currentPage === 1 }">
          <button class="page-link" @click="pagination.prevPage">上一页</button>
        </li>
        <li 
          v-for="page in pagination.displayPages" 
          :key="page" 
          class="page-item"
          :class="{ active: pagination.currentPage === page }"
        >
          <button class="page-link" @click="pagination.goToPage(page)">{{ page }}</button>
        </li>
        <li class="page-item" :class="{ disabled: pagination.currentPage === pagination.totalPages }">
          <button class="page-link" @click="pagination.nextPage">下一页</button>
        </li>
      </ul>
    </nav>
  </div>
</template>

<script setup>
defineProps({
  pagination: {
    type: Object,
    required: true
  }
})
</script>