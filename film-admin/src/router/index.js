import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'AdminIndex',
    component: () => import('../views/AdminIndex.vue'),
    redirect: '/welcome',
    children: [
      {
        path: '/welcome',
        name: 'AdminWelcome',
        component: () => import('../views/AdminWelcome.vue')
      },
      {
        path: '/movie/list',
        name: 'MovieList',
        component: () => import('../views/MovieList.vue')
      },
      {
        path: '/movie/edit/:id?',
        name: 'MovieEdit',
        component: () => import('../views/MovieEdit.vue')
      },
      {
        path: '/cinema/list',
        name: 'CinemaList',
        component: () => import('../views/CinemaList.vue')
      },
      {
        path: '/cinema/edit/:id?',
        name: 'CinemaEdit',
        component: () => import('../views/CinemaEdit.vue')
      },
      {
        path: '/hall/list',
        name: 'HallList',
        component: () => import('../views/HallList.vue')
      },
      {
        path: '/hall/edit/:id?',
        name: 'HallEdit',
        component: () => import('../views/HallEdit.vue')
      },
      {
        path: '/session/list',
        name: 'SessionList',
        component: () => import('../views/SessionList.vue')
      },
      {
        path: '/session/edit/:id?',
        name: 'SessionEdit',
        component: () => import('../views/SessionEdit.vue')
      },
      {
        path: '/user/list',
        name: 'UserList',
        component: () => import('../views/UserList.vue')
      },
      {
        path: '/order/list',
        name: 'OrderList',
        component: () => import('../views/OrderList.vue')
      },
      {
        path: '/comment/list',
        name: 'CommentList',
        component: () => import('../views/CommentList.vue')
      },
      {
        path: '/profile',
        name: 'AdminProfile',
        component: () => import('../views/AdminProfile.vue')
      }
    ]
  },
  {
    path: '/login',
    name: 'AdminLogin',
    component: () => import('../views/AdminLogin.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const isLoggedIn = localStorage.getItem('adminToken')
  if (to.path !== '/login' && !isLoggedIn) {
    next('/login')
  } else {
    next()
  }
})

export default router