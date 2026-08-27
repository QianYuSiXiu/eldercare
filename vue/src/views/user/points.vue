<script setup>
import { computed, onMounted, ref } from 'vue'
import { getPointList } from '@/api/point'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const items = ref([])

const totalPoints = computed(() => Number(userStore.userInfo?.points || 0))

function formatChange(value) {
  const amount = Number(value || 0)
  return amount > 0 ? `+${amount}` : `${amount}`
}

function formatTime(value) {
  if (!value) return ''
  return new Date(value).toLocaleString('zh-CN')
}

onMounted(async () => {
  try {
    const result = await getPointList()
    items.value = Array.isArray(result) ? result : []
  } catch (error) {
    console.error(error)
  }
})
</script>

<template>
  <div class="page-container">
    <div class="page-header">
      <h2>我的积分</h2>
    </div>

    <div class="info-card panel">
      <p class="label">当前积分余额</p>
      <div class="value">{{ totalPoints }}</div>
    </div>

    <div class="section-title">
      <span>积分明细</span>
    </div>

    <div v-if="items.length" class="list-block">
      <van-cell
        v-for="item in items"
        :key="item.id"
        :title="item.type || '积分变动'"
        :label="`${item.description || '积分变动'} · ${formatTime(item.createTime)}`"
        :value="formatChange(item.changeAmount)"
      >
        <template #label>
          <div>{{ item.description || '积分变动' }}</div>
          <div>{{ formatTime(item.createTime) }} · 余额 {{ item.balanceAfter ?? 0 }}</div>
        </template>
      </van-cell>
    </div>

    <div v-else class="empty-state">暂无积分明细</div>
  </div>
</template>
