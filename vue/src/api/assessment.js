import request from '@/utils/request'

export function listQuestionnaires() {
  return request.get('/api/admin/assessment/questionnaires')
}

export function getQuestionnaire(id) {
  return request.get(`/api/admin/assessment/questionnaires/${id}`)
}

export function createQuestionnaire(data) {
  return request.post('/api/admin/assessment/questionnaires', data)
}

export function updateQuestionnaire(id, data) {
  return request.put(`/api/admin/assessment/questionnaires/${id}`, data)
}

export function deleteQuestionnaire(id) {
  return request.delete(`/api/admin/assessment/questionnaires/${id}`)
}

export function listQuestions(questionnaireId) {
  return request.get(`/api/admin/assessment/questionnaires/${questionnaireId}/questions`)
}

export function createQuestion(questionnaireId, data) {
  return request.post(`/api/admin/assessment/questionnaires/${questionnaireId}/questions`, data)
}

export function updateQuestion(questionId, data) {
  return request.put(`/api/admin/assessment/questions/${questionId}`, data)
}

export function deleteQuestion(questionId) {
  return request.delete(`/api/admin/assessment/questions/${questionId}`)
}

export function listMemberQuestionnaires() {
  return request.get('/api/member/assessment/questionnaires')
}

export function getMemberQuestionnaire(id) {
  return request.get(`/api/member/assessment/questionnaires/${id}`)
}

export function submitAssessment(data) {
  return request.post('/api/member/assessment/submit', data)
}

export function listAssessmentHistory() {
  return request.get('/api/member/assessment/history')
}

export function getAssessmentHistory(id) {
  return request.get(`/api/member/assessment/history/${id}`)
}
