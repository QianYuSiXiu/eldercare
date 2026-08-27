<script setup>
import { nextTick, onMounted, ref } from 'vue'
import { showToast } from 'vant'
import {
  createChatSession,
  listChatSessions,
  getChatSessionMessages,
  deleteChatSession,
  streamChatMessage,
} from '@/api/chat'

const sessions = ref([])
const currentSessionId = ref(null)
const messages = ref([])
const input = ref('')
const loading = ref(false)
const listRef = ref(null)

onMounted(async () => {
  await loadSessions()
})

async function loadSessions() {
  try {
    const result = await listChatSessions()
    sessions.value = Array.isArray(result) ? result : []
    if (sessions.value.length && !currentSessionId.value) {
      currentSessionId.value = sessions.value[0].id
      await loadMessages(sessions.value[0].id)
    }
  } catch (error) {
    console.error(error)
    showToast('会话列表加载失败')
  }
}

async function loadMessages(id) {
  try {
    currentSessionId.value = id
    const result = await getChatSessionMessages(id)
    messages.value = Array.isArray(result) ? result : []
    scrollToBottom()
  } catch (error) {
    console.error(error)
    messages.value = []
  }
}

async function createSession() {
  try {
    const result = await createChatSession()
    const session = result || { id: Date.now() }
    sessions.value.unshift(session)
    currentSessionId.value = session.id
    messages.value = []
  } catch (error) {
    console.error(error)
    showToast('新建会话失败')
  }
}

async function sendMessage() {
  const content = input.value.trim()
  if (!content || !currentSessionId.value || loading.value) return

  loading.value = true
  input.value = ''

  // 1. 本地立即展示用户气泡
  messages.value.push({ id: `u-${Date.now()}`, role: 'user', content })
  scrollToBottom()

  // 2. 预置一个空的 AI 气泡，用于流式逐字填充
  const assistantMsg = { id: `a-${Date.now()}`, role: 'assistant', content: '' }
  messages.value.push(assistantMsg)
  scrollToBottom()

  try {
    await streamChatMessage(
      { sessionId: currentSessionId.value, content },
      (text) => {
        assistantMsg.content += text
        scrollToBottom()
      },
    )
    // 流结束，刷新会话列表让更新时间排序前移
    await loadSessions()
  } catch (error) {
    console.error(error)
    if (!assistantMsg.content) {
      assistantMsg.content = '【AI 服务暂时不可用，请稍后再试】'
    } else {
      assistantMsg.content += '\n\n（发送中断）'
    }
  } finally {
    loading.value = false
    scrollToBottom()
  }
}

async function handleDeleteSession(id) {
  try {
    await deleteChatSession(id)
    sessions.value = sessions.value.filter((item) => item.id !== id)
    if (currentSessionId.value === id) {
      currentSessionId.value = sessions.value[0]?.id || null
      messages.value = []
      if (currentSessionId.value) await loadMessages(currentSessionId.value)
    }
    showToast('会话已删除')
  } catch (error) {
    console.error(error)
    showToast('删除失败')
  }
}

function scrollToBottom() {
  nextTick(() => {
    if (listRef.value) {
      listRef.value.scrollTop = listRef.value.scrollHeight
    }
  })
}
</script>

<template>
  <div class="page-container">
    <div class="page-header">
      <h2>AI 健康助手</h2>
      <van-button size="small" type="primary" @click="createSession">新建会话</van-button>
    </div>

    <div class="chat-layout">
      <div class="chat-sidebar panel">
        <div class="section-title" style="margin: 0 0 10px;">
          <span>会话列表</span>
        </div>
        <div v-if="sessions.length" class="session-list">
          <div
            v-for="session in sessions"
            :key="session.id"
            class="session-item"
            :class="{ active: currentSessionId === session.id }"
            @click="loadMessages(session.id)"
          >
            <div class="session-title">{{ session.title || '新对话' }}</div>
            <div class="session-time">{{ session.updatedAt || '刚刚' }}</div>
            <van-icon name="delete-o" size="16" @click.stop="handleDeleteSession(session.id)" />
          </div>
        </div>
        <div v-else class="empty-state">暂无会话</div>
      </div>

      <div class="chat-panel panel">
        <div ref="listRef" class="chat-message-list">
          <div v-if="messages.length">
            <div
              v-for="msg in messages"
              :key="msg.id || msg.createdAt"
              class="message-item"
              :class="msg.role === 'user' ? 'mine' : 'other'"
            >
              <div class="bubble">{{ msg.content || msg.text || '无内容' }}</div>
            </div>
          </div>
          <div v-else class="empty-state">开始和健康助手对话吧</div>
        </div>

        <div class="chat-input">
          <van-field
            v-model="input"
            rows="1"
            autosize
            type="textarea"
            placeholder="输入您的问题..."
            :disabled="loading"
          />
          <van-button
            type="primary"
            :loading="loading"
            :disabled="!input.trim() || loading"
            @click="sendMessage"
          >发送</van-button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.chat-layout {
  display: grid;
  grid-template-columns: 280px minmax(0, 1fr);
  gap: 16px;
  min-height: 540px;
}
.chat-sidebar,
.chat-panel {
  background: #fff;
  border-radius: 18px;
  padding: 14px;
}
.session-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.session-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  border: 1px solid #edf1f7;
  border-radius: 12px;
  padding: 10px 12px;
  cursor: pointer;
}
.session-item.active {
  background: #edf5ff;
  border-color: #b9d6ff;
}
.session-title {
  font-weight: 600;
  flex: 1;
}
.session-time {
  color: #8a96ac;
  font-size: 12px;
}
.chat-message-list {
  min-height: 420px;
  max-height: 560px;
  overflow-y: auto;
  padding: 10px 6px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.message-item {
  display: flex;
}
.message-item.mine {
  justify-content: flex-end;
}
.bubble {
  max-width: 75%;
  border-radius: 14px;
  padding: 10px 12px;
  background: #eef5ff;
  color: #1d2b3a;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-word;
}
.message-item.mine .bubble {
  background: linear-gradient(135deg, #4a8bff, #6aa7ff);
  color: #fff;
}
.chat-input {
  display: flex;
  gap: 10px;
  align-items: flex-end;
  border-top: 1px solid #edf1f7;
  padding-top: 12px;
}
@media (max-width: 640px) {
  .chat-layout {
    grid-template-columns: 1fr;
  }
  .chat-sidebar {
    display: none;
  }
}
</style>
