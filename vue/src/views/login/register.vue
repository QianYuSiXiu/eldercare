<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { register } from '@/api/auth'

const router = useRouter()
const loading = ref(false)
const form = reactive({
  realName: '',
  phone: '',
  password: '',
  confirmPassword: '',
})

async function onSubmit() {
  if (!form.realName || !form.phone || !form.password) {
    showToast('请完整填写注册信息')
    return
  }
  if (form.password !== form.confirmPassword) {
    showToast('两次输入的密码不一致')
    return
  }

  loading.value = true
  try {
    await register({
      realName: form.realName,
      phone: form.phone,
      password: form.password,
    })
    showToast('注册成功，请登录')
    router.replace('/login')
  } catch (error) {
    console.error(error)
    showToast(error?.response?.data?.message || '注册失败')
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
          <van-icon name="user-circle-o" size="30" color="#fff" />
        </div>
        <h1>会员注册</h1>
        <p>创建您的养老健康账户</p>
      </div>

      <van-form class="login-form" @submit="onSubmit">
        <van-field v-model="form.realName" name="realName" label="姓名" placeholder="请输入真实姓名" clearable />
        <van-field v-model="form.phone" name="phone" label="手机号" placeholder="请输入手机号" clearable />
        <van-field v-model="form.password" name="password" type="password" label="密码" placeholder="请输入密码" clearable />
        <van-field v-model="form.confirmPassword" name="confirmPassword" type="password" label="确认密码" placeholder="请再次输入密码" clearable />

        <div style="margin: 18px 0 0;">
          <van-button round block type="primary" native-type="submit" :loading="loading" size="large">
            立即注册
          </van-button>
        </div>

        <div style="margin-top: 16px; text-align: center; color: #7c8aa5; font-size: 12px;">
          已有账号？
          <span style="color: #4a8bff; cursor: pointer" @click="$router.push('/login')">去登录</span>
        </div>
      </van-form>
    </div>
  </div>
</template>
