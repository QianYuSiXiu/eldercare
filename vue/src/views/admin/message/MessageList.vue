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
  batchSendMessage,
  deleteMessage,
  listMessages,
  sendMessage,
  updateMessage,
} from '@/api/message'

const activeTab = ref('overview')
const messages = ref([])
const searchKeyword = ref('')
const form = ref({ userId: null, title: '', content: '', type: 'SYSTEM' })
const batchUserIds = ref('')
const batchMode = ref(false)
const editingMessageId = ref(null)

const totalMessages = computed(() => messages.value.length)
const systemMessages = computed(() => messages.value.filter((item) => String(item.type || '').toUpperCase() === 'SYSTEM').length)
const noticeMessages = computed(() => messages.value.filter((item) => String(item.type || '').toUpperCase() === 'NOTICE').length)
const alertMessages = computed(() => messages.value.filter((item) => String(item.type || '').toUpperCase() === 'ALERT').length)
const filteredMessages = computed(() => {
  if (!searchKeyword.value) return messages.value
  const keyword = searchKeyword.value.trim().toLowerCase()
  return messages.value.filter((item) => {
    return (item.title || '').toLowerCase().includes(keyword) || (item.content || '').toLowerCase().includes(keyword)
  })
})

function normalizeList(resp) {
  return Array.isArray(resp) ? resp : resp?.list || resp?.records || []
}

function switchTab(tab) {
  activeTab.value = tab
}

function resetForm() {
  editingMessageId.value = null
  form.value = { userId: null, title: '', content: '', type: 'SYSTEM' }
  batchUserIds.value = ''
  batchMode.value = false
}

async function fetchMessages() {
  try {
    const res = await listMessages({ pageNum: 1, pageSize: 50 })
    messages.value = normalizeList(res)
  } catch (error) {
    console.warn('消息列表接口未就绪', error)
    messages.value = []
  }
}

async function handleSave() {
  const payload = {
    userId: Number(form.value.userId),
    title: form.value.title,
    content: form.value.content,
    type: form.value.type,
  }

  if ((!payload.userId && !batchMode.value) || !payload.title || !payload.content) {
    ElMessage.warning('请填写完整的接收人、标题和内容')
    return
  }

  try {
    if (editingMessageId.value) {
      await updateMessage(editingMessageId.value, payload)
      ElMessage.success('消息已更新')
    } else if (batchMode.value) {
      const ids = batchUserIds.value.split(',').map((v) => Number(v.trim())).filter(Boolean)
      if (!ids.length) {
        ElMessage.warning('批量发送时请填写有效用户ID')
        return
      }
      await batchSendMessage({ userIds: ids, title: payload.title, content: payload.content, type: payload.type })
      ElMessage.success('消息已批量发送')
      batchUserIds.value = ''
    } else {
      await sendMessage(payload)
      ElMessage.success('消息已发送')
    }
    resetForm()
    await fetchMessages()
    switchTab('list')
  } catch (error) {
    console.warn('消息保存失败', error)
    ElMessage.error('消息保存失败')
  }
}

async function handleEdit(row) {
  editingMessageId.value = row.id
  form.value = {
    userId: row.userId ?? row.receiverId ?? null,
    title: row.title || '',
    content: row.content || '',
    type: row.type || 'SYSTEM',
  }
  batchMode.value = false
  switchTab('send')
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确认删除消息「${row.title}」吗？`, '删除确认', { confirmButtonText: '删除', cancelButtonText: '取消', type: 'warning' })
    await deleteMessage(row.id)
    ElMessage.success('消息已删除')
    await fetchMessages()
  } catch (error) {
    if (error && error !== 'cancel') {
      console.warn('删除失败', error)
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  fetchMessages()
})
</script>

<template>
  <div class="message-page">
    <div class="page-header">
      <div>
        <p class="eyebrow">运营通知</p>
        <h2>消息管理</h2>
      </div>
      <div class="header-actions">
        <el-button type="primary" @click="() => { resetForm(); switchTab('send') }">新增消息</el-button>
      </div>
    </div>

    <div class="top-tabs">
      <button class="tab-button" :class="{ active: activeTab === 'overview' }" @click="switchTab('overview')">概览</button>
      <button class="tab-button" :class="{ active: activeTab === 'send' }" @click="switchTab('send')">新增/编辑</button>
      <button class="tab-button" :class="{ active: activeTab === 'list' }" @click="switchTab('list')">消息列表</button>
    </div>

    <div v-if="activeTab === 'overview'" class="tab-panel">
      <div class="stats-grid">
        <div class="stat-card blue">
          <span>总消息</span>
          <strong>{{ totalMessages }}</strong>
          <small>已生成记录</small>
        </div>
        <div class="stat-card green">
          <span>系统消息</span>
          <strong>{{ systemMessages }}</strong>
          <small>后台通知</small>
        </div>
        <div class="stat-card orange">
          <span>公告 & 提醒</span>
          <strong>{{ noticeMessages + alertMessages }}</strong>
          <small>运营提醒</small>
        </div>
      </div>

      <el-row :gutter="20">
        <el-col :span="16">
          <el-card shadow="never" class="panel-card">
            <template #header>
              <div class="card-title-row">
                <span class="card-title">消息概况</span>
              </div>
            </template>
            <div class="mini-list">
              <div class="mini-item"><span>系统通知</span><strong>{{ systemMessages }}</strong></div>
              <div class="mini-item"><span>公告</span><strong>{{ noticeMessages }}</strong></div>
              <div class="mini-item"><span>提醒</span><strong>{{ alertMessages }}</strong></div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card shadow="never" class="panel-card">
            <template #header>
              <div class="card-title-row">
                <span class="card-title">操作快捷</span>
              </div>
            </template>
            <div class="shortcut-list">
              <el-button class="full-btn" type="primary" @click="switchTab('send')">发送消息</el-button>
              <el-button class="full-btn" @click="switchTab('list')">查看列表</el-button>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <div v-else-if="activeTab === 'send'" class="tab-panel">
      <el-card shadow="never" class="panel-card">
        <template #header>
          <div class="card-title-row">
            <span class="card-title">{{ editingMessageId ? '编辑消息' : '新增消息' }}</span>
          </div>
        </template>
        <el-form :model="form" label-position="top">
          <el-form-item label="发送模式">
            <el-select v-model="batchMode" style="width: 100%">
              <el-option :value="false" label="单用户" />
              <el-option :value="true" label="批量用户" />
            </el-select>
          </el-form-item>
          <el-form-item v-if="!batchMode" label="接收用户ID">
            <el-input v-model.number="form.userId" type="number" />
          </el-form-item>
          <el-form-item v-else label="接收用户ID（多个用英文逗号分隔）">
            <el-input v-model="batchUserIds" placeholder="101,102,103" />
          </el-form-item>
          <el-form-item label="消息类型">
            <el-select v-model="form.type" style="width: 100%;">
              <el-option label="SYSTEM" value="SYSTEM" />
              <el-option label="NOTICE" value="NOTICE" />
              <el-option label="ALERT" value="ALERT" />
            </el-select>
          </el-form-item>
          <el-form-item label="标题">
            <el-input v-model="form.title" />
          </el-form-item>
          <el-form-item label="内容">
            <el-input v-model="form.content" type="textarea" :rows="5" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSave">
              {{ editingMessageId ? '保存修改' : (batchMode ? '批量发送' : '发送消息') }}
            </el-button>
            <el-button @click="resetForm">重置</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>

    <div v-else-if="activeTab === 'list'" class="tab-panel">
      <el-card shadow="never" class="panel-card">
        <template #header>
          <div class="card-title-row">
            <span class="card-title">消息列表</span>
            <div class="table-tools">
              <el-input v-model="searchKeyword" size="small" placeholder="搜索标题或内容" style="width: 220px" clearable />
              <el-button type="primary" size="small" @click="switchTab('send')">新增消息</el-button>
            </div>
          </div>
        </template>
        <el-table :data="filteredMessages" stripe>
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="title" label="标题" width="180" />
          <el-table-column prop="type" label="类型" width="120">
            <template #default="scope">
              <el-tag :type="scope.row.type === 'ALERT' ? 'danger' : scope.row.type === 'NOTICE' ? 'warning' : 'success'">
                {{ scope.row.type || 'SYSTEM' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="content" label="内容" min-width="220" />
          <el-table-column prop="createTime" label="时间" width="170" />
          <el-table-column label="操作" width="180" fixed="right">
            <template #default="scope">
              <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
              <el-button size="small" type="danger" plain @click="handleDelete(scope.row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>
  </div>
</template>

<style scoped>
.message-page {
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
.stat-card.orange { background: linear-gradient(135deg, #f59e0b, #f97316); }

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

.panel-card {
  border-radius: 16px;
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
  color: #1f2d3d;
}

.table-tools {
  display: flex;
  align-items: center;
  gap: 12px;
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

.shortcut-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.full-btn {
  width: 100%;
}
</style>
