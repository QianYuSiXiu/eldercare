import request from '@/utils/request'

export function listHealthRecords(userId) {
  return request.get(`/api/admin/health-record/${userId}`)
}

export function getHealthTrend(userId) {
  return request.get(`/api/admin/health-record/${userId}/trend`)
}
