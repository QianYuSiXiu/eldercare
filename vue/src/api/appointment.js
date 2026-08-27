import request from '@/utils/request'

export function listAppointmentPackages() {
  return request.get('/api/member/appointment/packages')
}

export function getAvailableSlots(packageId, appointDate) {
  return request.get('/api/member/appointment/slots', {
    params: { packageId, appointDate },
  })
}

export function createAppointment(data) {
  return request.post('/api/member/appointment', data)
}

export function listMyAppointments() {
  return request.get('/api/member/appointment')
}

export function cancelAppointment(id) {
  return request.put(`/api/member/appointment/${id}/cancel`)
}

export function adminListAppointmentPackages() {
  return request.get('/api/admin/appointment/packages')
}

export function adminListAppointmentSlots(packageId, appointDate) {
  return request.get('/api/admin/appointment/slots', {
    params: { packageId, appointDate },
  })
}

export function createAppointmentPackage(data) {
  return request.post('/api/admin/appointment/packages', data)
}

export function updateAppointmentPackage(id, data) {
  return request.put(`/api/admin/appointment/packages/${id}`, data)
}

export function deleteAppointmentPackage(id) {
  return request.delete(`/api/admin/appointment/packages/${id}`)
}

export function batchCreateAppointmentSlots(data) {
  return request.post('/api/admin/appointment/slots/batch', data)
}

export function deleteAppointmentSlot(id) {
  return request.delete(`/api/admin/appointment/slots/${id}`)
}

export function listAppointments(params = {}) {
  return request.get('/api/admin/appointment', { params })
}

export function adminListAppointments(params = {}) {
  return request.get('/api/admin/appointment', { params })
}

export function confirmAppointment(id) {
  return request.put(`/api/admin/appointment/${id}/confirm`)
}

export function uploadAppointmentReport(id, file) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post(`/api/admin/appointment/${id}/report`, formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  })
}
