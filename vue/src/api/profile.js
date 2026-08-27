import request from '@/utils/request'

export function getProfile() {
  return request.get('/api/member/profile')
}

export function updateProfile(data) {
  return request.put('/api/member/profile', data)
}

export function updatePassword(data) {
  return request.put('/api/member/profile/password', data)
}
