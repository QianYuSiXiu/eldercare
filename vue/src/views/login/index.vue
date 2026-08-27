<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { login } from '@/api/auth'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const form = reactive({
  phone: '13800138000',
  password: 'Test@123456',
})

async function onSubmit() {
  loading.value = true
  try {
    const result = await login(form)
    userStore.setAuth(result)
    showToast('登录成功')
    router.replace('/home')
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-page">
    <div class="login-wrap">
      <div class="login-brand">
        <div style="display: inline-flex; align-items: center; justify-content: center; width: 64px; height: 64px; border-radius: 18px; background: linear-gradient(135deg, #4a8bff, #79c9b6); box-shadow: 0 12px 22px rgba(74, 139, 255, 0.2);">
          <van-icon name="flower-o" size="30" color="#fff" />
        </div>
        <h1>悠享养老</h1>
        <p>健康管理与社区生活一体化服务</p>
      </div>

      <van-form class="login-form" @submit="onSubmit">
        <van-field v-model="form.phone" name="phone" label="手机号" placeholder="请输入手机号" clearable />
        <van-field v-model="form.password" name="password" type="password" label="密码" placeholder="请输入密码" clearable />

        <div style="margin: 18px 0 0;">
          <van-button round block type="primary" native-type="submit" :loading="loading" size="large">
            立即登录
          </van-button>
        </div>

        <div style="margin-top: 16px; text-align: center; color: #7c8aa5; font-size: 12px;">
          试用账号：13800138000 / Test@123456
        </div>
      </van-form>
    </div>
  </div>
</template>
