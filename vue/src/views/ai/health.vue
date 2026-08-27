<script setup>
import { onMounted, ref } from 'vue'
import { showToast } from 'vant'
import {
  getHealthProfile,
  generateHealthAdvice,
  analyzeHealthTrend,
  triggerHealthWarning,
} from '@/api/ai'

const profile = ref(null)
const profileLoading = ref(false)
const advice = ref('')
const adviceLoading = ref(false)
const trend = ref('')
const trendLoading = ref(false)
const warningLoading = ref(false)

onMounted(async () => {
  await loadProfile()
})

async function loadProfile() {
  profileLoading.value = true
  try {
    profile.value = await getHealthProfile()
  } catch (error) {
    console.error(error)
  } finally {
    profileLoading.value = false
  }
}

async function handleAdvice() {
  adviceLoading.value = true
  try {
    const result = await generateHealthAdvice()
    advice.value = result?.content || ''
    if (!advice.value) showToast('未获取到建议')
  } catch (error) {
    console.error(error)
    showToast(error?.response?.data?.message || '生成建议失败')
  } finally {
    adviceLoading.value = false
  }
}

async function handleTrend() {
  trendLoading.value = true
  try {
    const result = await analyzeHealthTrend()
    trend.value = result?.content || ''
    if (!trend.value) showToast('未获取到分析结果')
  } catch (error) {
    console.error(error)
    showToast(error?.response?.data?.message || '趋势分析失败')
  } finally {
    trendLoading.value = false
  }
}

async function handleWarning() {
  warningLoading.value = true
  try {
    const triggered = await triggerHealthWarning()
    showToast(triggered ? '已生成健康提醒，请查看消息中心' : '当前健康指标正常')
  } catch (error) {
    console.error(error)
    showToast(error?.response?.data?.message || '检测失败')
  } finally {
    warningLoading.value = false
  }
}
</script>

<template>
  <div class="page-container">
    <div class="page-header">
      <h2>AI 健康分析</h2>
      <span class="small-tag">智能助手</span>
    </div>

    <!-- 健康画像 -->
    <div class="section-title"><span>我的健康画像</span></div>
    <div v-if="profile" class="info-card panel">
      <div style="display: flex; justify-content: space-between; align-items: center;">
        <div>
          <p class="label">基础信息</p>
          <h3 style="margin-top: 8px; font-size: 20px;">
            {{ profile.name || '未实名' }}
            <span style="font-size: 13px; font-weight: 400; opacity: 0.85;">
              {{ profile.age ? profile.age + ' 岁' : '' }} {{ profile.gender || '' }}
            </span>
          </h3>
        </div>
        <van-icon name="contact-o" size="28" />
      </div>
      <p style="margin-top: 12px; font-size: 13px; opacity: 0.9; line-height: 1.8;">
        身高 {{ profile.height ?? '--' }}cm · 体重 {{ profile.weight ?? '--' }}kg · BMI {{ profile.bmi ?? '--' }}
      </p>
    </div>
    <div v-else-if="profileLoading" class="panel" style="padding: 18px; text-align: center; color: #8893a7;">加载中...</div>
    <div v-else class="panel" style="padding: 18px; text-align: center; color: #8893a7;">暂无健康画像</div>

    <!-- 指标卡片 -->
    <div v-if="profile" class="card-grid" style="margin-top: 14px;">
      <div class="panel" style="padding: 16px 12px; text-align: center;">
        <p style="margin: 0; color: #8692a6; font-size: 12px;">血压</p>
        <p style="margin: 8px 0 0; font-size: 24px; font-weight: 700;">
          {{ profile.systolic ?? '--' }}/{{ profile.diastolic ?? '--' }}
        </p>
      </div>
      <div class="panel" style="padding: 16px 12px; text-align: center;">
        <p style="margin: 0; color: #8692a6; font-size: 12px;">血糖</p>
        <p style="margin: 8px 0 0; font-size: 24px; font-weight: 700;">{{ profile.bloodSugar ?? '--' }}</p>
      </div>
      <div class="panel" style="padding: 16px 12px; text-align: center;">
        <p style="margin: 0; color: #8692a6; font-size: 12px;">心率</p>
        <p style="margin: 8px 0 0; font-size: 24px; font-weight: 700;">{{ profile.heartRate ?? '--' }}</p>
      </div>
      <div class="panel" style="padding: 16px 12px; text-align: center;">
        <p style="margin: 0; color: #8692a6; font-size: 12px;">BMI</p>
        <p style="margin: 8px 0 0; font-size: 24px; font-weight: 700;">{{ profile.bmi ?? '--' }}</p>
      </div>
    </div>

    <!-- AI 功能 -->
    <div class="section-title"><span>AI 智能分析</span></div>
    <div class="quick-actions" style="margin-top: 0;">
      <div class="action-item" @click="handleAdvice">
        <van-icon name="notes-o" />
        <div>健康建议</div>
      </div>
      <div class="action-item" @click="handleTrend">
        <van-icon name="chart-trending-o" />
        <div>趋势分析</div>
      </div>
      <div class="action-item" @click="handleWarning">
        <van-icon name="warning-o" />
        <div>异常检测</div>
      </div>
    </div>

    <!-- 健康建议结果 -->
    <div v-if="adviceLoading || advice" class="section-title" style="margin-top: 22px;">
      <span>健康建议</span>
      <van-button v-if="!adviceLoading && advice" size="small" plain @click="advice = ''">收起</van-button>
    </div>
    <div v-if="adviceLoading" class="panel" style="padding: 18px 14px; text-align: center; color: #8893a7;">AI 正在生成建议...</div>
    <div v-else-if="advice" class="panel ai-result" style="padding: 18px 16px;">{{ advice }}</div>

    <!-- 趋势分析结果 -->
    <div v-if="trendLoading || trend" class="section-title" style="margin-top: 22px;">
      <span>趋势分析</span>
      <van-button v-if="!trendLoading && trend" size="small" plain @click="trend = ''">收起</van-button>
    </div>
    <div v-if="trendLoading" class="panel" style="padding: 18px 14px; text-align: center; color: #8893a7;">AI 正在分析趋势...</div>
    <div v-else-if="trend" class="panel ai-result" style="padding: 18px 16px;">{{ trend }}</div>
  </div>
</template>

<style scoped>
.ai-result {
  line-height: 1.9;
  color: #4b5563;
  white-space: pre-wrap;
  word-break: break-word;
  font-size: 14px;
}
.quick-actions .action-item {
  cursor: pointer;
}
</style>
