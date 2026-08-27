import request from '@/utils/request'

export function listActivities() {
  return request.get('/api/member/activities')
}

export function listMyActivities() {
  return request.get('/api/member/activities/my')
}

export function getActivityDetail(id) {
  return request.get(`/api/member/activities/${id}`)
}

export function registerActivity(id) {
  return request.post(`/api/member/activities/${id}/registration`)
}

export function cancelActivityRegistration(id) {
  return request.delete(`/api/member/activities/${id}/registration`)
}

export function listRegistrations(activityId) {
  return request.get(`/api/admin/activity/${activityId}/registrations`)
}

export function adminListActivities() {
  return request.get('/api/admin/activity')
}

export function adminGetActivity(id) {
  return request.get(`/api/admin/activity/${id}`)
}

export function adminCreateActivity(data) {
  return request.post('/api/admin/activity', data)
}

export function adminUpdateActivity(id, data) {
  return request.put(`/api/admin/activity/${id}`, data)
}

export function adminDeleteActivity(id) {
  return request.delete(`/api/admin/activity/${id}`)
}

export function adminListRegistrations(activityId) {
  return request.get(`/api/admin/activity/${activityId}/registrations`)
}
