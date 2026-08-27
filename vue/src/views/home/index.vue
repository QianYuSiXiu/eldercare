<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { getCurrentUser } from '@/api/auth'
import { listHealthRecords } from '@/api/health'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const latestHealth = ref(null)

const user = computed(() => userStore.userInfo || {})

const quickActions = [
  { label: '健康打卡', icon: 'records-o', path: '/health/record' },
  { label: '历史记录', icon: 'clock-o', path: '/health/history' },
  { label: '体检预约', icon: 'calendar-o', path: '/appointment' },
  { label: 'AI 助手', icon: 'chat-o', path: '/chat' },
]

async function loadUserInfo() {
  if (!userStore.accessToken) return
  try {
    const current = await getCurrentUser()
    userStore.updateUserInfo(current)
  } catch (error) {
    console.error('load user info failed', error)
  }
}

async function loadLatestHealth() {
  try {
    const result = await listHealthRecords()
    const records = Array.isArray(result) ? result : []
    latestHealth.value = records.length > 0 ? records[0] : null
  } catch (error) {
    console.error('load latest health failed', error)
  }
}

onMounted(async () => {
  await loadUserInfo()
  await loadLatestHealth()
})
</script>

<template>
  <div class="page-container">
    <div class="page-header">
      <h2>首页</h2>
      <span class="small-tag">会员 {{ user.memberLevel || '普通' }}</span>
    </div>

    <div class="info-card panel">
      <div style="display: flex; justify-content: space-between; align-items: center; gap: 12px;">
        <div>
          <p class="label">今日健康提醒</p>
          <h3 style="margin-top: 8px; font-size: 24px;">{{ user.realName || '亲爱的老人' }}</h3>
        </div>
        <div style="width: 52px; height: 52px; border-radius: 16px; background: rgba(255,255,255,0.18); display: flex; align-items: center; justify-content: center;">
          <van-icon name="good-job-o" size="26" />
        </div>
      </div>
      <p style="margin-top: 12px; font-size: 13px; opacity: 0.82; line-height: 1.7;">
        当前积分：{{ user.points || 0 }} 分 · {{ latestHealth ? '已更新最新健康记录' : '尚未记录健康数据' }}
      </p>
    </div>

    <div class="quick-actions">
      <div
        v-for="item in quickActions"
        :key="item.label"
        class="action-item"
        @click="router.push(item.path)"
      >
        <van-icon :name="item.icon" />
        <div>{{ item.label }}</div>
      </div>
    </div>

    <div class="ai-banner" @click="router.push('/chat')">
      <div class="ai-banner-left">
        <van-icon name="service-o" size="26" />
        <div>
          <div class="ai-banner-title">AI 健康助手</div>
          <div class="ai-banner-sub">血压高怎么办？饮食运动怎么调？随时问我</div>
        </div>
      </div>
      <div class="ai-banner-btn">
        <span>去提问</span>
        <van-icon name="arrow" size="14" />
      </div>
    </div>

    <div class="section-title">
      <span>健康概览</span>
      <van-button size="small" type="primary" plain @click="router.push('/health')">查看详情</van-button>
    </div>

    <div class="card-grid">

      <div class="panel" style="padding: 18px 14px; text-align: center; background: linear-gradient(180deg, #fff, #f8fbff);">
        <p style="margin: 0; color: #8692a6; font-size: 12px">血压</p>
        <p style="margin: 8px 0 0; font-size: 28px; font-weight: 700">{{ latestHealth ? `${latestHealth.systolic ?? '--'}/${latestHealth.diastolic ?? '--'}` : '--/--' }}</p>
      </div>
      <div class="panel" style="padding: 18px 14px; text-align: center; background: linear-gradient(180deg, #fff, #f8fbff);">
        <p style="margin: 0; color: #8692a6; font-size: 12px">体重</p>
        <p style="margin: 8px 0 0; font-size: 28px; font-weight: 700">{{ latestHealth ? `${latestHealth.weight ?? '--'}kg` : '--kg' }}</p>
      </div>
      <div class="panel" style="padding: 18px 14px; text-align: center; background: linear-gradient(180deg, #fff, #f8fbff);">
        <p style="margin: 0; color: #8692a6; font-size: 12px">心率</p>
        <p style="margin: 8px 0 0; font-size: 28px; font-weight: 700">{{ latestHealth ? (latestHealth.heartRate ?? '--') : '--' }}</p>
      </div>
      <div class="panel" style="padding: 18px 14px; text-align: center; background: linear-gradient(180deg, #fff, #f8fbff);">
        <p style="margin: 0; color: #8692a6; font-size: 12px">状态</p>
        <p style="margin: 8px 0 0; font-size: 18px; font-weight: 700">{{ latestHealth ? '已记录' : '待记录' }}</p>
      </div>
    </div>
  </div>
</template>

<style scoped>
.ai-banner {
  margin-top: 18px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  background: linear-gradient(135deg, #5b8def, #6ac7b2);
  color: #fff;
  border-radius: 18px;
  padding: 16px 14px;
  box-shadow: 0 12px 22px rgba(74, 139, 255, 0.22);
  cursor: pointer;
}
.ai-banner-left {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
}
.ai-banner-title {
  font-size: 16px;
  font-weight: 700;
}
.ai-banner-sub {
  margin-top: 3px;
  font-size: 12px;
  opacity: 0.88;
}
.ai-banner-btn {
  flex-shrink: 0;
  display: inline-flex;
  align-items: center;
  gap: 2px;
  background: rgba(255, 255, 255, 0.22);
  border-radius: 999px;
  padding: 6px 12px;
  font-size: 13px;
}
</style>
