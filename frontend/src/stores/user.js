import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { getUserInfo } from '@/api/user'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('user') || 'null'))

  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => userInfo.value?.role === 'admin')
  const nickname = computed(() => userInfo.value?.nickname || userInfo.value?.username || '')

  const setToken = (t) => {
    token.value = t
    localStorage.setItem('token', t)
  }

  const setUser = (user) => {
    userInfo.value = user
    localStorage.setItem('user', JSON.stringify(user))
  }

  const fetchUserInfo = async () => {
    try {
      const res = await getUserInfo()
      setUser(res.data)
      return res.data
    } catch (e) {
      return null
    }
  }

  const logout = () => {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }

  return {
    token, userInfo, isLoggedIn, isAdmin, nickname,
    setToken, setUser, fetchUserInfo, logout
  }
})
