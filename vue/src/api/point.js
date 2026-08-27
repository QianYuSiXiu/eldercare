import request from '@/utils/request'

export function getPointList(pageNum = 1, pageSize = 10) {
  return request.get('/api/member/points/transactions', {
    params: { pageNum, pageSize },
  })
}

export function getPointTransactions(pageNum = 1, pageSize = 10) {
  return request.get('/api/member/points/transactions', {
    params: { pageNum, pageSize },
  })
}
