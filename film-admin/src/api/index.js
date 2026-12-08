import axios from 'axios'

const baseURL = 'http://localhost:8888'

const instance = axios.create({
  baseURL: baseURL,
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json'
  }
})

instance.interceptors.request.use(
  config => {
    const token = localStorage.getItem('adminToken')
    if (token) {
      config.headers['Authorization'] = 'Bearer ' + token
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

instance.interceptors.response.use(
  response => {
    return response.data
  },
  error => {
    if (error.response) {
      if (error.response.status === 401) {
        localStorage.removeItem('adminToken')
        window.location.href = '/login'
        return Promise.reject(new Error('未授权登录，请重新登录'))
      }
      // 尝试提取服务端返回的错误信息
      const data = error.response.data
      if (data && data.message) {
        return Promise.reject(new Error(data.message))
      }
      return Promise.reject(new Error(`请求失败 (${error.response.status})`))
    }
    if (error.code === 'ECONNABORTED') {
      return Promise.reject(new Error('请求超时，请检查网络'))
    }
    return Promise.reject(new Error('网络错误，请检查服务是否正常'))
  }
)

export const adminApi = {
  login: (data) => instance.post('/admin/login', data),

  // 管理员个人中心
  getCurrentAdmin: () => instance.get('/admin/current'),
  updateProfile: (data) => instance.put('/admin/profile', data),
  changePassword: (data) => instance.put('/admin/password', data),

  dashboard: {
    getStats: () => instance.get('/admin/dashboard/stats'),
    getRecentOrders: () => instance.get('/admin/dashboard/recentOrders'),
    getTopMovies: () => instance.get('/admin/dashboard/topMovies'),
    getMonthlySales: () => instance.get('/admin/dashboard/monthlySales'),
    getHotProducts: () => instance.get('/admin/dashboard/hotProducts')
  },

  movie: {
    list: (params) => instance.get('/admin/movie/list', { params: { p: params.page, size: params.size || 10, title: params.title || '', type: params.type || '' } }),
    get: (id) => instance.get('/admin/movie/edit', { params: { id } }),
    add: (data) => instance.post('/admin/movie/update', data),
    update: (data) => instance.post('/admin/movie/update', data),
    delete: (id) => instance.get('/admin/movie/delete', { params: { id } }),
    toggleStatus: (id) => instance.get('/admin/movie/toggleStatus', { params: { id } })
  },

  cinema: {
    list: (params) => instance.get('/admin/cinema/list', { params: { p: params.page, size: params.size || 10, name: params.name || '', address: params.address || '', brand: params.brand || '' } }),
    get: (id) => instance.get('/admin/cinema/edit', { params: { id } }),
    add: (data) => instance.post('/admin/cinema/update', data),
    update: (data) => instance.post('/admin/cinema/update', data),
    delete: (id) => instance.get('/admin/cinema/delete', { params: { id } })
  },

  hall: {
    list: (params) => instance.get('/admin/hall/list', { params: { p: params.page, size: params.size || 10, name: params.hallName || '', cinemaName: params.cinemaName || '' } }),
    get: (id) => instance.get('/admin/hall/edit', { params: { id } }),
    add: (data) => instance.post('/admin/hall/update', data),
    update: (data) => instance.post('/admin/hall/update', data),
    delete: (id) => instance.get('/admin/hall/delete', { params: { id } })
  },

  session: {
    list: (params) => instance.get('/admin/session/list', { params: { p: params.page, size: params.size || 10, movieTitle: params.movieTitle || '', cinemaName: params.cinemaName || '', movieId: params.movieId, cinemaId: params.cinemaId } }),
    get: (id) => instance.get('/admin/session/edit', { params: { id } }),
    add: (data) => instance.post('/admin/session/update', data),
    update: (data) => instance.post('/admin/session/update', data),
    delete: (id) => instance.get('/admin/session/delete', { params: { id } })
  },

  user: {
    list: (params) => instance.get('/admin/user/list', { params: { p: params.page, s: params.pageSize, keyword: params.keyword, username: params.username, phone: params.phone, email: params.email } }),
    get: (id) => instance.get('/admin/user/edit', { params: { id } }),
    add: (data) => instance.post('/admin/user/add', data),
    update: (data) => instance.post('/admin/user/update', data),
    delete: (id) => instance.get('/admin/user/delete', { params: { id } })
  },

  order: {
    list: (params) => instance.get('/admin/order/list', { params: { p: params.page, size: params.size || 10, username: params.username || '', movieTitle: params.movieTitle || '', status: params.status || '' } }),
    get: (id) => instance.get('/admin/order/detail', { params: { id } }),
    updateStatus: (data) => instance.post('/admin/order/updateStatus', data),
    delete: (id) => instance.get('/admin/order/delete', { params: { id } })
  },

  comment: {
    list: (params) => instance.get('/admin/comment/list', { params: { p: params.page, size: params.size || 10, username: params.username || '', movieTitle: params.movieTitle || '' } }),
    get: (id) => instance.get('/admin/comment/detail', { params: { id } }),
    add: (data) => instance.post('/admin/comment/add', data),
    delete: (id) => instance.get('/admin/comment/delete', { params: { id } }),
    toggleStatus: (id) => instance.get('/admin/comment/toggleStatus', { params: { id } })
  }
}

export default adminApi