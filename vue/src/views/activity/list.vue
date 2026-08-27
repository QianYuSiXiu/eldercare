<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { listActivities, registerActivity } from '@/api/activity'

const router = useRouter()
const activities = ref([])
const registeringIds = ref(new Set())

function getStatusMeta(status) {
  const map = {
    报名中: { type: 'primary', text: '报名中' },
    进行中: { type: 'success', text: '进行中' },
    已结束: { type: 'default', text: '已结束' },
  }
  return map[status] || { type: 'warning', text: status || '状态未知' }
}

onMounted(async () => {
  try {
    const result = await listActivities()
    activities.value = Array.isArray(result) ? result : []
  } catch (error) {
    console.error(error)
  }
})

async function handleRegister(id) {
  if (registeringIds.value.has(id)) return
  registeringIds.value.add(id)
  try {
    await registerActivity(id)
    showToast('报名成功')
  } catch (error) {
    console.error(error)
    const message = error?.response?.data?.message || error?.message || '报名失败'
    showToast(message)
  } finally {
    registeringIds.value.delete(id)
  }
}
</script>

<template>
  <div class="page-container">
    <div class="page-header">
      <h2>社区活动</h2>
      <van-button size="small" type="primary" @click="router.push('/activity/my')">我的活动</van-button>
    </div>

    <div v-if="activities.length" class="list-block">
      <van-card v-for="item in activities" :key="item.id" :title="item.title" :thumb="item.coverUrl || 'https://img.yzcdn.cn/vant/ipad.jpeg'" :desc="item.content || '社区活动'">
        <template #tags>
          <div style="display: flex; flex-wrap: wrap; gap: 8px; align-items: center;">
            <van-tag plain :type="getStatusMeta(item.status).type">{{ getStatusMeta(item.status).text }}</van-tag>
            <van-tag plain type="primary">{{ item.currentParticipants || 0 }}/{{ item.maxParticipants || 0 }} 人</van-tag>
          </div>
        </template>
        <template #footer>
          <div style="display: flex; gap: 8px; justify-content: flex-end;">
            <van-button size="small" plain @click="router.push(`/activity/${item.id}`)">详情</van-button>
            <van-button v-if="item.status === '报名中'" size="small" type="primary" :disabled="registeringIds.has(item.id)" :loading="registeringIds.has(item.id)" @click="handleRegister(item.id)">立即报名</van-button>
            <van-button v-else size="small" type="default" disabled>{{ getStatusMeta(item.status).text }}</van-button>
          </div>
        </template>
      </van-card>
    </div>

    <div v-else class="empty-state">暂无活动</div>
  </div>
</template>
