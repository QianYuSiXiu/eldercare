<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { createAppointment, getAvailableSlots, listAppointmentPackages } from '@/api/appointment'

const router = useRouter()
const packageList = ref([])
const selectedPackageId = ref(null)
const selectedDate = ref(getDateString(new Date()))
const selectedSlotId = ref(null)
const slots = ref([])
const dateAvailability = ref({})

const activePackage = computed(() => packageList.value.find((item) => item.id === selectedPackageId.value) || {})
const visibleDates = computed(() => {
  const base = new Date()
  const dates = []
  for (let i = 0; i < 7; i += 1) {
    const date = new Date(base)
    date.setDate(base.getDate() + i)
    dates.push({
      value: getDateString(date),
      label: `${date.getMonth() + 1}/${date.getDate()}`,
      week: ['日', '一', '二', '三', '四', '五', '六'][date.getDay()],
      isToday: i === 0,
    })
  }
  return dates
})

function getDateString(date) {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

async function loadPackages() {
  try {
    const result = await listAppointmentPackages()
    packageList.value = Array.isArray(result) ? result : []
    if (packageList.value.length > 0 && !selectedPackageId.value) {
      selectedPackageId.value = packageList.value[0].id
    }
  } catch (error) {
    console.error('load packages failed', error)
  }
}

async function fetchSlots() {
  if (!selectedPackageId.value || !selectedDate.value) return
  try {
    const result = await getAvailableSlots(selectedPackageId.value, selectedDate.value)
    slots.value = Array.isArray(result) ? result : []
    selectedSlotId.value = slots.value.find((slot) => slot.remainingCount > 0)?.id || null
  } catch (error) {
    console.error(error)
    slots.value = []
  }
}

async function refreshAvailability() {
  if (!selectedPackageId.value) return

  const resultMap = {}
  for (const dateItem of visibleDates.value) {
    try {
      const result = await getAvailableSlots(selectedPackageId.value, dateItem.value)
      const available = Array.isArray(result) ? result.some((slot) => (slot.remainingCount || 0) > 0) : false
      resultMap[dateItem.value] = available
    } catch (error) {
      resultMap[dateItem.value] = false
    }
  }
  dateAvailability.value = resultMap
  if (!resultMap[selectedDate.value] && visibleDates.value.some((item) => resultMap[item.value])) {
    const firstAvailable = visibleDates.value.find((item) => resultMap[item.value])
    selectedDate.value = firstAvailable?.value || selectedDate.value
  }
}

watch(() => selectedPackageId.value, async () => {
  selectedSlotId.value = null
  await refreshAvailability()
  await fetchSlots()
}, { immediate: true })

watch(() => selectedDate.value, async () => {
  selectedSlotId.value = null
  await fetchSlots()
}, { immediate: true })

onMounted(() => {
  loadPackages()
})

async function confirmAppointment() {
  if (!selectedSlotId.value) {
    showToast('请选择可预约时段')
    return
  }

  try {
    await createAppointment({ packageId: selectedPackageId.value, slotId: selectedSlotId.value })
    showToast('预约成功')
    router.push('/appointment/my')
  } catch (error) {
    console.error(error)
  }
}
</script>

<template>
  <div class="page-container">
    <div class="page-header">
      <h2>体检预约</h2>
      <van-button size="small" type="primary" @click="router.push('/appointment/my')">我的预约</van-button>
    </div>

    <div class="section-title">
      <span>选择套餐</span>
    </div>

    <van-radio-group v-model="selectedPackageId">
      <van-cell-group inset>
        <van-cell v-for="item in packageList" :key="item.id" :title="item.name" :label="item.description" clickable @click="selectedPackageId = item.id">
          <template #right-icon>
            <van-radio :name="item.id" />
          </template>
          <template #extra>
            <span style="color: #4a8bff; font-weight: 700">¥{{ item.price }}</span>
          </template>
        </van-cell>
      </van-cell-group>
    </van-radio-group>

    <div class="section-title" style="margin-top: 18px">
      <span>选择日期</span>
    </div>

    <div class="date-grid">
      <button
        v-for="item in visibleDates"
        :key="item.value"
        class="date-item"
        :class="{ active: selectedDate === item.value, available: dateAvailability[item.value] }"
        @click="selectedDate = item.value"
      >
        <span class="weekday">{{ item.isToday ? '今天' : `周${item.week}` }}</span>
        <strong>{{ item.label }}</strong>
        <span class="status-badge" :class="dateAvailability[item.value] ? 'has-slot' : 'full'">
          {{ dateAvailability[item.value] ? '可约' : '满' }}
        </span>
      </button>
    </div>

    <div class="section-title">
      <span>可选时段</span>
      <span class="small-tag">{{ activePackage.name }}</span>
    </div>

    <div class="list-block" v-if="slots.length">
      <van-cell
        v-for="slot in slots"
        :key="slot.id"
        :title="slot.timeRange"
        :label="`剩余 ${slot.remainingCount || 0} 个名额`"
        clickable
        :class="{ 'selected-slot': selectedSlotId === slot.id }"
        @click="selectedSlotId = slot.id"
      >
        <template #right-icon>
          <van-icon :name="selectedSlotId === slot.id ? 'success' : 'circle'" :color="selectedSlotId === slot.id ? '#4a8bff' : '#c8d1de'" />
        </template>
      </van-cell>
    </div>

    <div v-else class="empty-state">当前日期暂无可预约时段</div>

    <div style="margin-top: 24px">
      <van-button round block type="primary" @click="confirmAppointment">确认预约</van-button>
    </div>
  </div>
</template>

<style scoped>
.selected-slot {
  background: rgba(74, 139, 255, 0.06);
  border-radius: 12px;
}

.date-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 10px;
  margin-bottom: 6px;
}

.date-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 5px;
  min-height: 96px;
  padding: 12px 8px;
  border: 1px solid #edf1f7;
  border-radius: 16px;
  background: #fff;
  color: #2b3a4a;
  box-shadow: 0 6px 14px rgba(31, 42, 55, 0.03);
}

.date-item.active {
  border-color: #4a8bff;
  background: linear-gradient(135deg, rgba(74, 139, 255, 0.1), rgba(115, 212, 177, 0.09));
  box-shadow: 0 10px 18px rgba(74, 139, 255, 0.12);
}

.date-item.available {
  border-color: rgba(117, 195, 154, 0.45);
}

.weekday {
  font-size: 11px;
  color: #7c8aa5;
}

.date-item strong {
  font-size: 18px;
}

.status-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 46px;
  padding: 4px 8px;
  border-radius: 999px;
  font-size: 11px;
  font-weight: 700;
}

.status-badge.has-slot {
  background: rgba(117, 195, 154, 0.12);
  color: #2fa06f;
}

.status-badge.full {
  background: rgba(160, 170, 184, 0.12);
  color: #7c8aa5;
}

@media (max-width: 420px) {
  .date-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}
</style>
