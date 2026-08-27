<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import {
  ElButton,
  ElCard,
  ElCol,
  ElDialog,
  ElForm,
  ElFormItem,
  ElInput,
  ElMessage,
  ElMessageBox,
  ElOption,
  ElPagination,
  ElRow,
  ElSelect,
  ElTable,
  ElTableColumn,
  ElTag,
} from 'element-plus'
import {
  adminListAppointmentSlots,
  batchCreateAppointmentSlots,
  cancelAppointment,
  confirmAppointment,
  createAppointmentPackage,
  deleteAppointmentPackage,
  deleteAppointmentSlot,
  listAppointmentPackages,
  listAppointments,
  updateAppointmentPackage,
  uploadAppointmentReport,
} from '@/api/appointment'
import { listSysDicts } from '@/api/config'

const packages = ref([])
const selectedPackageId = ref('')
const slots = ref([])
const slotDate = ref(new Date().toISOString().slice(0, 10))
const appointments = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const statusFilter = ref('')
const packageDialogVisible = ref(false)
const packageForm = ref({
  name: '',
  description: '',
  coverUrl: '',
  price: 0,
  suitablePeople: '',
  items: '',
  status: 'ACTIVE',
})
const slotForm = ref({ capacity: 10 })
const slotTimeText = ref('09:00-10:00,10:00-11:00')
const editingPackageId = ref(null)
const projectOptions = ref([])
const timeSlotOptions = ref([])
const selectedProjectCodes = ref([])
const selectedTimeSlotCodes = ref([])

const pendingCount = computed(() => appointments.value.filter((it) => String(it.status || '').toUpperCase() === 'PENDING').length)
const confirmedCount = computed(() => appointments.value.filter((it) => String(it.status || '').toUpperCase() === 'CONFIRMED').length)
const packageCount = computed(() => packages.value.length)
const projectNameMap = computed(() => Object.fromEntries(projectOptions.value.map((item) => [item.dictCode, item.dictName || item.dictValue || item.dictCode])))
const timeSlotMap = computed(() => Object.fromEntries(timeSlotOptions.value.map((item) => [item.dictCode, item.dictValue || item.dictName || item.dictCode])))

function normalizeList(resp) {
  if (Array.isArray(resp)) return resp
  if (Array.isArray(resp?.list)) return resp.list
  if (Array.isArray(resp?.records)) return resp.records
  if (Array.isArray(resp?.data)) return resp.data
  return []
}

function parseProjectCodesFromText(text) {
  if (!text) return []
  const list = String(text).split(/[，,;；]/).map((item) => item.trim()).filter(Boolean)
  const result = []
  for (const item of list) {
    const found = projectOptions.value.find((option) => {
      const matchText = [option.dictName, option.dictCode, option.dictValue].filter(Boolean).map(String)
      return matchText.includes(item)
    })
    if (found) result.push(found.dictCode)
    else result.push(item)
  }
  return [...new Set(result)]
}

function syncProjectSelectionFromText() {
  selectedProjectCodes.value = parseProjectCodesFromText(packageForm.value.items)
}

function syncSlotSelectionFromText() {
  if (!slotTimeText.value) {
    selectedTimeSlotCodes.value = []
    return
  }
  const currentValues = slotTimeText.value.split(',').map((item) => item.trim()).filter(Boolean)
  selectedTimeSlotCodes.value = timeSlotOptions.value
    .filter((option) => currentValues.includes(option.dictValue || option.dictName || option.dictCode))
    .map((option) => option.dictCode)
}

async function fetchDictOptions() {
  try {
    const [projectRes, slotRes] = await Promise.all([
      listSysDicts('exam_project'),
      listSysDicts('exam_time_slot'),
    ])
    projectOptions.value = normalizeList(projectRes).filter((item) => Number(item.status ?? 1) === 1)
    timeSlotOptions.value = normalizeList(slotRes).filter((item) => Number(item.status ?? 1) === 1)
    syncProjectSelectionFromText()
    syncSlotSelectionFromText()
  } catch (error) {
    console.warn('数据字典接口未就绪', error)
    projectOptions.value = []
    timeSlotOptions.value = []
  }
}

watch(selectedProjectCodes, (value) => {
  packageForm.value.items = value
    .map((code) => projectNameMap.value[code] || code)
    .join('、')
}, { immediate: true })

watch(selectedTimeSlotCodes, (value) => {
  const list = value
    .map((code) => timeSlotMap.value[code])
    .filter(Boolean)
  slotTimeText.value = list.join(',')
})

async function fetchPackages() {
  try {
    const res = await listAppointmentPackages()
    const rows = normalizeList(res)
    packages.value = rows
    if (rows.length && !selectedPackageId.value) {
      selectedPackageId.value = rows[0].id
    }
    if (selectedPackageId.value) {
      await fetchSlots()
      await fetchAppointments()
    }
  } catch (error) {
    console.warn('套餐列表接口未就绪', error)
    packages.value = []
  }
}

async function fetchSlots() {
  if (!selectedPackageId.value) return
  try {
    const res = await adminListAppointmentSlots(selectedPackageId.value, slotDate.value)
    slots.value = normalizeList(res)
  } catch (error) {
    console.warn('时段列表接口未就绪', error)
    slots.value = []
  }
}

async function fetchAppointments() {
  try {
    const params = {
      pageNum: currentPage.value,
      pageSize: pageSize.value,
      packageId: selectedPackageId.value,
      status: statusFilter.value,
    }
    const res = await listAppointments(params)
    const rows = normalizeList(res)
    appointments.value = rows
    total.value = Number(res?.total || rows.length)
  } catch (error) {
    console.warn('体检预约接口未就绪', error)
    appointments.value = []
    total.value = 0
  }
}

function resetPackageForm() {
  editingPackageId.value = null
  packageForm.value = {
    name: '',
    description: '',
    coverUrl: '',
    price: 0,
    suitablePeople: '',
    items: '',
    status: 'ACTIVE',
  }
  selectedProjectCodes.value = []
  slotTimeText.value = timeSlotOptions.value.length ? timeSlotOptions.value.map((item) => item.dictValue || item.dictName || item.dictCode).slice(0, 2).join(',') : '09:00-10:00,10:00-11:00'
  selectedTimeSlotCodes.value = []
}

function openCreatePackageDialog() {
  resetPackageForm()
  selectedPackageId.value = ''
  slots.value = []
  packageDialogVisible.value = true
}

function openPackageDialog(row) {
  selectedPackageId.value = row.id
  editingPackageId.value = row.id
  packageForm.value = {
    name: row.name || '',
    description: row.description || '',
    coverUrl: row.coverUrl || '',
    price: row.price || 0,
    suitablePeople: row.suitablePeople || '',
    items: row.items || '',
    status: row.status || 'ACTIVE',
  }
  syncProjectSelectionFromText()
  packageDialogVisible.value = true
  fetchSlots()
  fetchAppointments()
}

async function savePackage() {
  try {
    if (!packageForm.value.name) {
      ElMessage.warning('请填写套餐名称')
      return
    }
    const payload = { ...packageForm.value, price: Number(packageForm.value.price) }
    payload.items = selectedProjectCodes.value.length
      ? selectedProjectCodes.value.map((code) => projectNameMap.value[code] || code).join('、')
      : (packageForm.value.items || '')
    if (editingPackageId.value) {
      await updateAppointmentPackage(editingPackageId.value, payload)
      ElMessage.success('套餐已更新')
    } else {
      await createAppointmentPackage(payload)
      ElMessage.success('套餐已创建')
    }
    packageDialogVisible.value = false
    resetPackageForm()
    await fetchPackages()
  } catch (error) {
    console.warn('套餐保存失败', error)
    ElMessage.error('套餐保存失败')
  }
}

async function deletePackageRow(row) {
  try {
    await ElMessageBox.confirm(`确认删除套餐 ${row.name}？`, '删除确认', { confirmButtonText: '删除', cancelButtonText: '取消', type: 'warning' })
    await deleteAppointmentPackage(row.id)
    ElMessage.success('套餐已删除')
    if (selectedPackageId.value === row.id) {
      selectedPackageId.value = ''
      slots.value = []
    }
    await fetchPackages()
    await fetchAppointments()
  } catch (error) {
    if (error && error !== 'cancel') {
      console.warn('套餐删除失败', error)
      ElMessage.error('套餐删除失败')
    }
  }
}

async function addSlots() {
  if (!selectedPackageId.value) return
  try {
    const times = selectedTimeSlotCodes.value.length
      ? selectedTimeSlotCodes.value.map((code) => timeSlotMap.value[code]).filter(Boolean)
      : slotTimeText.value.split(',').map((item) => item.trim()).filter(Boolean)
    if (!times.length) {
      ElMessage.warning('请至少选择一个时间段')
      return
    }
    await batchCreateAppointmentSlots({
      packageId: Number(selectedPackageId.value),
      appointDate: slotDate.value,
      timeRanges: times,
      capacity: Number(slotForm.value.capacity || 10),
    })
    ElMessage.success('时段已生成')
    await fetchSlots()
  } catch (error) {
    console.warn('生成时段失败', error)
    ElMessage.error('生成时段失败')
  }
}

async function removeSlot(row) {
  try {
    await deleteAppointmentSlot(row.id)
    ElMessage.success('时段已删除')
    await fetchSlots()
  } catch (error) {
    console.warn('删除时段失败', error)
    ElMessage.error('删除时段失败')
  }
}

async function handleConfirm(row) {
  try {
    await confirmAppointment(row.id)
    ElMessage.success('预约已确认')
    await fetchAppointments()
  } catch (error) {
    console.warn('确认预约失败', error)
    ElMessage.error('确认预约失败')
  }
}

async function handleCancel(row) {
  try {
    await cancelAppointment(row.id)
    ElMessage.success('预约已取消')
    await fetchAppointments()
  } catch (error) {
    console.warn('取消预约失败', error)
    ElMessage.error('取消预约失败')
  }
}

async function handleUploadReport(event, row) {
  const file = event.target.files && event.target.files[0]
  if (!file) return
  try {
    await uploadAppointmentReport(row.id, file)
    ElMessage.success('报告已上传')
    await fetchAppointments()
  } catch (error) {
    console.warn('上传报告失败', error)
    ElMessage.error('上传报告失败')
  } finally {
    event.target.value = ''
  }
}

function openStatusAppointments(status) {
  statusFilter.value = status
  currentPage.value = 1
  fetchAppointments()
}

function handleCurrentChange(page) {
  currentPage.value = page
  fetchAppointments()
}

onMounted(async () => {
  await fetchDictOptions()
  await fetchPackages()
  await fetchAppointments()
})
</script>

<template>
  <div class="appointment-page">
    <div class="page-header">
      <div>
        <h2>体检管理</h2>
        <p>统一管理体检套餐、预约时段及预约流程</p>
      </div>
    </div>

    <div class="stats-grid">
      <button class="stat-card blue" type="button" @click="openCreatePackageDialog">
        <span>套餐数</span>
        <strong>{{ packageCount }}</strong>
        <small>新增套餐</small>
      </button>
      <button class="stat-card green" type="button" @click="openStatusAppointments('PENDING')">
        <span>待确认</span>
        <strong>{{ pendingCount }}</strong>
        <small>查看待确认</small>
      </button>
      <button class="stat-card purple" type="button" @click="openStatusAppointments('CONFIRMED')">
        <span>已确认</span>
        <strong>{{ confirmedCount }}</strong>
        <small>查看已确认</small>
      </button>
    </div>

    <el-card shadow="never" class="panel-card">
      <template #header>
        <div class="card-title-row">
          <span class="card-title">套餐列表</span>
          <div class="header-actions">
            <el-button type="primary" @click="openCreatePackageDialog">新增套餐</el-button>
          </div>
        </div>
      </template>

      <el-table :data="packages" stripe>
        <el-table-column prop="name" label="套餐" min-width="170" />
        <el-table-column prop="price" label="积分" width="90" />
        <el-table-column prop="status" label="状态" width="120">
          <template #default="scope">
            <el-tag :type="scope.row.status === 'ACTIVE' ? 'success' : 'warning'">{{ scope.row.status || 'ACTIVE' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="suitablePeople" label="适用人群" width="180" />
        <el-table-column label="操作" width="260" fixed="right">
          <template #default="scope">
            <el-button size="small" type="primary" @click="openPackageDialog(scope.row)">管理</el-button>
            <el-button size="small" @click="selectedPackageId = scope.row.id; fetchSlots(); fetchAppointments()">查看数据</el-button>
            <el-button size="small" type="danger" @click="deletePackageRow(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="packageDialogVisible" :title="editingPackageId ? '套餐详情与时段管理' : '新增套餐'" width="1100px" destroy-on-close>
      <div class="dialog-shell">
        <div class="dialog-form-block">
          <el-form :model="packageForm" label-position="top">
            <el-form-item label="套餐名称">
              <el-input v-model="packageForm.name" placeholder="例如：基础体检套餐" />
            </el-form-item>
            <el-form-item label="描述">
              <el-input v-model="packageForm.description" type="textarea" :rows="2" placeholder="请输入套餐说明" />
            </el-form-item>
            <el-row :gutter="12">
              <el-col :span="12">
                <el-form-item label="积分价格">
                  <el-input v-model.number="packageForm.price" type="number" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="状态">
                  <el-select v-model="packageForm.status" style="width: 100%">
                    <el-option label="启用" value="ACTIVE" />
                    <el-option label="停用" value="INACTIVE" />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item label="适用人群">
              <el-input v-model="packageForm.suitablePeople" placeholder="例：中老年人 / 退休人士" />
            </el-form-item>
            <el-form-item label="检查项目">
              <el-select
                v-model="selectedProjectCodes"
                multiple
                filterable
                collapse-tags
                clearable
                style="width: 100%"
                placeholder="请选择检查项目"
              >
                <el-option
                  v-for="item in projectOptions"
                  :key="item.dictCode"
                  :label="item.dictName"
                  :value="item.dictCode"
                />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="savePackage">{{ editingPackageId ? '保存套餐' : '新增套餐' }}</el-button>
              <el-button @click="resetPackageForm">重置</el-button>
            </el-form-item>
          </el-form>
        </div>

        <div class="dialog-side-block">
          <div class="side-panel">
            <h4>时段管理</h4>
            <el-form :model="slotForm" label-position="top">
              <el-form-item label="预约日期">
                <el-input v-model="slotDate" type="date" />
              </el-form-item>
              <el-form-item label="时段选择">
                <el-select
                  v-model="selectedTimeSlotCodes"
                  multiple
                  filterable
                  collapse-tags
                  clearable
                  style="width: 100%"
                  placeholder="请选择体检时段"
                >
                  <el-option
                    v-for="item in timeSlotOptions"
                    :key="item.dictCode"
                    :label="`${item.dictName} (${item.dictValue || item.dictCode})`"
                    :value="item.dictCode"
                  />
                </el-select>
              </el-form-item>
              <el-form-item label="或手工填写时段（可选）">
                <el-input v-model="slotTimeText" placeholder="09:00-10:00,10:00-11:00" />
              </el-form-item>
              <el-form-item label="每时段容量">
                <el-input v-model.number="slotForm.capacity" type="number" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="addSlots">批量生成</el-button>
              </el-form-item>
            </el-form>
          </div>

          <div class="side-panel">
            <h4>当前时段</h4>
            <el-table :data="slots" stripe size="small">
              <el-table-column prop="timeRange" label="时间段" min-width="120" />
              <el-table-column prop="capacity" label="容量" width="70" />
              <el-table-column prop="availableCount" label="剩余" width="70" />
              <el-table-column label="操作" width="80" fixed="right">
                <template #default="scope">
                  <el-button size="small" type="danger" @click="removeSlot(scope.row)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </div>
      </div>

      <div class="dialog-record-block">
        <div class="record-header">
          <h4>预约记录</h4>
          <el-select v-model="statusFilter" placeholder="状态筛选" clearable style="width: 170px" @change="fetchAppointments">
            <el-option label="待确认" value="PENDING" />
            <el-option label="已确认" value="CONFIRMED" />
            <el-option label="已取消" value="CANCELLED" />
          </el-select>
        </div>

        <el-table :data="appointments" stripe style="margin-top: 12px;">
          <el-table-column prop="id" label="预约ID" width="90" />
          <el-table-column prop="realName" label="会员姓名" width="120" />
          <el-table-column prop="phone" label="手机号" width="170" />
          <el-table-column prop="appointDate" label="预约日期" width="120" />
          <el-table-column prop="timeRange" label="时间段" width="130" />
          <el-table-column prop="status" label="状态" width="120">
            <template #default="scope">
              <el-tag :type="scope.row.status === 'CANCELLED' ? 'danger' : scope.row.status === 'CONFIRMED' ? 'success' : 'warning'">
                {{ scope.row.status || 'PENDING' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="260" fixed="right">
            <template #default="scope">
              <el-button size="small" type="primary" @click="handleConfirm(scope.row)">确认</el-button>
              <el-button size="small" type="warning" @click="handleCancel(scope.row)">取消</el-button>
              <input type="file" style="display: none" :id="`report-${scope.row.id}`" @change="handleUploadReport($event, scope.row)" />
              <label :for="`report-${scope.row.id}`" class="upload-label">上传报告</label>
            </template>
          </el-table-column>
        </el-table>

        <div class="pagination-wrap">
          <el-pagination
            v-model:current-page="currentPage"
            :page-size="pageSize"
            :total="total"
            layout="total, prev, pager, next"
            @current-change="handleCurrentChange"
          />
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<style scoped>
.appointment-page {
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
  font-size: 32px;
  color: #1f2937;
}

.page-header p {
  margin: 4px 0 0;
  color: #64748b;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
  margin-bottom: 20px;
}

.stat-card {
  border: none;
  border-radius: 18px;
  padding: 18px 20px;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  justify-content: center;
  min-height: 118px;
  color: white;
  box-shadow: 0 10px 25px rgba(59, 130, 246, 0.16);
  cursor: pointer;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
  text-align: left;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 14px 28px rgba(59, 130, 246, 0.18);
}

.stat-card.blue { background: linear-gradient(135deg, #3b82f6, #2563eb); }
.stat-card.green { background: linear-gradient(135deg, #34d399, #10b981); }
.stat-card.purple { background: linear-gradient(135deg, #8b5cf6, #7c3aed); }

.stat-card span {
  font-size: 13px;
  opacity: 0.9;
}

.stat-card strong {
  font-size: 34px;
  line-height: 1.2;
  margin-top: 8px;
}

.stat-card small {
  margin-top: 8px;
  opacity: 0.9;
  font-size: 12px;
}

.panel-card {
  border-radius: 16px;
  overflow: hidden;
}

.card-title-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-title {
  font-weight: 700;
  font-size: 18px;
}

.header-actions {
  display: flex;
  gap: 8px;
}

.dialog-shell {
  display: grid;
  grid-template-columns: 1.1fr 0.9fr;
  gap: 20px;
}

.dialog-form-block,
.dialog-side-block {
  display: grid;
  gap: 16px;
}

.side-panel {
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 14px;
  padding: 14px;
}

.side-panel h4,
.record-header h4 {
  margin: 0 0 12px;
  font-size: 16px;
  color: #1f2937;
}

.dialog-record-block {
  margin-top: 20px;
  border-top: 1px solid #e2e8f0;
  padding-top: 18px;
}

.record-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 18px;
}

.upload-label {
  display: inline-block;
  padding: 0 10px;
  line-height: 28px;
  border-radius: 6px;
  background: #eef2ff;
  color: #4f46e5;
  cursor: pointer;
  margin-left: 8px;
  font-size: 12px;
}
</style>
