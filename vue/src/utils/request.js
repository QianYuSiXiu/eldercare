import axios from 'axios'
import { showToast } from 'vant'
import { useUserStore } from '@/stores/user'
import router from '@/router'

const service = axios.create({
  baseURL: 'http://127.0.0.1:8080',
  timeout: 10000,
})

let isRefreshing = false
let retryRequests = []

service.interceptors.request.use(
  (config) => {
    const userStore = useUserStore()
    config.headers = config.headers || {}
    if (userStore.accessToken) {
      config.headers.Authorization = `Bearer ${userStore.accessToken}`
    }
    if (userStore.refreshToken) {
      config.headers['X-Refresh-Token'] = userStore.refreshToken
    }
    return config
  },
  (error) => Promise.reject(error),
)

service.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res && res.code !== 200) {
      showToast(res.message || '系统繁忙')
      return Promise.reject(new Error(res.message || 'Error'))
    }
    if (res && Object.prototype.hasOwnProperty.call(res, 'data')) {
      return res.data
    }
    return res
  },
  async (error) => {
    const userStore = useUserStore()
    const originalRequest = error.config || {}

    if (error.response?.status === 401 && !originalRequest._retry && !originalRequest.url?.includes('/api/auth/refresh')) {
      if (isRefreshing) {
        return new Promise((resolve) => {
          retryRequests.push((newToken) => {
            originalRequest.headers = originalRequest.headers || {}
            originalRequest.headers.Authorization = `Bearer ${newToken}`
            resolve(service(originalRequest))
          })
        })
      }

      originalRequest._retry = true
      isRefreshing = true

      try {
        const refreshResponse = await axios.post('http://127.0.0.1:8080/api/auth/refresh', {
          refreshToken: userStore.refreshToken,
        }, {
          headers: {
            'X-Refresh-Token': userStore.refreshToken,
          },
        })

        const newAccessToken = refreshResponse?.data?.data?.accessToken
        if (!newAccessToken) {
          throw new Error('refresh_failed')
        }

        userStore.setAccessToken(newAccessToken)
        retryRequests.forEach((cb) => cb(newAccessToken))
        retryRequests = []

        originalRequest.headers = originalRequest.headers || {}
        originalRequest.headers.Authorization = `Bearer ${newAccessToken}`
        return service(originalRequest)
      } catch (refreshErr) {
        userStore.clearAuth()
        showToast('登录态已失效，请重新登录')
        router.push('/login')
        return Promise.reject(refreshErr)
      } finally {
        isRefreshing = false
      }
    }

    const message = error.response?.data?.message || error.message || '网络连接异常'
    showToast(message)
    return Promise.reject(error)
  },
)

export default service
