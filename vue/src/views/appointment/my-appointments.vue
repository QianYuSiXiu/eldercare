<script setup>
import { onMounted, ref } from 'vue'
import { showToast } from 'vant'
import { cancelAppointment, listMyAppointments } from '@/api/appointment'

const appointments = ref([])

async function loadAppointments() {
  try {
    const result = await listMyAppointments()
    appointments.value = Array.isArray(result) ? result : []
  } catch (error) {
    console.error(error)
  }
}

async function handleCancel(id) {
  try {
    await cancelAppointment(id)
    showToast('预约已取消')
    loadAppointments()
  } catch (error) {
    console.error(error)
  }
}

onMounted(() => {
  loadAppointments()
})
</script>

<template>
  <div class="page-container">
    <div class="page-header">
      <h2>我的预约</h2>
    </div>

    <div v-if="appointments.length" class="list-block">
      <van-card v-for="item in appointments" :key="item.id" :title="item.packageName || '体检套餐'" :desc="`${item.appointDate} ${item.timeRange}`">
        <template #tags>
          <van-tag :type="item.status === '已取消' ? 'danger' : 'primary'" plain>{{ item.status || '已预约' }}</van-tag>
        </template>
        <template #footer>
          <van-button v-if="item.status !== '已取消'" size="small" type="danger" plain @click="handleCancel(item.id)">取消预约</van-button>
        </template>
      </van-card>
    </div>

    <div v-else class="empty-state">暂无预约记录</div>
  </div>
</template>
