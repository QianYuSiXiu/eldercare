<script setup>
import { computed, onMounted, ref } from 'vue'
import {
  ElCard,
  ElSelect,
  ElOption,
  ElTable,
  ElTableColumn,
  ElRow,
  ElCol,
  ElTag,
  ElEmpty,
} from 'element-plus'
import { listMembers } from '@/api/member'
import { listHealthRecords, getHealthTrend } from '@/api/healthRecord'

const members = ref([])
const selectedUserId = ref('')
const records = ref([])
const trend = ref([])
const trendMetric = ref('bloodPressure')
const metricOptions = [
  { label: '血压', value: 'bloodPressure' },
  { label: '血糖', value: 'bloodSugar' },
  { label: '心率', value: 'heartRate' },
  { label: '体重', value: 'weight' },
  { label: 'BMI', value: 'bmi' },
]

function normalizeList(resp) {
  if (Array.isArray(resp)) return resp
  if (Array.isArray(resp?.data)) return resp.data
  if (Array.isArray(resp?.list)) return resp.list
  if (Array.isArray(resp?.records)) return resp.records
  return []
}

function toNumber(value) {
  if (value === null || value === undefined || value === '') return null
  const number = Number(value)
  return Number.isFinite(number) ? number : null
}

function formatDate(value) {
  if (!value) return '-'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return value
  return `${date.getMonth() + 1}月${date.getDate()}日`
}

function getPressureText(row) {
  const systolic = toNumber(row.systolic ?? row.sys ?? row.high)
  const diastolic = toNumber(row.diastolic ?? row.dia ?? row.low)
  if (systolic !== null && diastolic !== null) return `${systolic}/${diastolic}`
  if (row.bloodPressure) return row.bloodPressure
  return '-'
}

function getMetricValue(row, metric) {
  switch (metric) {
    case 'bloodPressure':
      return toNumber((row.systolic ?? row.sys ?? row.high) ?? null)
    case 'bloodSugar':
      return toNumber(row.bloodSugar)
    case 'heartRate':
      return toNumber(row.heartRate)
    case 'weight':
      return toNumber(row.weight)
    case 'bmi':
      return toNumber(row.bmi)
    default:
      return null
  }
}

function getMetricLabel(metric) {
  return metricOptions.find((item) => item.value === metric)?.label || '健康指标'
}

function getMetricStatus(metric, value) {
  if (value === null || value === undefined) return { label: '暂无', type: 'info' }
  if (metric === 'bloodPressure') {
    if (value >= 90 && value <= 140) return { label: '正常', type: 'success' }
    if (value > 140) return { label: '偏高', type: 'warning' }
    return { label: '偏低', type: 'info' }
  }
  if (metric === 'bloodSugar') {
    if (value >= 4 && value <= 6.1) return { label: '正常', type: 'success' }
    if (value > 6.1) return { label: '偏高', type: 'warning' }
    return { label: '偏低', type: 'info' }
  }
  if (metric === 'heartRate') {
    if (value >= 60 && value <= 100) return { label: '正常', type: 'success' }
    if (value > 100) return { label: '偏快', type: 'warning' }
    return { label: '偏慢', type: 'info' }
  }
  if (metric === 'weight') {
    if (value > 0) return { label: '正常', type: 'success' }
    return { label: '待评估', type: 'info' }
  }
  if (metric === 'bmi') {
    if (value >= 18.5 && value <= 24) return { label: '正常', type: 'success' }
    if (value > 24) return { label: '偏重', type: 'warning' }
    return { label: '偏瘦', type: 'info' }
  }
  return { label: '待评估', type: 'info' }
}

function getMetricTrendSummary(metric) {
  const values = normalizedRecords.value
    .map((row) => getMetricValue(row, metric))
    .filter((value) => value !== null && value !== undefined)

  if (!values.length) {
    return { current: '-', avg: '-', diff: '-', status: '暂无数据', type: 'info' }
  }

  const current = values[values.length - 1]
  const previous = values[values.length - 2] ?? values[0]
  const avg = values.reduce((sum, item) => sum + item, 0) / values.length
  const diff = current - previous
  const statusInfo = getMetricStatus(metric, current)

  return {
    current,
    avg,
    diff,
    status: statusInfo.label,
    type: statusInfo.type,
  }
}

const normalizedRecords = computed(() => {
  const list = normalizeList(records.value)
  return list.map((row, index) => ({
    ...row,
    id: row.id ?? index,
    recordDate: formatDate(row.recordedTime || row.recordDate || row.date || row.createdTime),
    bloodPressure: getPressureText(row),
    bloodSugar: toNumber(row.bloodSugar),
    heartRate: toNumber(row.heartRate),
    weight: toNumber(row.weight),
    bmi: toNumber(row.bmi),
    summary: row.memo || row.summary || '未填写备注',
  }))
})

const trendSummary = computed(() => getMetricTrendSummary(trendMetric.value))

const trendChartPoints = computed(() => {
  const list = normalizedRecords.value.slice(-6)
  const values = list
    .map((row) => getMetricValue(row, trendMetric.value))
    .filter((item) => item !== null && item !== undefined)

  if (!values.length) return ''

  const min = Math.min(...values)
  const max = Math.max(...values)
  const range = max - min || 1
  const width = 300
  const height = 140

  return values
    .map((value, index) => {
      const x = (index / Math.max(values.length - 1, 1)) * width + 15
      const y = height - ((value - min) / range) * (height - 20) - 10
      return `${x},${y}`
    })
    .join(' ')
})

const memberInfo = computed(() => {
  return members.value.find((item) => String(item.id) === String(selectedUserId.value))
})

const selectedMemberName = computed(() => memberInfo.value?.realName || '所选会员')

async function fetchMembers() {
  try {
    const res = await listMembers({ pageNum: 1, pageSize: 100 })
    const rows = normalizeList(res)
    members.value = rows
    if (rows.length) {
      selectedUserId.value = rows[0].id
      await refreshHealthData(rows[0].id)
    }
  } catch (error) {
    console.warn('会员列表未就绪', error)
  }
}

async function refreshHealthData(userId) {
  if (!userId) return
  try {
    const [recordRes, trendRes] = await Promise.all([
      listHealthRecords(userId),
      getHealthTrend(userId),
    ])
    records.value = normalizeList(recordRes)
    trend.value = normalizeList(trendRes)
  } catch (error) {
    console.warn('健康档案接口未就绪', error)
    records.value = []
    trend.value = []
  }
}

onMounted(() => {
  fetchMembers()
})
</script>

<template>
  <div class="health-page">
    <div class="page-header">
      <h2>健康档案</h2>
      <div class="toolbar">
        <el-select v-model="selectedUserId" placeholder="选择会员" style="width: 240px" @change="refreshHealthData">
          <el-option v-for="item in members" :key="item.id" :label="`${item.realName} (${item.phone})`" :value="item.id" />
        </el-select>
        <el-select v-model="trendMetric" placeholder="趋势指标" style="width: 150px">
          <el-option v-for="item in metricOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </div>
    </div>

    <el-row :gutter="20">
      <el-col :span="16">
        <el-card shadow="never" class="health-card">
          <template #header>
            <div class="card-title-row">
              <span class="card-title">健康记录</span>
              <span class="member-badge">{{ selectedMemberName }}</span>
            </div>
          </template>

          <el-table v-if="normalizedRecords.length" :data="normalizedRecords" stripe>
            <el-table-column prop="recordDate" label="日期" width="120" />
            <el-table-column label="血压" width="120">
              <template #default="scope">
                {{ scope.row.bloodPressure || '-' }}
              </template>
            </el-table-column>
            <el-table-column label="血糖" width="110">
              <template #default="scope">
                {{ scope.row.bloodSugar !== null ? `${scope.row.bloodSugar} mmol/L` : '-' }}
              </template>
            </el-table-column>
            <el-table-column label="心率" width="100">
              <template #default="scope">
                {{ scope.row.heartRate !== null ? `${scope.row.heartRate} 次/分` : '-' }}
              </template>
            </el-table-column>
            <el-table-column label="体重" width="100">
              <template #default="scope">
                {{ scope.row.weight !== null ? `${scope.row.weight} kg` : '-' }}
              </template>
            </el-table-column>
            <el-table-column label="BMI" width="90">
              <template #default="scope">
                {{ scope.row.bmi !== null ? scope.row.bmi : '-' }}
              </template>
            </el-table-column>
            <el-table-column label="备注" min-width="170">
              <template #default="scope">
                {{ scope.row.summary || '未填写备注' }}
              </template>
            </el-table-column>
          </el-table>

          <el-empty v-else description="暂无健康记录" :image-size="80" />
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card shadow="never" class="health-card trend-card">
          <template #header>
            <div class="card-title">近6个月趋势</div>
          </template>

          <div v-if="normalizedRecords.length" class="trend-summary">
            <div class="metric-head">
              <span>{{ getMetricLabel(trendMetric) }}</span>
              <el-tag :type="trendSummary.type">{{ trendSummary.status }}</el-tag>
            </div>

            <div class="hero-value">
              <strong>{{ trendSummary.current !== '-' ? `${trendSummary.current}` : '-' }}</strong>
              <small>{{ trendSummary.current !== '-' ? getMetricLabel(trendMetric) : '暂无数值' }}</small>
            </div>

            <div class="chart-wrap">
              <svg viewBox="0 0 330 150" class="trend-chart" preserveAspectRatio="none">
                <defs>
                  <linearGradient id="trendFill" x1="0" x2="0" y1="0" y2="1">
                    <stop offset="0%" stop-color="#60a5fa" stop-opacity="0.35" />
                    <stop offset="100%" stop-color="#60a5fa" stop-opacity="0.02" />
                  </linearGradient>
                </defs>
                <path d="M 15 135 L 15 20 L 315 20" class="axis" />
                <polyline :points="trendChartPoints" fill="none" stroke="#3b82f6" stroke-width="3" stroke-linecap="round" stroke-linejoin="round" />
              </svg>
            </div>

            <div class="stat-grid">
              <div class="stat-box">
                <span>平均值</span>
                <strong>{{ trendSummary.avg !== '-' ? Number(trendSummary.avg).toFixed(1) : '-' }}</strong>
              </div>
              <div class="stat-box">
                <span>变化</span>
                <strong :class="trendSummary.diff >= 0 ? 'up' : 'down'">
                  {{ trendSummary.diff !== '-' ? `${trendSummary.diff > 0 ? '+' : ''}${Number(trendSummary.diff).toFixed(1)}` : '-' }}
                </strong>
              </div>
            </div>
          </div>

          <div v-else class="empty-state">
            暂无近6个月变化数据
          </div>

          <div v-if="trend.length" class="trend-list">
            <div v-for="item in trend.slice(0, 5)" :key="item.indicator || item.name" class="trend-item">
              <span>{{ item.indicator || getMetricLabel(trendMetric) }}</span>
              <strong>{{ item.average ?? item.value ?? '-' }}</strong>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.health-page {
  min-width: 0;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 18px;
}

.page-header h2 {
  margin: 0;
  font-size: 28px;
  color: #1f2937;
}

.toolbar {
  display: flex;
  gap: 12px;
  align-items: center;
}

.card-title-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.card-title {
  font-weight: 700;
  font-size: 18px;
}

.member-badge {
  color: #475569;
  font-size: 13px;
  padding: 4px 8px;
  border-radius: 999px;
  background: #f1f5f9;
}

.health-card {
  border-radius: 16px;
  overflow: hidden;
}

.trend-card {
  min-height: 520px;
}

.metric-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
  font-weight: 600;
  color: #334155;
}

.hero-value {
  display: flex;
  flex-direction: column;
  margin-bottom: 14px;
}

.hero-value strong {
  font-size: 32px;
  line-height: 1.2;
  color: #0f172a;
}

.hero-value small {
  color: #64748b;
}

.chart-wrap {
  border-radius: 14px;
  background: linear-gradient(180deg, #f8fbff 0%, #eef6ff 100%);
  border: 1px solid #dfeafc;
  padding: 8px;
}

.trend-chart {
  width: 100%;
  height: 160px;
  display: block;
}

.axis {
  fill: none;
  stroke: #dbeafe;
  stroke-width: 1.2;
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
  margin-top: 16px;
}

.stat-box {
  padding: 12px 10px;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  background: #f8fafc;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.stat-box span {
  font-size: 12px;
  color: #64748b;
}

.stat-box strong {
  font-size: 20px;
  color: #0f172a;
}

.stat-box strong.up {
  color: #ef4444;
}

.stat-box strong.down {
  color: #10b981;
}

.empty-state {
  color: #94a3b8;
  text-align: center;
  padding: 28px 0;
  background: #f8fafc;
  border: 1px dashed #dbeafe;
  border-radius: 12px;
}

.trend-list {
  margin-top: 18px;
  display: grid;
  gap: 10px;
}

.trend-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 12px;
  border-radius: 10px;
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  color: #334155;
}
</style>
