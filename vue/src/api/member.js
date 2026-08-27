import request from '@/utils/request'

export function listMembers(params = {}) {
  return request.get('/api/admin/members', { params })
}

export function createMember(data) {
  return request.post('/api/admin/members', data)
}

export function getMemberDetail(id) {
  return request.get(`/api/admin/members/${id}`)
}

export function enableMember(id) {
  return request.put(`/api/admin/members/${id}/enable`)
}

export function disableMember(id) {
  return request.put(`/api/admin/members/${id}/disable`)
}

export function updateMemberLevel(id, data) {
  return request.put(`/api/admin/members/${id}/level`, data)
}

export function adjustMemberPoints(id, data) {
  return request.put(`/api/admin/members/${id}/points`, data)
}

export function resetMemberPassword(id, data) {
  return request.put(`/api/admin/members/${id}/password`, data)
}
