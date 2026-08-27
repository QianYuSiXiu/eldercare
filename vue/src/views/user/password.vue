<script setup>
import { reactive, ref } from 'vue'
import { showToast } from 'vant'
import { useRouter } from 'vue-router'
import { updatePassword } from '@/api/profile'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const form = reactive({
  oldPassword: '',
  newPassword: '',
})

async function onSubmit() {
  loading.value = true
  try {
    await updatePassword(form)
    showToast('密码修改成功，请重新登录')
    userStore.clearAuth()
    setTimeout(() => {
      router.replace('/login')
    }, 500)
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
      <h2>修改密码</h2>
    </div>

    <div class="form-card">
      <van-form @submit="onSubmit">
        <van-field v-model="form.oldPassword" type="password" label="旧密码" placeholder="请输入旧密码" />
        <van-field v-model="form.newPassword" type="password" label="新密码" placeholder="请输入新密码" />

        <div style="margin-top: 20px">
          <van-button round block type="primary" native-type="submit" :loading="loading">确认修改</van-button>
        </div>
      </van-form>
    </div>
  </div>
</template>
