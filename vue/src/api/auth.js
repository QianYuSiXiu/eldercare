import request from '@/utils/request'

export function login(data) {
  return request.post('/api/auth/login', data)
}

export function register(data) {
  return request.post('/api/auth/register', data)
}

export function resetPassword(data) {
  return request.post('/api/auth/reset-password', data)
}

export function changePassword(data) {
  return request.post('/api/auth/change-password', data)
}

export function logout() {
  return request.post('/api/auth/logout')
}

export function refreshAccessToken(refreshToken) {
  return request.post('/api/auth/refresh', { refreshToken })
}

export function getCurrentUser() {
  return request.get('/api/member/profile')
}
