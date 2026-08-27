import request from '@/utils/request'

export function createHealthRecord(data) {
  return request.post('/api/member/health', data)
}

export function listHealthRecords() {
  return request.get('/api/member/health')
}

export function getHealthTrend() {
  return request.get('/api/member/health/trend')
}
