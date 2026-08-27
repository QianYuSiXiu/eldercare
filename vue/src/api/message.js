import request from '@/utils/request'

export function listMessages(params = {}) {
  return request.get('/api/admin/message', { params })
}

export function sendMessage(data) {
  return request.post('/api/admin/message', data)
}

export function updateMessage(id, data) {
  return request.put(`/api/admin/message/${id}`, data)
}

export function batchSendMessage(data) {
  return request.post('/api/admin/message/batch', data)
}

export function deleteMessage(id) {
  return request.delete(`/api/admin/message/${id}`)
}

export function listMemberMessages(params = {}) {
  return request.get('/api/member/message', { params })
}

export function getMemberMessage(id) {
  return request.get(`/api/member/message/${id}`)
}

export function markMemberMessageRead(id) {
  return request.put(`/api/member/message/${id}/read`)
}

export function markAllMemberMessagesRead() {
  return request.put('/api/member/message/read-all')
}

export function getUnreadMessageCount() {
  return request.get('/api/member/message/unread-count')
}
