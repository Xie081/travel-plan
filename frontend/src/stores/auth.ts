import { defineStore } from 'pinia'
import { authAPI } from '../api'
import { ref, computed } from 'vue'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('token') || '')
  const username = ref(localStorage.getItem('username') || '')
  const userId = ref(Number(localStorage.getItem('userId') || 0))

  const isLoggedIn = computed(() => !!token.value)

  async function login(loginData: { username: string; password: string }) {
    const res = await authAPI.login(loginData)
    token.value = res.data.token
    username.value = res.data.username
    userId.value = res.data.userId
    localStorage.setItem('token', res.data.token)
    localStorage.setItem('username', res.data.username)
    localStorage.setItem('userId', String(res.data.userId))
  }

  async function register(regData: { username: string; password: string; email?: string }) {
    const res = await authAPI.register(regData)
    token.value = res.data.token
    username.value = res.data.username
    userId.value = res.data.userId
    localStorage.setItem('token', res.data.token)
    localStorage.setItem('username', res.data.username)
    localStorage.setItem('userId', String(res.data.userId))
  }

  function logout() {
    token.value = ''
    username.value = ''
    userId.value = 0
    localStorage.removeItem('token')
    localStorage.removeItem('username')
    localStorage.removeItem('userId')
  }

  return { token, username, userId, isLoggedIn, login, register, logout }
})
