import { createRouter, createWebHashHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/Home.vue')
  },
  {
    path: '/movie/list',
    name: 'MovieList',
    component: () => import('@/views/MovieList.vue')
  },
  {
    path: '/movie/detail/:id',
    name: 'MovieDetail',
    component: () => import('@/views/MovieDetail.vue')
  },
  {
    path: '/cinema/list',
    name: 'CinemaList',
    component: () => import('@/views/CinemaList.vue')
  },
  {
    path: '/cinema/select/:movieId',
    name: 'CinemaSelect',
    component: () => import('@/views/CinemaSelect.vue')
  },
  {
    path: '/session/list',
    name: 'SessionList',
    component: () => import('@/views/SessionList.vue')
  },
  {
    path: '/seat/select',
    name: 'SeatSelect',
    component: () => import('@/views/SeatSelect.vue')
  },
  {
    path: '/order/confirm',
    name: 'OrderConfirm',
    component: () => import('@/views/OrderConfirm.vue')
  },
  {
    path: '/order/pay/:orderNumber',
    name: 'OrderPay',
    component: () => import('@/views/OrderPay.vue')
  },
  {
    path: '/order/pay/success',
    name: 'PaySuccess',
    component: () => import('@/views/PaySuccess.vue')
  },
  {
    path: '/order/my',
    name: 'MyOrders',
    component: () => import('@/views/MyOrders.vue')
  },
  {
    path: '/user/center',
    name: 'UserCenter',
    component: () => import('@/views/UserCenter.vue')
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue')
  },
  {
    path: '/search/movie',
    name: 'SearchMovie',
    component: () => import('@/views/SearchMovie.vue')
  },
  {
    path: '/ai/assistant',
    name: 'AIAssistant',
    component: () => import('@/views/AIAssistant.vue')
  }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes,
  scrollBehavior(to, from, savedPosition) {
    // 始终滚动到顶部
    return { top: 0 }
  }
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  
  if (to.path === '/login' && from.path !== '/') {
    userStore.setRedirectUrl(from.fullPath)
  }
  
  next()
})

export default router
