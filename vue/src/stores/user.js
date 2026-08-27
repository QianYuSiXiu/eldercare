import { defineStore } from 'pinia'
import { ref } from 'vue'

function readStorage(key, fallback = '') {
  try {
    const value = localStorage.getItem(key)
    return value === null ? fallback : value
  } catch (error) {
    return fallback
  }
}

function readUserInfo() {
  try {
    const raw = localStorage.getItem('user_info')
    return raw ? JSON.parse(raw) : {}
  } catch (error) {
    return {}
  }
}

export const useUserStore = defineStore('user', () => {
  const accessToken = ref(readStorage('access_token'))
  const refreshToken = ref(readStorage('refresh_token'))
  const userInfo = ref(readUserInfo())

  function setAuth(tokenVO) {
    accessToken.value = tokenVO.accessToken || ''
    refreshToken.value = tokenVO.refreshToken || ''
    userInfo.value = tokenVO.userInfo || {}

    localStorage.setItem('access_token', accessToken.value)
    localStorage.setItem('refresh_token', refreshToken.value)
    localStorage.setItem('user_info', JSON.stringify(userInfo.value))
  }

  function setAccessToken(token) {
    accessToken.value = token || ''
    localStorage.setItem('access_token', accessToken.value)
  }

  function updateUserInfo(info) {
    userInfo.value = info || {}
    localStorage.setItem('user_info', JSON.stringify(userInfo.value))
  }

  function clearAuth() {
    accessToken.value = ''
    refreshToken.value = ''
    userInfo.value = {}
    localStorage.removeItem('access_token')
    localStorage.removeItem('refresh_token')
    localStorage.removeItem('user_info')
  }

  return {
    accessToken,
    refreshToken,
    userInfo,
    setAuth,
    setAccessToken,
    updateUserInfo,
    clearAuth,
  }
})
