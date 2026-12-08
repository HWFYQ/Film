import { reactive } from 'vue'

const state = reactive({
  user: null,
  sidebarToggled: false,
  loading: false,
  notifications: []
})

const getters = {
  isLoggedIn: () => !!state.user,
  sidebarToggled: () => state.sidebarToggled,
  loading: () => state.loading,
  notifications: () => state.notifications
}

const mutations = {
  SET_USER(state, user) {
    state.user = user
  },
  
  TOGGLE_SIDEBAR(state) {
    state.sidebarToggled = !state.sidebarToggled
  },
  
  SET_LOADING(state, loading) {
    state.loading = loading
  },
  
  ADD_NOTIFICATION(state, notification) {
    state.notifications.push({
      id: Date.now(),
      ...notification
    })
    if (state.notifications.length > 10) {
      state.notifications.shift()
    }
  },
  
  REMOVE_NOTIFICATION(state, id) {
    const index = state.notifications.findIndex(n => n.id === id)
    if (index !== -1) {
      state.notifications.splice(index, 1)
    }
  }
}

const actions = {
  login({ commit }, user) {
    commit('SET_USER', user)
    localStorage.setItem('adminToken', user.token)
  },
  
  logout({ commit }) {
    commit('SET_USER', null)
    localStorage.removeItem('adminToken')
  },
  
  toggleSidebar({ commit }) {
    commit('TOGGLE_SIDEBAR')
  },
  
  setLoading({ commit }, loading) {
    commit('SET_LOADING', loading)
  },
  
  notify({ commit }, message, type = 'info') {
    commit('ADD_NOTIFICATION', { message, type })
    setTimeout(() => {
      commit('REMOVE_NOTIFICATION', Date.now())
    }, 3000)
  }
}

export function useAdminStore() {
  return {
    state,
    getters,
    mutations,
    actions
  }
}

export default {
  state,
  getters,
  mutations,
  actions
}