<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { listHealthRecords } from '@/api/health'

const router = useRouter()
const records = ref([])

function formatTime(value) {
  if (!value) return '--'
  return new Date(value).toLocaleString('zh-CN', { month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit' })
}

onMounted(async () => {
  try {
    const result = await listHealthRecords()
    records.value = Array.isArray(result) ? result : []
  } catch (error) {
    console.error(error)
  }
})
</script>

<template>
  <div class="page-container">
    <div class="page-header">
      <h2>健康记录</h2>
      <van-button size="small" type="primary" @click="router.push('/health/record')">新增记录</van-button>
    </div>

    <div v-if="records.length" class="list-block">
      <van-card v-for="item in records" :key="item.id" :title="`血压 ${item.systolic || '--'}/${item.diastolic || '--'}`" :desc="item.memo || '健康状态正常'">
        <template #tags>
          <van-tag plain type="primary">血糖 {{ item.bloodSugar || '--' }}</van-tag>
        </template>
        <template #footer>
          <span style="color: #8692a6; font-size: 12px">{{ formatTime(item.recordedTime) }}</span>
        </template>
      </van-card>
    </div>

    <div v-else class="empty-state">暂无健康记录，先完成一次打卡吧。</div>
  </div>
</template>
