<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { resetPassword } from '@/api/auth'

const router = useRouter()
const loading = ref(false)
const form = reactive({
  phone: '',
  password: '',
  confirmPassword: '',
})

async function onSubmit() {
  if (!form.phone || !form.password) {
    showToast('请填写手机号和新密码')
    return
  }
  if (form.password !== form.confirmPassword) {
    showToast('两次输入的密码不一致')
    return
  }

  loading.value = true
  try {
    await resetPassword({
      phone: form.phone,
      password: form.password,
    })
    showToast('密码已重置，请重新登录')
    router.replace('/login')
  } catch (error) {
    console.error(error)
    showToast(error?.response?.data?.message || '密码重置失败')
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
          <van-icon name="shield-o" size="30" color="#fff" />
        </div>
        <h1>重置密码</h1>
        <p>请确认手机号后设置新密码</p>
      </div>

      <van-form class="login-form" @submit="onSubmit">
        <van-field v-model="form.phone" name="phone" label="手机号" placeholder="请输入手机号" clearable />
        <van-field v-model="form.password" name="password" type="password" label="新密码" placeholder="请输入新密码" clearable />
        <van-field v-model="form.confirmPassword" name="confirmPassword" type="password" label="确认密码" placeholder="请再次输入新密码" clearable />

        <div style="margin: 18px 0 0;">
          <van-button round block type="primary" native-type="submit" :loading="loading" size="large">
            确认重置
          </van-button>
        </div>

        <div style="margin-top: 16px; text-align: center; color: #7c8aa5; font-size: 12px;">
          记得密码？
          <span style="color: #4a8bff; cursor: pointer" @click="$router.push('/login')">返回登录</span>
        </div>
      </van-form>
    </div>
  </div>
</template>
