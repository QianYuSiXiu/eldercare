import request from '@/utils/request'
import { useUserStore } from '@/stores/user'

const BASE_URL = 'http://127.0.0.1:8080'

export function createChatSession() {
  return request.post('/api/member/chat/sessions')
}

export function listChatSessions() {
  return request.get('/api/member/chat/sessions')
}

export function deleteChatSession(id) {
  return request.delete(`/api/member/chat/sessions/${id}`)
}

export function getChatSessionMessages(id) {
  return request.get(`/api/member/chat/sessions/${id}/messages`)
}

export function sendChatMessage(data) {
  return request.post('/api/member/chat/messages', data)
}

/**
 * SSE 流式问答。
 * axios 无法直接读取流式响应体，这里用原生 fetch 逐段读取，
 * 并把解析出的每一段文本通过 onChunk 回调交给调用方逐字渲染。
 *
 * @param {Object} data     { sessionId, content }
 * @param {Function} onChunk 每解析出一段文本时回调 (text) => void
 * @returns {Promise<void>}
 */
export async function streamChatMessage(data, onChunk) {
  const userStore = useUserStore()
  const token = userStore.accessToken

  const resp = await fetch(`${BASE_URL}/api/member/chat/stream`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      Authorization: `Bearer ${token}`,
    },
    body: JSON.stringify(data),
  })

  if (!resp.ok || !resp.body) {
    throw new Error(`HTTP ${resp.status}`)
  }

  const reader = resp.body.getReader()
  const decoder = new TextDecoder('utf-8')
  let buffer = ''

  function dispatch(eventText) {
    // 解析 SSE 事件文本，提取所有 data: 行拼接
    const lines = eventText.split('\n')
    const dataLines = lines.filter((line) => line.startsWith('data:'))
    const text = dataLines.map((line) => line.slice(5).trimStart()).join('\n')
    if (text) onChunk(text)
  }

  // 从缓冲区中持续提取以 \n\n 分隔的完整事件
  function drain() {
    let idx = buffer.indexOf('\n\n')
    while (idx >= 0) {
      const eventText = buffer.slice(0, idx)
      buffer = buffer.slice(idx + 2)
      dispatch(eventText)
      idx = buffer.indexOf('\n\n')
    }
  }

  while (true) {
    const { done, value } = await reader.read()
    if (done) break
    buffer += decoder.decode(value, { stream: true })
    drain()
  }

  // 流结束，处理缓冲区可能残留的最后一段（部分服务端不以 \n\n 收尾）
  buffer += decoder.decode()
  if (buffer.trim()) {
    dispatch(buffer)
  }
}
