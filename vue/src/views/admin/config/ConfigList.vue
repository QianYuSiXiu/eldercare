<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import {
  ElButton,
  ElCard,
  ElCol,
  ElForm,
  ElFormItem,
  ElInput,
  ElMessage,
  ElOption,
  ElRow,
  ElSelect,
  ElTabPane,
  ElTable,
  ElTableColumn,
  ElTabs,
  ElTag
} from 'element-plus'
import {
  createSysDict,
  deleteSysDict,
  listConfigs,
  listSysDicts,
  updateConfig,
  updateSysDict
} from '@/api/config'

const activeTab = ref('config')
const configs = ref([])
const loading = ref(false)
const editingKey = ref('')
const draftValue = ref('')
const keyword = ref('')

const dictTypeOptions = [
  { value: 'exam_project', label: '检查项目' },
  { value: 'exam_time_slot', label: '时间段' }
]
const dictType = ref('exam_project')
const dictItems = ref([])
const dictLoading = ref(false)
const editingDictId = ref(null)
const dictForm = ref({
  dictType: 'exam_project',
  dictCode: '',
  dictName: '',
  dictValue: '',
  status: 1,
  sortNo: 0,
  remark: ''
})

const filteredConfigs = computed(() => {
  if (!keyword.value) return configs.value
  const text = keyword.value.trim().toLowerCase()
  return configs.value.filter((row) => {
    const configKey = String(row.configKey || '').toLowerCase()
    const description = String(row.description || '').toLowerCase()
    return configKey.includes(text) || description.includes(text)
  })
})

const dictTitle = computed(() => {
  const item = dictTypeOptions.find((option) => option.value === dictType.value)
  return item ? item.label : '数据字典'
})

const summaryCards = computed(() => [
  {
    title: '系统总配置',
    value: configs.value.length,
    type: 'primary',
    note: '已维护参数'
  },
  {
    title: '运营规则',
    value: configs.value.filter((row) => /bonus|score|expire|token/i.test(String(row.configKey || ''))).length,
    type: 'success',
    note: '积分/时效'
  },
  {
    title: '数据字典',
    value: dictTypeOptions.length,
    type: 'warning',
    note: '检查项目/时间段'
  },
  {
    title: '当前状态',
    value: '正常',
    type: 'info',
    note: '后台已接入'
  }
])

function normalizeList(resp) {
  return Array.isArray(resp) ? resp : resp?.list || resp?.records || []
}

function resetDictForm() {
  editingDictId.value = null
  dictForm.value = {
    dictType: dictType.value,
    dictCode: '',
    dictName: '',
    dictValue: '',
    status: 1,
    sortNo: 0,
    remark: ''
  }
}

async function fetchConfigs() {
  loading.value = true
  try {
    const res = await listConfigs()
    configs.value = normalizeList(res)
  } catch (error) {
    console.warn('配置列表接口未就绪', error)
    configs.value = []
  } finally {
    loading.value = false
  }
}

async function fetchDicts() {
  dictLoading.value = true
  try {
    const res = await listSysDicts(dictType.value)
    dictItems.value = normalizeList(res)
  } catch (error) {
    console.warn('字典列表接口未就绪', error)
    dictItems.value = []
  } finally {
    dictLoading.value = false
  }
}

async function startEdit(row) {
  editingKey.value = row.configKey
  draftValue.value = row.configValue
}

async function saveConfig(row) {
  try {
    await updateConfig(row.configKey, { configValue: draftValue.value })
    editingKey.value = ''
    draftValue.value = ''
    ElMessage.success('配置已保存')
    await fetchConfigs()
  } catch (error) {
    console.warn('配置保存失败', error)
    ElMessage.error('配置保存失败')
  }
}

function startDictEdit(row) {
  editingDictId.value = row.id
  dictForm.value = {
    dictType: row.dictType,
    dictCode: row.dictCode,
    dictName: row.dictName,
    dictValue: row.dictValue || '',
    status: row.status ?? 1,
    sortNo: row.sortNo ?? 0,
    remark: row.remark || ''
  }
}

async function saveDictForm() {
  try {
    const payload = {
      ...dictForm.value,
      dictType: dictType.value,
      status: Number(dictForm.value.status),
      sortNo: Number(dictForm.value.sortNo || 0)
    }

    if (editingDictId.value) {
      await updateSysDict(editingDictId.value, payload)
      ElMessage.success('字典项已更新')
    } else {
      await createSysDict(payload)
      ElMessage.success('字典项已新增')
    }

    resetDictForm()
    await fetchDicts()
  } catch (error) {
    console.warn('字典保存失败', error)
    ElMessage.error('字典保存失败')
  }
}

async function deleteDict(row) {
  const confirmed = window.confirm(`确认删除“${row.dictName}”吗？`)
  if (!confirmed) return

  try {
    await deleteSysDict(row.id)
    ElMessage.success('字典项已删除')
    if (editingDictId.value === row.id) {
      resetDictForm()
    }
    await fetchDicts()
  } catch (error) {
    console.warn('字典删除失败', error)
    ElMessage.error('字典删除失败')
  }
}

watch(dictType, () => {
  dictForm.value.dictType = dictType.value
  resetDictForm()
  fetchDicts()
})

onMounted(() => {
  fetchConfigs()
  fetchDicts()
})
</script>

<template>
  <div class="page-shell">
    <div class="page-header">
      <div>
        <p class="eyebrow">系统管理</p>
        <h2>系统配置</h2>
      </div>
      <div class="header-actions">
        <el-button type="primary" plain @click="activeTab = 'dict'">数据字典</el-button>
      </div>
    </div>

    <el-row :gutter="16" class="summary-row">
      <el-col v-for="card in summaryCards" :key="card.title" :span="6">
        <el-card shadow="never" class="summary-card">
          <div class="summary-top">
            <span class="summary-label">{{ card.title }}</span>
            <el-tag :type="card.type" effect="light" size="small">{{ card.note }}</el-tag>
          </div>
          <div class="summary-value">{{ card.value }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-tabs v-model="activeTab" class="config-tabs">
      <el-tab-pane label="系统参数" name="config">
        <el-card shadow="never" class="settings-card">
          <div class="card-header">
            <div>
              <h3>运营参数</h3>
              <span>系统关键设置与规则配置</span>
            </div>
            <el-input
              v-model="keyword"
              placeholder="搜索配置项/说明"
              clearable
              style="width: 260px"
              @input="fetchConfigs"
            />
          </div>

          <el-table :data="filteredConfigs" v-loading="loading" stripe class="config-table">
            <el-table-column prop="configKey" label="配置键" width="220" />
            <el-table-column prop="description" label="说明" min-width="260" />
            <el-table-column label="配置值" width="320">
              <template #default="scope">
                <template v-if="editingKey === scope.row.configKey">
                  <el-input v-model="draftValue" />
                </template>
                <template v-else>
                  <span class="value-text">{{ scope.row.configValue }}</span>
                </template>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="190" fixed="right">
              <template #default="scope">
                <el-button v-if="editingKey !== scope.row.configKey" size="small" @click="startEdit(scope.row)">编辑</el-button>
                <el-button v-else size="small" type="primary" @click="saveConfig(scope.row)">保存</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="数据字典" name="dict">
        <el-row :gutter="16">
          <el-col :span="9">
            <el-card shadow="never" class="dict-form-card">
              <div class="dict-card-header">
                <h3>{{ editingDictId ? '编辑' : '新增' }}{{ dictTitle }}</h3>
              </div>

              <el-form label-position="top" class="dict-form">
                <el-form-item label="字典类型">
                  <el-select v-model="dictType" style="width: 100%">
                    <el-option
                      v-for="item in dictTypeOptions"
                      :key="item.value"
                      :label="item.label"
                      :value="item.value"
                    />
                  </el-select>
                </el-form-item>

                <el-form-item label="编码">
                  <el-input v-model="dictForm.dictCode" placeholder="例如 blood_test / morning" />
                </el-form-item>

                <el-form-item label="名称">
                  <el-input v-model="dictForm.dictName" placeholder="例如 血常规 / 上午" />
                </el-form-item>

                <el-form-item label="值">
                  <el-input v-model="dictForm.dictValue" placeholder="例如 blood_test / 08:00-11:30" />
                </el-form-item>

                <el-row :gutter="12">
                  <el-col :span="12">
                    <el-form-item label="排序">
                      <el-input v-model.number="dictForm.sortNo" placeholder="0" />
                    </el-form-item>
                  </el-col>
                  <el-col :span="12">
                    <el-form-item label="状态">
                      <el-select v-model.number="dictForm.status" style="width: 100%">
                        <el-option :value="1" label="启用" />
                        <el-option :value="0" label="停用" />
                      </el-select>
                    </el-form-item>
                  </el-col>
                </el-row>

                <el-form-item label="备注">
                  <el-input v-model="dictForm.remark" type="textarea" :rows="3" placeholder="可选说明" />
                </el-form-item>

                <el-form-item>
                  <el-button type="primary" @click="saveDictForm">{{ editingDictId ? '保存' : '新增' }}</el-button>
                  <el-button v-if="editingDictId" @click="resetDictForm">取消</el-button>
                </el-form-item>
              </el-form>
            </el-card>
          </el-col>

          <el-col :span="15">
            <el-card shadow="never" class="dict-table-card">
              <div class="card-header">
                <div>
                  <h3>{{ dictTitle }}列表</h3>
                  <span>用于体检套餐和预约时段的标准化配置</span>
                </div>
              </div>

              <el-table :data="dictItems" v-loading="dictLoading" stripe class="config-table">
                <el-table-column prop="dictCode" label="编码" width="180" />
                <el-table-column prop="dictName" label="名称" min-width="160" />
                <el-table-column prop="dictValue" label="值" min-width="180" />
                <el-table-column label="状态" width="100">
                  <template #default="scope">
                    <el-tag :type="scope.row.status === 1 ? 'success' : 'info'">
                      {{ scope.row.status === 1 ? '启用' : '停用' }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="180" fixed="right">
                  <template #default="scope">
                    <el-button size="small" @click="startDictEdit(scope.row)">编辑</el-button>
                    <el-button size="small" type="danger" plain @click="deleteDict(scope.row)">删除</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </el-card>
          </el-col>
        </el-row>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<style scoped>
.page-shell {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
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

.summary-row {
  margin-top: 8px;
}

.summary-card {
  border-radius: 16px;
  background: linear-gradient(135deg, #f5f8ff 0%, #ffffff 100%);
}

.summary-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}

.summary-label {
  font-size: 13px;
  color: #586579;
}

.summary-value {
  margin-top: 18px;
  font-size: 30px;
  font-weight: 700;
  color: #1f2d3d;
}

.settings-card,
.dict-form-card,
.dict-table-card {
  border-radius: 16px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 18px;
}

.card-header h3,
.dict-card-header h3 {
  margin: 0;
  font-size: 20px;
  color: #1f2d3d;
}

.card-header span {
  color: #7a8aa6;
  font-size: 13px;
}

.config-table {
  margin-top: 8px;
}

.value-text {
  display: inline-block;
  max-width: 100%;
  word-break: break-word;
  color: #2c3e50;
}

.dict-form {
  margin-top: 16px;
}

.config-tabs {
  margin-top: 12px;
}
</style>
