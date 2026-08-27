<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { showDialog, showToast } from 'vant'
import { logout } from '@/api/auth'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const user = computed(() => userStore.userInfo || {})

const actions = [
  { label: '个人资料', icon: 'user-circle-o', path: '/user/profile' },
  { label: '修改密码', icon: 'edit', path: '/user/password' },
  { label: '积分明细', icon: 'gem-o', path: '/user/points' },
]

async function handleLogout() {
  showDialog({
    title: '确认退出',
    message: '确定要退出当前账号吗？',
    confirmButtonText: '退出',
  }).then(async () => {
    try {
      await logout()
      userStore.clearAuth()
      showToast('已退出登录')
      router.replace('/login')
    } catch (error) {
      console.error(error)
      userStore.clearAuth()
      router.replace('/login')
    }
  }).catch(() => {})
}
</script>

<template>
  <div style="padding-bottom: 60px">
    <div class="user-header">
      <div class="name">
        <div style="width: 42px; height: 42px; border-radius: 14px; display: flex; align-items: center; justify-content: center; background: rgba(255,255,255,0.18);">
          <van-icon name="manager-o" size="26" />
        </div>
        <span>{{ user.realName || '尊敬的会员' }}</span>
      </div>
      <div class="meta">{{ user.phone || '13800138000' }} · {{ user.memberLevel || '普通会员' }}</div>
    </div>

    <div class="user-panel">
      <van-cell title="积分余额" :value="`${user.points || 0} 分`" icon="gem-o" />
      <van-cell title="健康状况" value="良好" icon="chart-trending-o" />
      <van-cell title="最近签到" value="2026-08-24" icon="calendar-o" />
    </div>

    <div class="page-container" style="padding-top: 12px">
      <div class="panel" style="padding: 10px 0;">
        <van-cell
          v-for="item in actions"
          :key="item.label"
          :title="item.label"
          :icon="item.icon"
          is-link
          @click="router.push(item.path)"
        />
      </div>

      <div style="margin-top: 18px;">
        <van-button block round type="danger" plain @click="handleLogout">退出登录</van-button>
      </div>
    </div>
  </div>
</template>
