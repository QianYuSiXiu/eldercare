<script setup>
import { computed, onMounted, ref } from 'vue'
import {
  ElButton,
  ElCard,
  ElCol,
  ElForm,
  ElFormItem,
  ElInput,
  ElMessage,
  ElMessageBox,
  ElOption,
  ElRow,
  ElSelect,
  ElTable,
  ElTableColumn,
  ElTag,
} from 'element-plus'
import {
  adminCreateActivity,
  adminDeleteActivity,
  adminListActivities,
  adminListRegistrations,
  adminUpdateActivity,
} from '@/api/activity'

const activeTab = ref('overview')
const activities = ref([])
const registrations = ref([])
const selectedActivity = ref(null)
const form = ref({
  title: '',
  description: '',
  location: '',
  startTime: '',
  endTime: '',
  maxParticipants: 50,
  status: 'DRAFT',
})
const editingId = ref(null)

const activityTotal = computed(() => activities.value.length)
const openActivities = computed(() => activities.value.filter((item) => String(item.status || '').toUpperCase() === 'OPEN').length)
const closedActivities = computed(() => activities.value.filter((item) => String(item.status || '').toUpperCase() !== 'OPEN').length)
const recentActivities = computed(() => activities.value.slice(0, 4))

function normalizeList(resp) {
  return Array.isArray(resp) ? resp : resp?.list || resp?.records || []
}

function switchTab(tab) {
  activeTab.value = tab
}

function openCreateActivity() {
  resetForm()
  switchTab('manage')
}

async function fetchActivities() {
  try {
    const res = await adminListActivities()
    const rows = normalizeList(res)
    activities.value = rows
    if (rows.length && !selectedActivity.value) {
      await selectActivity(rows[0])
    }
  } catch (error) {
    console.warn('活动列表接口未就绪', error)
    activities.value = []
  }
}

async function selectActivity(row) {
  selectedActivity.value = row
  switchTab('detail')
  try {
    const res = await adminListRegistrations(row.id)
    registrations.value = normalizeList(res)
  } catch (error) {
    console.warn('活动报名列表接口未就绪', error)
    registrations.value = []
  }
}

function resetForm() {
  editingId.value = null
  form.value = {
    title: '',
    description: '',
    location: '',
    startTime: '',
    endTime: '',
    maxParticipants: 50,
    status: 'DRAFT',
  }
}

async function saveActivity() {
  try {
    if (editingId.value) {
      await adminUpdateActivity(editingId.value, form.value)
      ElMessage.success('活动已更新')
    } else {
      await adminCreateActivity(form.value)
      ElMessage.success('活动已创建')
    }
    resetForm()
    await fetchActivities()
    switchTab('list')
  } catch (error) {
    console.warn('活动保存失败', error)
    ElMessage.error('活动保存失败')
  }
}

async function editActivity(row) {
  editingId.value = row.id
  form.value = {
    title: row.title || '',
    description: row.description || '',
    location: row.location || '',
    startTime: row.startTime || '',
    endTime: row.endTime || '',
    maxParticipants: row.maxParticipants || 50,
    status: row.status || 'DRAFT',
  }
  switchTab('manage')
}

async function deleteActivityRow(row) {
  try {
    await ElMessageBox.confirm(`确认删除活动「${row.title}」吗？`, '删除确认', { confirmButtonText: '删除', cancelButtonText: '取消', type: 'warning' })
    await adminDeleteActivity(row.id)
    ElMessage.success('活动已删除')
    if (selectedActivity.value?.id === row.id) {
      selectedActivity.value = null
      registrations.value = []
    }
    await fetchActivities()
  } catch (error) {
    if (error && error !== 'cancel') {
      console.warn('删除失败', error)
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  fetchActivities()
})
</script>

<template>
  <div class="activity-page">
    <div class="page-header">
      <div>
        <p class="eyebrow">社区运营</p>
        <h2>活动管理</h2>
      </div>
      <div class="header-actions">
        <el-button type="primary" @click="openCreateActivity">新增活动</el-button>
      </div>
    </div>

    <div class="top-tabs">
      <button class="tab-button" :class="{ active: activeTab === 'overview' }" @click="switchTab('overview')">概览</button>
      <button class="tab-button" :class="{ active: activeTab === 'list' }" @click="switchTab('list')">活动列表</button>
      <button class="tab-button" :class="{ active: activeTab === 'manage' }" @click="switchTab('manage')">活动维护</button>
    </div>

    <div v-if="activeTab === 'overview'" class="tab-panel">
      <div class="stats-grid">
        <div class="stat-card blue">
          <span>活动总数</span>
          <strong>{{ activityTotal }}</strong>
          <small>已维护活动</small>
        </div>
        <div class="stat-card green">
          <span>开放中</span>
          <strong>{{ openActivities }}</strong>
          <small>可报名</small>
        </div>
        <div class="stat-card purple">
          <span>待处理</span>
          <strong>{{ closedActivities }}</strong>
          <small>草稿/关闭</small>
        </div>
      </div>

      <el-row :gutter="20">
        <el-col :span="16">
          <el-card shadow="never" class="panel-card">
            <template #header>
              <div class="card-title-row">
                <span class="card-title">近期活动</span>
              </div>
            </template>
            <el-table :data="recentActivities" stripe>
              <el-table-column prop="title" label="活动主题" min-width="180" />
              <el-table-column prop="location" label="地点" width="150" />
              <el-table-column prop="status" label="状态" width="120">
                <template #default="scope">
                  <el-tag :type="scope.row.status === 'OPEN' ? 'success' : 'warning'">{{ scope.row.status || 'DRAFT' }}</el-tag>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card shadow="never" class="panel-card">
            <template #header>
              <div class="card-title-row">
                <span class="card-title">运营提示</span>
              </div>
            </template>
            <div class="mini-list">
              <div class="mini-item"><span>报名人数</span><strong>{{ registrations.length }}</strong></div>
              <div class="mini-item"><span>新增活动</span><strong>{{ activityTotal }}</strong></div>
              <div class="mini-item"><span>待审核</span><strong>{{ closedActivities }}</strong></div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <div v-else-if="activeTab === 'list'" class="tab-panel">
      <el-card shadow="never" class="panel-card">
        <template #header>
          <div class="card-title-row">
            <span class="card-title">活动列表</span>
            <el-button type="primary" size="small" @click="openCreateActivity">新增活动</el-button>
          </div>
        </template>
        <el-table :data="activities" stripe>
          <el-table-column prop="title" label="活动主题" min-width="180" />
          <el-table-column prop="location" label="地点" width="160" />
          <el-table-column prop="status" label="状态" width="120">
            <template #default="scope">
              <el-tag :type="scope.row.status === 'OPEN' ? 'success' : 'warning'">{{ scope.row.status || 'DRAFT' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="maxParticipants" label="上限" width="100" />
          <el-table-column label="操作" width="220" fixed="right">
            <template #default="scope">
              <el-button size="small" @click="selectActivity(scope.row)">报名</el-button>
              <el-button size="small" type="primary" @click="editActivity(scope.row)">编辑</el-button>
              <el-button size="small" type="danger" @click="deleteActivityRow(scope.row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>

    <div v-else-if="activeTab === 'manage'" class="tab-panel">
      <el-card shadow="never" class="panel-card">
        <template #header>
          <div class="card-title-row">
            <span class="card-title">{{ editingId ? '编辑活动' : '新增活动' }}</span>
          </div>
        </template>
        <el-form :model="form" label-position="top">
          <el-form-item label="活动主题">
            <el-input v-model="form.title" />
          </el-form-item>
          <el-form-item label="活动地点">
            <el-input v-model="form.location" />
          </el-form-item>
          <el-form-item label="活动描述">
            <el-input v-model="form.description" type="textarea" :rows="3" />
          </el-form-item>
          <el-row :gutter="12">
            <el-col :span="12">
              <el-form-item label="开始时间">
                <el-input v-model="form.startTime" placeholder="2026-08-10 09:00:00" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="结束时间">
                <el-input v-model="form.endTime" placeholder="2026-08-10 12:00:00" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="12">
            <el-col :span="12">
              <el-form-item label="人数上限">
                <el-input v-model.number="form.maxParticipants" type="number" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="状态">
                <el-select v-model="form.status" style="width: 100%">
                  <el-option label="草稿" value="DRAFT" />
                  <el-option label="开放" value="OPEN" />
                  <el-option label="关闭" value="CLOSED" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item>
            <el-button type="primary" @click="saveActivity">保存</el-button>
            <el-button @click="resetForm">重置</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>

    <div v-else-if="activeTab === 'detail' && selectedActivity" class="tab-panel">
      <el-card shadow="never" class="detail-card">
        <template #header>
          <div class="card-title-row">
            <span class="card-title">{{ selectedActivity.title }} · 报名名单</span>
          </div>
        </template>
        <el-table :data="registrations" stripe>
          <el-table-column prop="userId" label="用户ID" width="110" />
          <el-table-column prop="realName" label="姓名" width="140" />
          <el-table-column prop="phone" label="手机号" width="180" />
          <el-table-column prop="status" label="状态" width="130">
            <template #default="scope">
              <el-tag :type="scope.row.status === 'APPROVED' ? 'success' : 'warning'">{{ scope.row.status || 'PENDING' }}</el-tag>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>
  </div>
</template>

<style scoped>
.activity-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.eyebrow {
  margin: 0 0 8px;
  font-size: 12px;
  color: #7a8aa6;
  letter-spacing: 0.12em;
  text-transform: uppercase;
}

.page-header h2 {
  margin: 0;
  font-size: 30px;
  color: #1f2d3d;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.top-tabs {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
}

.tab-button {
  border: 1px solid #e5e7eb;
  background: linear-gradient(135deg, #ffffff, #f8fafc);
  color: #475569;
  border-radius: 16px;
  height: 58px;
  font-size: 16px;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.2s ease;
}

.tab-button.active {
  background: linear-gradient(135deg, #2563eb, #3b82f6);
  color: white;
  border-color: transparent;
  box-shadow: 0 12px 24px rgba(59, 130, 246, 0.22);
}

.tab-panel {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
}

.stat-card {
  border: none;
  border-radius: 18px;
  padding: 18px 20px;
  min-height: 120px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  color: white;
  box-shadow: 0 10px 25px rgba(15, 23, 42, 0.08);
}

.stat-card.blue { background: linear-gradient(135deg, #3b82f6, #2563eb); }
.stat-card.green { background: linear-gradient(135deg, #34d399, #10b981); }
.stat-card.purple { background: linear-gradient(135deg, #8b5cf6, #7c3aed); }

.stat-card span {
  font-size: 13px;
  opacity: 0.9;
}

.stat-card strong {
  margin-top: 14px;
  font-size: 32px;
  line-height: 1;
}

.stat-card small {
  margin-top: 8px;
  opacity: 0.9;
}

.panel-card,
.detail-card {
  border-radius: 16px;
}

.card-title-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.card-title {
  font-weight: 700;
  font-size: 18px;
  color: #1f2d3d;
}

.mini-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.mini-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  padding: 14px 16px;
}

.mini-item span {
  color: #64748b;
}

.mini-item strong {
  font-size: 22px;
  color: #0f172a;
}
</style>
