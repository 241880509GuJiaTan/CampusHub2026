import { defineStore } from 'pinia'

export const useUserStore = defineStore('user', {
  state: () => ({
    userId: localStorage.getItem('userId') || null,
    nickname: localStorage.getItem('nickname') || ''
  }),
  actions: {
    setUser({ id, nickname }) {
      this.userId = id
      this.nickname = nickname
      localStorage.setItem('userId', id)
      localStorage.setItem('nickname', nickname)
    },
    clearUser() {
      this.userId = null
      this.nickname = ''
      localStorage.removeItem('userId')
      localStorage.removeItem('nickname')
    }
  }
})