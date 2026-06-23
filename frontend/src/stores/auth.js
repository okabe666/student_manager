import { defineStore } from 'pinia'
import { authApi } from '../api/modules'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    user: null,
    loaded: false,
  }),
  getters: {
    isLoggedIn: (state) => Boolean(state.user),
    role: (state) => state.user?.role,
  },
  actions: {
    async login(form) {
      const result = await authApi.login(form)
      this.user = result.data
      this.loaded = true
      return result
    },
    async loadMe() {
      if (this.loaded && this.user) {
        return this.user
      }
      try {
        const result = await authApi.me()
        this.user = result.data
      } catch {
        this.user = null
      } finally {
        this.loaded = true
      }
      return this.user
    },
    async logout() {
      await authApi.logout()
      this.user = null
      this.loaded = true
    },
  },
})
