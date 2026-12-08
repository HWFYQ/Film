import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))
  const redirectUrl = ref('')

  const isLoggedIn = computed(() => !!token.value)

  const setToken = (newToken) => {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }

  const setUser = (newUser) => {
    user.value = newUser
    localStorage.setItem('user', JSON.stringify(newUser))
  }

  const setRedirectUrl = (url) => {
    redirectUrl.value = url
  }

  const getRedirectUrl = () => {
    const url = redirectUrl.value
    redirectUrl.value = ''
    return url
  }

  const logout = () => {
    token.value = ''
    user.value = null
    redirectUrl.value = ''
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }

  return {
    token,
    user,
    redirectUrl,
    isLoggedIn,
    setToken,
    setUser,
    setRedirectUrl,
    getRedirectUrl,
    logout
  }
})
