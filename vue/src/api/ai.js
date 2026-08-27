import request from '@/utils/request'

// ==================== AI 健康能力 ====================

/** 查询当前用户健康画像 */
export function getHealthProfile() {
  return request.get('/api/member/ai/health/profile')
}

/** 生成 AI 健康建议 */
export function generateHealthAdvice() {
  return request.post('/api/member/ai/health/advice')
}

/** 生成 AI 健康趋势分析 */
export function analyzeHealthTrend() {
  return request.post('/api/member/ai/health/trend-analysis')
}

/** 手动触发健康指标异常检测与 AI 提醒 */
export function triggerHealthWarning() {
  return request.post('/api/member/ai/warning')
}

/** 对指定评测结果执行 AI 评分与建议（依赖会员端评测提交接口返回 assessmentId） */
export function analyzeAssessment(assessmentId) {
  return request.post(`/api/member/ai/assessment/${assessmentId}/analyze`)
}
