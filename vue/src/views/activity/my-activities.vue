<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { listMyActivities } from '@/api/activity'

const router = useRouter()
const activities = ref([])

function normalizeActivity(item) {
  return {
    ...item,
    activityId: item.activityId ?? item.id,
    displayTime: item.activityStartTime ? `${item.activityStartTime} 至 ${item.activityEndTime || item.activityStartTime}` : '活动时间待定'
  }
}

onMounted(async () => {
  try {
    const result = await listMyActivities()
    activities.value = Array.isArray(result) ? result.map(normalizeActivity) : []
  } catch (error) {
    console.error(error)
  }
})
</script>

<template>
  <div class="page-container">
    <div class="page-header">
      <h2>我的活动</h2>
    </div>

    <div v-if="activities.length" class="list-block">
      <van-card v-for="item in activities" :key="item.activityId ?? item.id" :title="item.title || '活动'" :desc="item.displayTime || '活动时间待定'">
        <template #tags>
          <van-tag plain type="success">{{ item.checkInStatus || '已报名' }}</van-tag>
        </template>
        <template #footer>
          <van-button size="small" plain @click="router.push(`/activity/my/${item.activityId ?? item.id}`)">查看详情</van-button>
        </template>
      </van-card>
    </div>

    <div v-else class="empty-state">您还没有报名任何活动</div>
  </div>
</template>
