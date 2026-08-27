<script setup>
import { onMounted, ref } from 'vue'
import { showToast } from 'vant'

const messages = ref([])
const page = ref(1)
const total = ref(0)

onMounted(async () => {
  await loadMessages()
})

async function loadMessages() {
  try {
    const result = await fetch('/api/member/message?pageNum=' + page.value + '&pageSize=10', {
      headers: { Authorization: `Bearer ${localStorage.getItem('access_token') || ''}` },
    }).then((res) => res.json())
    const data = result?.data || result || []
    messages.value = Array.isArray(data.records || data.list || data) ? (data.records || data.list || data) : []
    total.value = data.total || messages.value.length || 0
  } catch (error) {
    console.error(error)
    showToast('消息列表加载失败')
  }
}

function markRead(item) {
  if (!item || !item.id) return
  fetch(`/api/member/message/${item.id}/read`, {
    method: 'PUT',
    headers: { Authorization: `Bearer ${localStorage.getItem('access_token') || ''}` },
  }).then(() => {
    item.read = true
  }).catch((error) => {
    console.error(error)
    showToast('标记已读失败')
  })
}
</script>

<template>
  <div class="page-container">
    <div class="page-header">
      <h2>消息中心</h2>
      <van-tag type="primary" plain>{{ total }} 条</van-tag>
    </div>

    <div v-if="messages.length" class="list-block">
      <van-card v-for="item in messages" :key="item.id" :title="item.title || '系统消息'" :desc="item.content || '无内容'">
        <template #tags>
          <div style="display: flex; gap: 8px; align-items: center; flex-wrap: wrap; margin-top: 6px;">
            <van-tag plain :type="item.read ? 'default' : 'primary'">{{ item.read ? '已读' : '未读' }}</van-tag>
            <van-tag plain type="success">{{ item.createdAt || '刚刚' }}</van-tag>
          </div>
        </template>
        <template #footer>
          <div style="display: flex; justify-content: flex-end; gap: 8px;">
            <van-button v-if="!item.read" size="small" type="primary" @click="markRead(item)">标记已读</van-button>
            <van-button size="small" plain @click="showToast(item.content || '无详情')">查看</van-button>
          </div>
        </template>
      </van-card>
    </div>
    <div v-else class="empty-state">暂无消息</div>
  </div>
</template>
