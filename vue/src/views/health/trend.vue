<script setup>
import { onBeforeUnmount, onMounted, ref } from 'vue'
import * as echarts from 'echarts'
import { getHealthTrend } from '@/api/health'

const chartRef = ref(null)
const trendData = ref([])
let chartInstance = null

function mapName(name) {
  const map = {
    systolic: '收缩压',
    diastolic: '舒张压',
    bloodSugar: '血糖',
    heartRate: '心率',
    weight: '体重',
  }
  return map[name] || name
}

function renderChart() {
  if (!chartRef.value) return

  chartInstance = echarts.init(chartRef.value)
  chartInstance.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['平均值', '最高值', '最低值'] },
    xAxis: {
      type: 'category',
      data: trendData.value.map((item) => mapName(item.indicator)),
      axisLabel: { fontSize: 11 },
    },
    yAxis: { type: 'value' },
    series: [
      { name: '平均值', type: 'bar', data: trendData.value.map((item) => Number(item.average || 0)), itemStyle: { color: '#4a8bff' } },
      { name: '最高值', type: 'line', data: trendData.value.map((item) => Number(item.max || 0)), lineStyle: { color: '#ffb347' } },
      { name: '最低值', type: 'line', data: trendData.value.map((item) => Number(item.min || 0)), lineStyle: { color: '#6dc6a1' } },
    ],
  })
}

onMounted(async () => {
  try {
    const result = await getHealthTrend()
    trendData.value = Array.isArray(result) ? result : []
    renderChart()
  } catch (error) {
    console.error(error)
  }
})

onBeforeUnmount(() => {
  if (chartInstance) {
    chartInstance.dispose()
  }
})
</script>

<template>
  <div class="page-container">
    <div class="page-header">
      <h2>近 6 个月趋势</h2>
    </div>

    <div class="chart-wrap">
      <div ref="chartRef" style="width: 100%; height: 300px"></div>
      <div class="legend-row">
        <span class="legend-item"><i class="legend-swatch" style="background: #4a8bff"></i> 平均值</span>
        <span class="legend-item"><i class="legend-swatch" style="background: #ffb347"></i> 最高值</span>
        <span class="legend-item"><i class="legend-swatch" style="background: #6dc6a1"></i> 最低值</span>
      </div>
    </div>
  </div>
</template>
