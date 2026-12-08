import axios from 'axios'

const baseURL = import.meta.env.VITE_API_BASE_URL || '/api'

const instance = axios.create({
  baseURL: baseURL,
  timeout: 10000,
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
    if (error.response?.status === 401) {
      localStorage.removeItem('adminToken')
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

export async function request(apiFunc, params = {}) {
  try {
    const response = await apiFunc(params)
    if (response.success) {
      return response.data
    } else {
      console.error('API error:', response.message)
      throw new Error(response.message || '操作失败')
    }
  } catch (error) {
    console.error('Request error:', error)
    throw error
  }
}

export default instance