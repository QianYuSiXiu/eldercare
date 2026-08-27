<script setup>
import { onMounted, ref } from 'vue'
import { ElCard, ElRow, ElCol, ElTable, ElTableColumn, ElTag } from 'element-plus'
import { getDashboard } from '@/api/dashboard'

const stats = ref({
  memberCount: 0,
  todayNewMembers: 0,
  todayAppointments: 0,
  todayActivityRegistrations: 0,
  pendingAppointments: 0,
})

const recentItems = ref([
  { title: '今日新增会员', value: '15人', status: '新增' },
  { title: '待确认体检预约', value: '8单', status: '待处理' },
  { title: '活动报名人数', value: '42人', status: '活跃' },
])

async function fetchDashboard() {
  try {
    const res = await getDashboard()
    const data = res || {}
    stats.value = {
      memberCount: data.memberCount || 0,
      todayNewMembers: data.todayNewMembers || 0,
      todayAppointments: data.todayAppointments || 0,
      todayActivityRegistrations: data.todayActivityRegistrations || 0,
      pendingAppointments: data.pendingAppointments || 0,
    }
  } catch (error) {
    console.warn('仪表盘接口未就绪，展示演示数据', error)
  }
}

onMounted(() => {
  fetchDashboard()
})
</script>

<template>
  <div class="dashboard-page">
    <div class="page-header">
      <h2>运营概览</h2>
    </div>

    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card shadow="never">
          <div class="stat-label">会员总数</div>
          <div class="stat-value">{{ stats.memberCount }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="never">
          <div class="stat-label">今日新增</div>
          <div class="stat-value">{{ stats.todayNewMembers }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="never">
          <div class="stat-label">今日预约</div>
          <div class="stat-value">{{ stats.todayAppointments }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="never">
          <div class="stat-label">待完成预约</div>
          <div class="stat-value">{{ stats.pendingAppointments }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card shadow="never">
          <template #header>
            <div class="card-title">运营提醒</div>
          </template>
          <el-table :data="recentItems" border style="width: 100%">
            <el-table-column prop="title" label="事项" />
            <el-table-column prop="value" label="数据" width="120" />
            <el-table-column label="状态" width="120">
              <template #default="scope">
                <el-tag :type="scope.row.status === '待处理' ? 'warning' : 'success'">
                  {{ scope.row.status }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card shadow="never">
          <template #header>
            <div class="card-title">今日业务</div>
          </template>
          <div class="mini-panel">
            <div class="mini-item">
              <span>活动报名</span>
              <strong>{{ stats.todayActivityRegistrations }}</strong>
            </div>
            <div class="mini-item">
              <span>体检预约</span>
              <strong>{{ stats.todayAppointments }}</strong>
            </div>
            <div class="mini-item">
              <span>待处理会员</span>
              <strong>{{ stats.pendingAppointments }}</strong>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.page-header {
  margin-bottom: 18px;
}

.page-header h2 {
  margin: 0;
  font-size: 28px;
}

.stats-row {
  margin-top: 8px;
}

.stat-label {
  color: #6b7280;
  font-size: 14px;
  margin-bottom: 10px;
}

.stat-value {
  font-size: 32px;
  font-weight: 700;
  color: #1f2937;
}

.card-title {
  font-weight: 700;
}

.mini-panel {
  display: grid;
  grid-template-columns: repeat(1, minmax(0, 1fr));
  gap: 16px;
}

.mini-item {
  display: flex;
  justify-content: space-between;
  padding: 18px 16px;
  border-radius: 12px;
  background: #f8fafc;
  font-size: 15px;
}

.mini-item strong {
  font-size: 22px;
  color: #0f172a;
}
</style>
