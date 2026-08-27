<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()

const actions = [
  { label: '快速打卡', icon: 'edit', path: '/health/record' },
  { label: '历史记录', icon: 'clock-o', path: '/health/history' },
  { label: '趋势分析', icon: 'chart-trending-o', path: '/health/trend' },
  { label: 'AI 健康分析', icon: 'smile-o', path: '/ai-health' },
]
</script>

<template>
  <div class="page-container">
    <div class="page-header">
      <h2>健康中心</h2>
      <span class="small-tag">已连续打卡 12 天</span>
    </div>

    <div class="info-card panel">
      <p class="label">本月健康评分</p>
      <div class="value">92</div>
    </div>

    <div class="quick-actions" style="margin-top: 20px">
      <div v-for="item in actions" :key="item.label" class="action-item" @click="router.push(item.path)">
        <van-icon :name="item.icon" />
        <div>{{ item.label }}</div>
      </div>
    </div>

    <div class="section-title">
      <span>健康建议</span>
    </div>

    <div class="panel" style="padding: 18px 14px; line-height: 1.8; color: #4b5563">
      • 每日步行 30 分钟，保持规律作息。<br />
      • 继续关注血压和血糖变化，控制高盐饮食。<br />
      • 近日适量做力量训练，提高平衡能力。<br />
      • 如有头晕或心悸，请及时就医。
    </div>
  </div>
</template>
