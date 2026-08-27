<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElCard, ElForm, ElFormItem, ElInput, ElButton, ElMessage } from 'element-plus'
import { login, getCurrentUser } from '@/api/auth'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)

const form = reactive({
  phone: '13800000000',
  password: '123456',
})

async function handleLogin() {
  loading.value = true
  try {
    const tokenData = await login(form)
    userStore.setAuth({
      accessToken: tokenData.accessToken,
      refreshToken: tokenData.refreshToken,
      userInfo: {},
    })

    const user = await getCurrentUser()
    userStore.updateUserInfo(user)

    const role = String(user.role || '').toUpperCase()
    if (role !== 'ADMIN') {
      userStore.clearAuth()
      ElMessage.error('当前账号不是管理员，请使用管理员账号登录')
      return
    }

    ElMessage.success('登录成功')
    router.replace('/admin/dashboard')
  } catch (error) {
    ElMessage.error(error?.message || '登录失败')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="admin-login-page">
    <el-card class="login-card" shadow="always">
      <div class="login-header">
        <div class="login-logo">E</div>
        <h2>养老院后台管理</h2>
      </div>

      <el-form :model="form" label-position="top">
        <el-form-item label="手机号">
          <el-input v-model="form.phone" placeholder="请输入管理员手机号" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" class="login-btn" :loading="loading" @click="handleLogin" style="width: 100%">
            登录后台
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<style scoped>
.admin-login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #edf4ff 0%, #dae8ff 100%);
}

.login-card {
  width: 420px;
  border-radius: 20px;
}

.login-header {
  text-align: center;
  margin-bottom: 26px;
}

.login-logo {
  width: 64px;
  height: 64px;
  margin: 0 auto 14px;
  border-radius: 18px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #5ea7ff, #7a6cff);
  color: #fff;
  font-size: 28px;
  font-weight: 700;
}

.login-btn {
  margin-top: 8px;
}
</style>
