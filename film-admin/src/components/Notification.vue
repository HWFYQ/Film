<template>
  <TransitionGroup name="notification">
    <div 
      v-for="notification in notifications" 
      :key="notification.id"
      class="notification-item"
      :class="`notification-${notification.type}`"
    >
      <i class="notification-icon">
        <i v-if="notification.type === 'success'" class="fas fa-check-circle"></i>
        <i v-else-if="notification.type === 'error'" class="fas fa-times-circle"></i>
        <i v-else-if="notification.type === 'warning'" class="fas fa-exclamation-circle"></i>
        <i v-else class="fas fa-info-circle"></i>
      </i>
      <span class="notification-message">{{ notification.message }}</span>
      <button class="notification-close" @click="removeNotification(notification.id)">
        <i class="fas fa-times"></i>
      </button>
    </div>
  </TransitionGroup>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useAdminStore } from '../store'

const { state, actions } = useAdminStore()

const notifications = ref([])

const syncNotifications = () => {
  notifications.value = [...state.notifications]
}

const removeNotification = (id) => {
  const index = state.notifications.findIndex(n => n.id === id)
  if (index !== -1) {
    state.notifications.splice(index, 1)
    syncNotifications()
  }
}

let observer
onMounted(() => {
  syncNotifications()
  observer = setInterval(syncNotifications, 100)
})

onUnmounted(() => {
  if (observer) {
    clearInterval(observer)
  }
})
</script>

<style scoped>
.notification-item {
  position: fixed;
  top: 80px;
  right: 20px;
  padding: 12px 20px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  gap: 10px;
  z-index: 1000;
  min-width: 300px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.notification-success {
  background-color: #d4edda;
  border-left: 4px solid #1cc88a;
  color: #155724;
}

.notification-error {
  background-color: #f8d7da;
  border-left: 4px solid #e74a3b;
  color: #721c24;
}

.notification-warning {
  background-color: #fff3cd;
  border-left: 4px solid #f6c23e;
  color: #856404;
}

.notification-info {
  background-color: #d1ecf1;
  border-left: 4px solid #36b9cc;
  color: #0c5460;
}

.notification-icon {
  font-size: 1.2rem;
}

.notification-message {
  flex: 1;
}

.notification-close {
  background: none;
  border: none;
  cursor: pointer;
  color: inherit;
  opacity: 0.7;
  transition: opacity 0.2s;
}

.notification-close:hover {
  opacity: 1;
}

.notification-enter-active,
.notification-leave-active {
  transition: all 0.3s ease;
}

.notification-enter-from {
  opacity: 0;
  transform: translateX(100%);
}

.notification-leave-to {
  opacity: 0;
  transform: translateX(100%);
}

.notification-move {
  transition: transform 0.3s ease;
}
</style>