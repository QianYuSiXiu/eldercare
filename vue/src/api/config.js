import request from '@/utils/request'

export function listConfigs() {
  return request.get('/api/admin/config')
}

export function getConfig(key) {
  return request.get(`/api/admin/config/${key}`)
}

export function updateConfig(key, data) {
  return request.put(`/api/admin/config/${key}`, data)
}

export function listSysDicts(dictType) {
  return request.get('/api/admin/dict', { params: dictType ? { dictType } : {} })
}

export function createSysDict(data) {
  return request.post('/api/admin/dict', data)
}

export function updateSysDict(id, data) {
  return request.put(`/api/admin/dict/${id}`, data)
}

export function deleteSysDict(id) {
  return request.delete(`/api/admin/dict/${id}`)
}
