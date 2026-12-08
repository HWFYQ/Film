<template>
  <div class="admin-wrapper">
    <nav class="sidebar" :class="{ toggled: sidebarToggled }">
      <a class="sidebar-brand" href="/">
        <div class="sidebar-brand-icon">
          <i class="fas fa-cat"></i>
        </div>
        <div class="sidebar-brand-text mx-3">星映后台</div>
      </a>

      <hr style="border-top: 1px solid #dbe1ea; margin: 0 1rem 1rem;">

      <ul class="sidebar-menu">
        <li class="nav-item">
          <div 
            class="nav-link" 
            :class="{ active: currentRoute === '/welcome' }"
            @click="navigate('/welcome')"
          >
            <i class="fas fa-fw fa-tachometer-alt"></i>
            <span>后台首页</span>
          </div>
        </li>

        <div class="sidebar-heading">资源管理</div>

        <li class="nav-item">
          <div 
            class="nav-link" 
            :class="{ active: currentRoute.startsWith('/movie') }"
            @click="navigate('/movie/list')"
          >
            <i class="fas fa-fw fa-film"></i>
            <span>电影管理</span>
          </div>
        </li>
        <li class="nav-item">
          <div 
            class="nav-link" 
            :class="{ active: currentRoute.startsWith('/cinema') }"
            @click="navigate('/cinema/list')"
          >
            <i class="fas fa-fw fa-building"></i>
            <span>影院管理</span>
          </div>
        </li>
        <li class="nav-item">
          <div 
            class="nav-link" 
            :class="{ active: currentRoute.startsWith('/hall') }"
            @click="navigate('/hall/list')"
          >
            <i class="fas fa-fw fa-chair"></i>
            <span>放映厅管理</span>
          </div>
        </li>
        <li class="nav-item">
          <div 
            class="nav-link" 
            :class="{ active: currentRoute.startsWith('/session') }"
            @click="navigate('/session/list')"
          >
            <i class="fas fa-fw fa-clock"></i>
            <span>场次管理</span>
          </div>
        </li>
        <li class="nav-item">
          <div 
            class="nav-link" 
            :class="{ active: currentRoute.startsWith('/user') }"
            @click="navigate('/user/list')"
          >
            <i class="fas fa-fw fa-users"></i>
            <span>用户管理</span>
          </div>
        </li>
        <li class="nav-item">
          <div 
            class="nav-link" 
            :class="{ active: currentRoute.startsWith('/order') }"
            @click="navigate('/order/list')"
          >
            <i class="fas fa-fw fa-shopping-cart"></i>
            <span>订单管理</span>
          </div>
        </li>
        <li class="nav-item">
          <div 
            class="nav-link" 
            :class="{ active: currentRoute.startsWith('/comment') }"
            @click="navigate('/comment/list')"
          >
            <i class="fas fa-fw fa-comments"></i>
            <span>评论管理</span>
          </div>
        </li>

        <div class="sidebar-heading">个人</div>

        <li class="nav-item">
          <div 
            class="nav-link" 
            :class="{ active: currentRoute === '/profile' }"
            @click="navigate('/profile')"
          >
            <i class="fas fa-fw fa-user-circle"></i>
            <span>个人中心</span>
          </div>
        </li>

        <hr style="border-top: 1px solid #dbe1ea; margin: 1rem 1rem;">

        <li class="nav-item">
          <a class="nav-link" href="${pageContext.request.contextPath}/index" target="_blank">
            <i class="fas fa-fw fa-home"></i>
            <span>返回前台</span>
          </a>
        </li>
      </ul>
    </nav>

    <div class="main-content-wrapper" :class="{ toggled: sidebarToggled }">
      <nav class="topbar">
        <!-- 左侧 -->
        <div class="topbar-left">
          <button class="topbar-btn" @click="toggleSidebar" title="菜单">
            <i class="fas fa-bars"></i>
          </button>
          <button class="topbar-btn" @click="refreshPage" title="刷新">
            <i class="fas fa-redo"></i>
          </button>
          <button class="topbar-btn" @click="showQuickMenu" title="快速导航">
            <i class="fas fa-th"></i>
          </button>
          <!-- 面包屑 -->
          <div class="topbar-breadcrumb">
            <template v-for="(item, index) in breadcrumbItems" :key="index">
              <span v-if="index > 0" class="breadcrumb-sep">/</span>
              <span 
                class="breadcrumb-item" 
                :class="{ active: index === breadcrumbItems.length - 1 }"
              >
                {{ item }}
              </span>
            </template>
          </div>
        </div>

        <!-- 右侧 -->
        <div class="topbar-right">
          <!-- 搜索 -->
          <form class="topbar-search" @submit.prevent="handleSearch">
            <div class="search-input-group">
              <i class="fas fa-search search-icon"></i>
              <input 
                type="text" 
                class="search-input" 
                placeholder="搜索..." 
                v-model="searchKeyword"
              />
              <kbd class="search-kbd">⌘K</kbd>
            </div>
          </form>

          <!-- 全屏 -->
          <button class="topbar-btn" @click="toggleFullscreen" title="全屏">
            <i class="fas fa-expand"></i>
          </button>

          <!-- 语言切换 -->
          <button class="topbar-btn" title="语言">
            <i class="fas fa-globe"></i>
          </button>

          <!-- 通知 -->
          <div class="topbar-badge-btn" @click="showNotifications" title="通知">
            <i class="fas fa-bell"></i>
            <span class="badge-counter">3+</span>
          </div>

          <!-- 消息 -->
          <div class="topbar-badge-btn" @click="showMessages" title="消息">
            <i class="fas fa-envelope"></i>
            <span class="badge-counter">7</span>
          </div>

          <!-- 设置 -->
          <button class="topbar-btn" title="设置">
            <i class="fas fa-cog"></i>
          </button>

          <!-- 主题切换 -->
          <button class="topbar-btn" @click="toggleTheme" title="主题切换">
            <i :class="isDarkMode ? 'fas fa-sun' : 'fas fa-moon'"></i>
          </button>

          <!-- 用户头像 -->
          <div class="user-profile" @click="navigate('/profile')" title="个人中心">
            <div class="user-avatar">
              <i class="fas fa-user"></i>
            </div>
            <span class="user-name">{{ userName }}</span>
            <button class="logout-btn" @click.stop="logout" title="退出登录">
              <i class="fas fa-sign-out-alt"></i>
            </button>
          </div>
        </div>
      </nav>

      <main class="page-content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const sidebarToggled = ref(false)
const searchKeyword = ref('')
const userName = ref('管理员')

const currentRoute = computed(() => router.currentRoute.value.path)

const breadcrumbItems = computed(() => {
  const path = currentRoute.value
  const items = ['后台首页']
  if (path.includes('/movie'))      items.push('电影管理')
  else if (path.includes('/cinema')) items.push('影院管理')
  else if (path.includes('/hall'))   items.push('放映厅管理')
  else if (path.includes('/session'))items.push('场次管理')
  else if (path.includes('/order'))  items.push('订单管理')
  else if (path.includes('/comment'))items.push('评论管理')
  else if (path.includes('/user'))   items.push('用户管理')
  else if (path.includes('/profile')) items.push('个人中心')
  else if (path === '/' || path === '/welcome' || path === '/admin' || path === '/admin/') {
    // 仅显示后台首页
  }
  return items
})

const toggleSidebar = () => {
  sidebarToggled.value = !sidebarToggled.value
}

const navigate = (path) => {
  router.push(path)
}

const handleSearch = () => {
  if (!searchKeyword.value) {
    alert('请输入搜索关键词')
    return
  }
  const searchUrl = '/admin/search?searchType=' + encodeURIComponent(getCurrentPageType()) + '&keyword=' + encodeURIComponent(searchKeyword.value) + '&pageNum=1&pageSize=10'
  console.log('搜索URL:', searchUrl)
  alert(`搜索: ${searchKeyword.value}`)
}

const getCurrentPageType = () => {
  const path = currentRoute.value
  if (path.includes('/movie')) return 'movie'
  if (path.includes('/cinema')) return 'cinema'
  if (path.includes('/hall')) return 'hall'
  if (path.includes('/session')) return 'session'
  if (path.includes('/order')) return 'order'
  if (path.includes('/comment')) return 'comment'
  if (path.includes('/user')) return 'user'
  return 'welcome'
}

const showNotifications = () => {
  alert('通知功能')
}

const showMessages = () => {
  alert('消息功能')
}

const refreshPage = () => {
  router.go(0)
}

const showQuickMenu = () => {
  alert('快速导航')
}

const isDarkMode = ref(false)
const toggleTheme = () => {
  isDarkMode.value = !isDarkMode.value
  document.documentElement.classList.toggle('dark', isDarkMode.value)
}

const toggleFullscreen = () => {
  if (!document.fullscreenElement) {
    document.documentElement.requestFullscreen()
  } else {
    document.exitFullscreen()
  }
}

const logout = () => {
  if (confirm('确定要退出登录吗？')) {
    localStorage.removeItem('adminToken')
    router.push('/login')
  }
}

onMounted(() => {
  const user = localStorage.getItem('adminUser')
  if (user) {
    try {
      userName.value = JSON.parse(user).username || '管理员'
    } catch (e) {
      userName.value = '管理员'
    }
  }
})
</script>