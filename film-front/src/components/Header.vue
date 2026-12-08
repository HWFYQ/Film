<template>
  <div class="header">
    <div class="header-inner">
      <router-link to="/" class="logo">星映平台</router-link>
      <ul class="nav">
        <li><router-link to="/" :class="{ active: $route.path === '/' }">首页</router-link></li>
        <li><router-link to="/movie/list" :class="{ active: $route.path.startsWith('/movie') }">电影</router-link></li>
        <li><router-link to="/cinema/list" :class="{ active: $route.path.startsWith('/cinema') }">影院</router-link></li>
      </ul>
      <div class="search-box">
        <form @submit.prevent="handleSearch">
          <input 
            type="text" 
            v-model="keyword" 
            name="keyword" 
            placeholder="找电影、演员、导演..." 
            style="border-radius: 15px; padding: 5px 10px; border: 1px solid #ccc;"
          >
          <button type="submit" class="search-icon-btn" style="background: none; border: none; cursor: pointer; padding: 0; margin-left: 8px;">
            <i class="fa-solid fa-search"></i>
          </button>
        </form>
      </div>

      <div class="user-menu">
        <template v-if="!isLoggedIn">
          <router-link to="/login">登录</router-link>
          <router-link to="/register">注册</router-link>
        </template>
        <template v-else>
          <router-link to="/order/my" :class="{ 'user-active': $route.path.startsWith('/order') }">我的订单</router-link>
          <router-link to="/user/center" :class="{ 'user-active': $route.path.startsWith('/user') }">个人中心</router-link>
          <template v-if="user?.role === 'admin'">
            <router-link to="/admin/index">管理后台</router-link>
          </template>
          <a href="#" @click.prevent="handleLogout">退出</a>
          <span style="margin-left: 10px; color: #ef4238;">{{ user?.username }}</span>
        </template>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useUserStore } from '@/store/user'
import { useRouter } from 'vue-router'

const router = useRouter()
const userStore = useUserStore()

const keyword = ref('')

const isLoggedIn = computed(() => userStore.isLoggedIn)
const user = computed(() => userStore.user)

const handleSearch = () => {
  const kw = keyword.value.trim()
  if (kw) {
    router.push(`/search/movie?keyword=${encodeURIComponent(kw)}`)
  } else {
    // 空关键词：搜索所有影片
    router.push('/search/movie')
  }
}

const handleLogout = () => {
  userStore.logout()
  router.push('/')
}
</script>

<style scoped>
.user-active {
  color: #ef4238;
  font-weight: bold;
}
</style>
