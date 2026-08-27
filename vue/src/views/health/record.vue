<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { createHealthRecord } from '@/api/health'

const router = useRouter()
const loading = ref(false)
const form = reactive({
  systolic: 120,
  diastolic: 80,
  bloodSugar: 5.6,
  heartRate: 72,
  weight: 62,
  memo: '今日状态良好',
})

async function onSubmit() {
  loading.value = true
  try {
    await createHealthRecord({
      systolic: Number(form.systolic),
      diastolic: Number(form.diastolic),
      bloodSugar: Number(form.bloodSugar),
      heartRate: Number(form.heartRate),
      weight: Number(form.weight),
      memo: form.memo,
    })
    showToast('健康数据已记录')
    router.push('/health/history')
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="page-container">
    <div class="page-header">
      <h2>健康打卡</h2>
    </div>

    <div class="form-card">
      <van-form @submit="onSubmit">
        <van-field v-model.number="form.systolic" type="number" label="收缩压" placeholder="例如 120" />
        <van-field v-model.number="form.diastolic" type="number" label="舒张压" placeholder="例如 80" />
        <van-field v-model.number="form.bloodSugar" type="number" label="血糖 mmol/L" placeholder="例如 5.6" />
        <van-field v-model.number="form.heartRate" type="number" label="心率" placeholder="例如 72" />
        <van-field v-model.number="form.weight" type="number" label="体重 kg" placeholder="例如 62" />
        <van-field v-model="form.memo" rows="3" autosize label="备注" type="textarea" placeholder="记录今日状态" />

        <div style="margin-top: 22px">
          <van-button round block type="primary" native-type="submit" :loading="loading">提交记录</van-button>
        </div>
      </van-form>
    </div>
  </div>
</template>
