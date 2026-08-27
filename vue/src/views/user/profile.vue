<script setup>
import { onMounted, reactive, ref } from 'vue'
import { showToast } from 'vant'
import { getProfile, updateProfile } from '@/api/profile'

const loading = ref(false)
const form = reactive({
  realName: '',
  gender: '女',
  birthDate: '1955-08-20',
  height: 162,
  avatar: '',
  emergencyContact: '13800138000',
})

async function loadProfile() {
  try {
    const result = await getProfile()
    Object.assign(form, {
      realName: result.realName || '',
      gender: result.gender || '女',
      birthDate: result.birthDate || '1955-08-20',
      height: result.height || 162,
      avatar: result.avatar || '',
      emergencyContact: result.emergencyContact || '',
    })
  } catch (error) {
    console.error(error)
  }
}

async function submitProfile() {
  loading.value = true
  try {
    await updateProfile({
      realName: form.realName,
      gender: form.gender,
      birthDate: form.birthDate,
      height: Number(form.height),
      avatar: form.avatar,
      emergencyContact: form.emergencyContact,
    })
    showToast('资料更新成功')
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadProfile()
})
</script>

<template>
  <div class="page-container">
    <div class="page-header">
      <h2>个人资料</h2>
    </div>

    <div class="form-card">
      <van-form @submit="submitProfile">
        <van-field v-model="form.realName" label="姓名" placeholder="请输入姓名" />
        <van-field v-model="form.gender" label="性别" placeholder="例如 女/男" />
        <van-field v-model="form.birthDate" label="出生日期" type="date" />
        <van-field v-model.number="form.height" type="number" label="身高（cm）" />
        <van-field v-model="form.avatar" label="头像链接" placeholder="可选" />
        <van-field v-model="form.emergencyContact" label="紧急电话" placeholder="手机号" />

        <div style="margin-top: 22px">
          <van-button round block type="primary" native-type="submit" :loading="loading">保存资料</van-button>
        </div>
      </van-form>
    </div>
  </div>
</template>
