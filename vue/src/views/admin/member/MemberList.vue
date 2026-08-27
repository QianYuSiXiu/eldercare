<script setup>
import { computed, onMounted, ref } from 'vue'
import {
  ElAvatar,
  ElButton,
  ElCard,
  ElDialog,
  ElForm,
  ElFormItem,
  ElInput,
  ElMessage,
  ElMessageBox,
  ElOption,
  ElPagination,
  ElSelect,
  ElTable,
  ElTableColumn,
  ElTag,
} from 'element-plus'
import {
  adjustMemberPoints,
  createMember,
  disableMember,
  enableMember,
  getMemberDetail,
  listMembers,
  resetMemberPassword,
  updateMemberLevel,
} from '@/api/member'

const tableData = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const detailVisible = ref(false)
const createDialogVisible = ref(false)
const memberDetail = ref(null)
const queryForm = ref({ phone: '', realName: '', memberLevel: '', status: '' })
const memberLevelForm = ref({ memberLevel: '' })
const pointForm = ref({ amount: 0, description: '' })
const passwordForm = ref({ newPassword: '' })
const createForm = ref({
  phone: '',
  password: '',
  realName: '',
  gender: '男',
  memberLevel: '普通会员',
  avatar: '/img/default-avatar.png',
})
const levelOptions = ['普通会员', '银卡会员', '金卡会员', '铂金会员', '钻石会员']
const statusOptions = ['ACTIVE', 'DISABLED']
const defaultAvatar = '/img/default-avatar.png'

const memberInfo = computed(() => memberDetail.value?.memberInfo || null)

function normalizeList(resp) {
  if (Array.isArray(resp)) return resp
  if (Array.isArray(resp?.list)) return resp.list
  if (Array.isArray(resp?.records)) return resp.records
  if (Array.isArray(resp?.data)) return resp.data
  return []
}

function getMemberAvatar(avatar) {
  return avatar || defaultAvatar
}

async function fetchMembers() {
  loading.value = true
  try {
    const params = {
      pageNum: currentPage.value,
      pageSize: pageSize.value,
      phone: queryForm.value.phone,
      realName: queryForm.value.realName,
      memberLevel: queryForm.value.memberLevel,
      status: queryForm.value.status,
    }
    const res = await listMembers(params)
    const rows = normalizeList(res)
    tableData.value = rows
    total.value = Number(res?.total || rows.length)
  } catch (error) {
    console.warn('会员列表接口未就绪', error)
    tableData.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

async function loadMemberDetail(id) {
  try {
    const res = await getMemberDetail(id)
    memberDetail.value = res || null
    const info = memberInfo.value
    if (info) {
      memberLevelForm.value.memberLevel = info.memberLevel || ''
      pointForm.value.amount = 0
      pointForm.value.description = ''
      passwordForm.value.newPassword = ''
    }
    detailVisible.value = true
  } catch (error) {
    console.warn('会员详情接口未就绪', error)
    memberDetail.value = null
  }
}

async function handleStatusToggle(row) {
  try {
    const isDisabled = String(row.status || '').toUpperCase() === 'DISABLED'
    await ElMessageBox.confirm(
      `确定${isDisabled ? '启用' : '禁用'}会员 ${row.realName || row.phone || row.id} 吗？`,
      '确认操作',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' },
    )
    if (isDisabled) {
      await enableMember(row.id)
      ElMessage.success('会员已启用')
    } else {
      await disableMember(row.id)
      ElMessage.success('会员已禁用并下线')
    }
    await fetchMembers()
  } catch (error) {
    if (error && error !== 'cancel') {
      console.warn('会员状态切换失败', error)
      ElMessage.error('会员状态调整失败')
    }
  }
}

async function saveMemberLevel() {
  if (!memberInfo.value) return
  try {
    await updateMemberLevel(memberInfo.value.id, { memberLevel: memberLevelForm.value.memberLevel })
    ElMessage.success('会员等级已更新')
    await fetchMembers()
    await loadMemberDetail(memberInfo.value.id)
  } catch (error) {
    console.warn('等级更新失败', error)
    ElMessage.error('等级更新失败')
  }
}

async function savePoints() {
  if (!memberInfo.value) return
  const amount = Number(pointForm.value.amount)
  if (!pointForm.value.description) {
    ElMessage.warning('请填写调整原因')
    return
  }
  try {
    await adjustMemberPoints(memberInfo.value.id, { amount, description: pointForm.value.description })
    ElMessage.success('积分已更新')
    pointForm.value.amount = 0
    pointForm.value.description = ''
    await fetchMembers()
    await loadMemberDetail(memberInfo.value.id)
  } catch (error) {
    console.warn('积分调整失败', error)
    ElMessage.error('积分调整失败')
  }
}

async function savePassword() {
  if (!memberInfo.value) return
  if (!passwordForm.value.newPassword) {
    ElMessage.warning('请输入新密码')
    return
  }
  try {
    await resetMemberPassword(memberInfo.value.id, { newPassword: passwordForm.value.newPassword })
    ElMessage.success('密码已重置，会员将被强制重新登录')
    passwordForm.value.newPassword = ''
  } catch (error) {
    console.warn('密码重置失败', error)
    ElMessage.error('密码重置失败')
  }
}

async function handleCreateMember() {
  if (!createForm.value.phone || !createForm.value.password || !createForm.value.realName) {
    ElMessage.warning('请填写手机号、密码和姓名')
    return
  }
  try {
    await createMember({
      phone: createForm.value.phone,
      password: createForm.value.password,
      realName: createForm.value.realName,
      gender: createForm.value.gender,
      memberLevel: createForm.value.memberLevel,
      avatar: createForm.value.avatar || defaultAvatar,
    })
    ElMessage.success('会员已创建成功')
    createDialogVisible.value = false
    createForm.value = {
      phone: '',
      password: '',
      realName: '',
      gender: '男',
      memberLevel: '普通会员',
      avatar: defaultAvatar,
    }
    await fetchMembers()
  } catch (error) {
    console.warn('新增会员失败', error)
    ElMessage.error('新增会员失败')
  }
}

function handleCurrentChange(page) {
  currentPage.value = page
  fetchMembers()
}

onMounted(() => {
  fetchMembers()
})
</script>

<template>
  <div class="member-page">
    <div class="page-header">
      <div>
        <h2>会员管理</h2>
        <p>统一管理会员资料、积分、状态与健康记录</p>
      </div>
      <el-button type="primary" size="large" @click="createDialogVisible = true">+ 新增会员</el-button>
    </div>

    <el-card shadow="never" class="filter-card">
      <div class="toolbar">
        <el-input v-model="queryForm.phone" placeholder="手机号" clearable style="width: 180px" />
        <el-input v-model="queryForm.realName" placeholder="姓名" clearable style="width: 160px" />
        <el-select v-model="queryForm.memberLevel" placeholder="等级" clearable style="width: 160px">
          <el-option v-for="item in levelOptions" :key="item" :label="item" :value="item" />
        </el-select>
        <el-select v-model="queryForm.status" placeholder="状态" clearable style="width: 140px">
          <el-option v-for="item in statusOptions" :key="item" :label="item" :value="item" />
        </el-select>
        <el-button type="primary" @click="handleCurrentChange(1)">查询</el-button>
      </div>
    </el-card>

    <el-card shadow="never" class="table-card">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column label="头像" width="90">
          <template #default="scope">
            <el-avatar :size="42" :src="getMemberAvatar(scope.row.avatar)"> </el-avatar>
          </template>
        </el-table-column>
        <el-table-column prop="realName" label="姓名" width="120" />
        <el-table-column prop="phone" label="手机号" width="170" />
        <el-table-column prop="memberLevel" label="会员等级" width="140" />
        <el-table-column prop="points" label="积分" width="100" />
        <el-table-column prop="status" label="状态" width="120">
          <template #default="scope">
            <el-tag :type="scope.row.status === 'DISABLED' ? 'danger' : 'success'">
              {{ scope.row.status || 'ACTIVE' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="注册时间" width="180" />
        <el-table-column label="操作" fixed="right" min-width="260">
          <template #default="scope">
            <el-button size="small" @click="loadMemberDetail(scope.row.id)">详情</el-button>
            <el-button size="small" type="warning" @click="handleStatusToggle(scope.row)">
              {{ String(scope.row.status || '').toUpperCase() === 'DISABLED' ? '启用' : '禁用' }}
            </el-button>
            <el-button size="small" type="primary" @click="loadMemberDetail(scope.row.id)">重置密码</el-button>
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
    </el-card>

    <el-dialog v-model="detailVisible" title="会员详情" width="980px" destroy-on-close>
      <div v-if="memberInfo" class="detail-layout">
        <div class="profile-card">
          <div class="profile-top">
            <el-avatar :size="72" :src="getMemberAvatar(memberInfo.avatar)" />
            <div>
              <h3>{{ memberInfo.realName || '未命名会员' }}</h3>
              <div class="meta-row">
                <span>{{ memberInfo.phone || '-' }}</span>
                <el-tag :type="memberInfo.status === 'DISABLED' ? 'danger' : 'success'">
                  {{ memberInfo.status || 'ACTIVE' }}
                </el-tag>
              </div>
            </div>
          </div>

          <div class="info-grid">
            <div><span>会员等级</span><strong>{{ memberInfo.memberLevel || '普通会员' }}</strong></div>
            <div><span>积分</span><strong>{{ memberInfo.points || 0 }}</strong></div>
            <div><span>性别</span><strong>{{ memberInfo.gender || '未知' }}</strong></div>
            <div><span>注册时间</span><strong>{{ memberInfo.createTime || '-' }}</strong></div>
          </div>
        </div>

        <div class="action-grid">
          <div class="action-panel">
            <h4>会员等级</h4>
            <el-form label-position="top">
              <el-form-item label="调整至">
                <el-select v-model="memberLevelForm.memberLevel" style="width: 100%">
                  <el-option v-for="item in levelOptions" :key="item" :label="item" :value="item" />
                </el-select>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="saveMemberLevel">保存等级</el-button>
              </el-form-item>
            </el-form>
          </div>

          <div class="action-panel">
            <h4>积分调整</h4>
            <el-form label-position="top">
              <el-form-item label="调整数额">
                <el-input v-model.number="pointForm.amount" type="number" />
              </el-form-item>
              <el-form-item label="调整原因">
                <el-input v-model="pointForm.description" type="textarea" :rows="2" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="savePoints">确认调整</el-button>
              </el-form-item>
            </el-form>
          </div>

          <div class="action-panel">
            <h4>重置密码</h4>
            <el-form label-position="top">
              <el-form-item label="新密码">
                <el-input v-model="passwordForm.newPassword" type="password" show-password />
              </el-form-item>
              <el-form-item>
                <el-button type="danger" @click="savePassword">重置密码</el-button>
              </el-form-item>
            </el-form>
          </div>
        </div>
      </div>

      <div v-if="memberDetail" class="detail-subgrid">
        <el-card shadow="never" class="sub-card">
          <template #header>
            <div class="card-title">健康记录</div>
          </template>
          <el-table :data="memberDetail.recentHealthRecords || []" stripe>
            <el-table-column prop="recordedTime" label="日期" width="150" />
            <el-table-column prop="systolic" label="血压" width="120">
              <template #default="scope">
                {{ scope.row.systolic && scope.row.diastolic ? `${scope.row.systolic}/${scope.row.diastolic}` : '-' }}
              </template>
            </el-table-column>
            <el-table-column prop="bloodSugar" label="血糖" width="100" />
            <el-table-column prop="heartRate" label="心率" width="90" />
            <el-table-column prop="weight" label="体重" width="90" />
            <el-table-column prop="memo" label="备注" min-width="160" />
          </el-table>
        </el-card>

        <el-card shadow="never" class="sub-card">
          <template #header>
            <div class="card-title">近期预约</div>
          </template>
          <el-table :data="memberDetail.recentAppointments || []" stripe>
            <el-table-column prop="packageName" label="套餐" width="140" />
            <el-table-column prop="appointDate" label="日期" width="130" />
            <el-table-column prop="status" label="状态" width="120">
              <template #default="scope">
                <el-tag :type="scope.row.status === 'CANCELLED' ? 'danger' : 'success'">{{ scope.row.status }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </div>
    </el-dialog>

    <el-dialog v-model="createDialogVisible" title="新增会员" width="520px" center>
      <el-form :model="createForm" label-width="90px" label-position="top">
        <el-form-item label="姓名">
          <el-input v-model="createForm.realName" placeholder="请输入会员姓名" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="createForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="初始密码">
          <el-input v-model="createForm.password" type="password" show-password placeholder="至少8位" />
        </el-form-item>
        <el-form-item label="性别">
          <el-select v-model="createForm.gender" style="width: 100%">
            <el-option label="男" value="男" />
            <el-option label="女" value="女" />
          </el-select>
        </el-form-item>
        <el-form-item label="会员等级">
          <el-select v-model="createForm.memberLevel" style="width: 100%">
            <el-option v-for="item in levelOptions" :key="item" :label="item" :value="item" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="createDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleCreateMember">确认新增</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.member-page {
  min-width: 0;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 18px;
}

.page-header h2 {
  margin: 0;
  font-size: 32px;
  color: #1f2937;
}

.page-header p {
  margin: 6px 0 0;
  color: #64748b;
}

.filter-card {
  margin-bottom: 20px;
}

.toolbar {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.table-card {
  margin-top: 20px;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 18px;
}

.detail-layout {
  display: grid;
  gap: 18px;
}

.profile-card {
  background: linear-gradient(135deg, #f8fbff 0%, #eef6ff 100%);
  border: 1px solid #d8ebff;
  border-radius: 16px;
  padding: 18px;
}

.profile-top {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 16px;
}

.profile-top h3 {
  margin: 0 0 6px;
  font-size: 22px;
}

.meta-row {
  display: flex;
  gap: 10px;
  align-items: center;
  color: #475569;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
}

.info-grid div {
  background: rgba(255, 255, 255, 0.75);
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  padding: 12px;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-grid span {
  font-size: 12px;
  color: #64748b;
}

.info-grid strong {
  font-size: 15px;
  color: #0f172a;
}

.action-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
}

.action-panel {
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 14px;
  padding: 16px;
}

.action-panel h4 {
  margin: 0 0 12px;
  color: #1f2937;
}

.detail-subgrid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 18px;
  margin-top: 18px;
}

.sub-card {
  min-height: 240px;
}

.card-title {
  font-weight: 700;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}
</style>
