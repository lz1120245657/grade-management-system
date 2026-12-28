import { defineStore } from 'pinia'
import { login as loginApi, getMe } from '../api'
import { TOKEN_KEY, USER_KEY } from '../api/request'

function readUser() {
  try {
    return JSON.parse(localStorage.getItem(USER_KEY) || 'null')
  } catch (e) {
    return null
  }
}

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem(TOKEN_KEY) || '',
    user: readUser()
  }),
  getters: {
    isLogin: (state) => !!state.token,
    role: (state) => state.user?.role || '',
    displayName: (state) => state.user?.realName || state.user?.username || '用户'
  },
  actions: {
    async login(form) {
      const res = await loginApi(form)
      const data = res.data
      const { token, ...user } = data
      this.token = token
      this.user = user
      localStorage.setItem(TOKEN_KEY, token)
      localStorage.setItem(USER_KEY, JSON.stringify(user))
      return user
    },
    async refreshMe() {
      const res = await getMe()
      const data = res.data
      this.user = data
      localStorage.setItem(USER_KEY, JSON.stringify(data))
      return data
    },
    logout() {
      this.token = ''
      this.user = null
      localStorage.removeItem(TOKEN_KEY)
      localStorage.removeItem(USER_KEY)
    }
  }
})