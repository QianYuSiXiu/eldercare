<script setup>
import { computed, onMounted, ref } from 'vue'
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
  ElRow,
  ElSelect,
  ElTable,
  ElTableColumn,
  ElTag,
} from 'element-plus'
import {
  createQuestion,
  createQuestionnaire,
  deleteQuestion,
  deleteQuestionnaire,
  listQuestionnaires,
  listQuestions,
  updateQuestion,
  updateQuestionnaire,
} from '@/api/assessment'

const activeTab = ref('overview')
const questionnaires = ref([])
const questions = ref([])
const selectedQuestionnaire = ref(null)
const questionnaireDialogVisible = ref(false)
const detailDialogVisible = ref(false)
const questionDialogVisible = ref(false)
const questionnaireForm = ref({
  title: '',
  description: '',
  totalScore: 100,
  passScore: 60,
  gradeRulesText: '',
  status: 'DRAFT',
})
const questionForm = ref({
  content: '',
  type: 'SINGLE',
  scoreMode: '计分',
  optionsText: '',
  maxScore: 5,
  sortOrder: 1,
})
const editingQuestionnaireId = ref(null)
const editingQuestionId = ref(null)

const totalQuestionnaires = computed(() => questionnaires.value.length)
const publishedQuestionnaires = computed(() => questionnaires.value.filter((item) => String(item.status || '').toUpperCase() === 'PUBLISHED').length)
const draftQuestionnaires = computed(() => questionnaires.value.filter((item) => String(item.status || '').toUpperCase() !== 'PUBLISHED').length)
const recentQuestionnaires = computed(() => questionnaires.value.slice(0, 4))
const detailQuestionCount = computed(() => questions.value.length)
const detailTotalScore = computed(() => questions.value.reduce((sum, item) => sum + Number(item.maxScore || 0), 0))

function normalizeList(resp) {
  return Array.isArray(resp) ? resp : resp?.list || resp?.records || []
}

function switchTab(tab) {
  activeTab.value = tab
}

function safeJsonParse(value) {
  if (!value) return []
  try {
    const parsed = JSON.parse(value)
    return Array.isArray(parsed) ? parsed : []
  } catch (error) {
    return []
  }
}

function formatGradeRulesText(value) {
  const items = safeJsonParse(value)
  if (!items.length) return ''
  return items
    .map((item) => {
      const min = item.min ?? 0
      const label = item.label || '等级'
      const description = item.description || ''
      return `${min}分以上=${label}${description ? '：' + description : ''}`
    })
    .join('; ')
}

function formatOptionsText(value) {
  const items = safeJsonParse(value)
  if (!items.length) return ''
  return items
    .map((item) => {
      const text = item.text || ''
      const meaning = item.meaning || ''
      const score = item.score != null ? ` | ${item.score}分` : ''
      return `${text}${meaning ? ' | ' + meaning : ''}${score}`
    })
    .join('; ')
}

function parseGradeRuleLine(line) {
  const trimmed = (line || '').trim()
  if (!trimmed) return null
  const match = trimmed.match(/^(\d+)\s*(?:-|至|~)\s*(\d+)\s*(?:[:：=])\s*(.+?)(?:\s*(?:[:：|｜])\s*(.*))?$/)
  if (match) {
    const [, min, max, label, description] = match
    return {
      min: Number(min),
      max: Number(max),
      label: label.trim(),
      description: (description || '').trim(),
    }
  }

  const matchSimple = trimmed.match(/^(\d+)\s*(?:分|分以上|以上|及以上)\s*(?:[:：=])\s*(.+?)(?:\s*(?:[:：|｜])\s*(.*))?$/)
  if (matchSimple) {
    const [, min, label, description] = matchSimple
    return {
      min: Number(min),
      max: 100,
      label: label.trim(),
      description: (description || '').trim(),
    }
  }

  return null
}

function buildGradeRulesJson(input) {
  const text = (input || '').trim()
  if (!text) return '[]'
  const items = []
  text.split(/[;\n]+/).forEach((part) => {
    const item = parseGradeRuleLine(part)
    if (item) items.push(item)
  })
  return items.length ? JSON.stringify(items) : '[]'
}

function parseOptionLine(line) {
  const trimmed = (line || '').trim()
  if (!trimmed) return null

  const prefixMatch = trimmed.match(/^([A-Za-z0-9一二三四五六七八九十]+\.?\s*)\s*(.*)$/)
  let label = trimmed
  let rest = trimmed
  if (prefixMatch) {
    label = prefixMatch[1].replace(/\.$/, '').trim()
    rest = prefixMatch[2].trim()
  }

  let text = rest
  let meaning = ''
  let scoreValue = null

  const segments = rest.split('|').map((item) => item.trim()).filter(Boolean)
  if (segments.length > 1) {
    text = segments[0]
    meaning = segments[1] || ''
    if (segments[2]) {
      const num = Number(String(segments[2]).replace(/[^0-9.-]/g, ''))
      if (!Number.isNaN(num)) scoreValue = num
    }
  } else {
    const scoreMatch = rest.match(/^(.*?)(?:\s*[:：]\s*(.*?))?(?:\s*\(([-+]?\d+(?:\.\d+)?)\s*(?:分|score)\))?$/i)
    if (scoreMatch) {
      text = (scoreMatch[1] || '').trim()
      meaning = (scoreMatch[2] || '').trim()
      const maybeScore = scoreMatch[3]
      if (maybeScore) scoreValue = Number(maybeScore)
    }
  }

  const finalText = text || label
  const option = { text: finalText }
  if (meaning) option.meaning = meaning
  if (scoreValue != null) option.score = scoreValue
  return option
}

function buildOptionsJson(input, scoreMode) {
  const text = (input || '').trim()
  if (!text) return '[]'
  const items = []
  text.split(/[;\n]+/).forEach((part) => {
    const option = parseOptionLine(part)
    if (option) items.push(option)
  })

  if (scoreMode === '计分' && items.some((item) => item.score == null)) {
    throw new Error('计分题的每个选项必须写明分值，例如：A.很好 | 很好睡眠 | 10')
  }

  return JSON.stringify(items)
}

function resetQuestionnaireForm() {
  editingQuestionnaireId.value = null
  questionnaireDialogVisible.value = false
  questionnaireForm.value = {
    title: '',
    description: '',
    totalScore: 100,
    passScore: 60,
    gradeRulesText: '',
    status: 'DRAFT',
  }
}

function resetQuestionForm() {
  editingQuestionId.value = null
  questionDialogVisible.value = false
  questionForm.value = {
    content: '',
    type: 'SINGLE',
    scoreMode: '计分',
    optionsText: '',
    maxScore: 5,
    sortOrder: 1,
  }
}

async function fetchQuestionnaires() {
  try {
    const res = await listQuestionnaires()
    const rows = normalizeList(res)
    questionnaires.value = rows
    if (rows.length && !selectedQuestionnaire.value) {
      selectedQuestionnaire.value = rows[0]
      await selectQuestionnaire(rows[0])
    }
  } catch (error) {
    console.warn('评测列表接口未就绪', error)
    questionnaires.value = []
  }
}

async function selectQuestionnaire(row) {
  selectedQuestionnaire.value = row
  try {
    const res = await listQuestions(row.id)
    questions.value = normalizeList(res)
  } catch (error) {
    console.warn('题目列表接口未就绪', error)
    questions.value = []
  }
}

function openCreateQuestionnaire() {
  editingQuestionnaireId.value = null
  questionnaireForm.value = {
    title: '',
    description: '',
    totalScore: 100,
    passScore: 60,
    gradeRulesText: '',
    status: 'DRAFT',
  }
  questionnaireDialogVisible.value = true
}

async function openEditQuestionnaire(row) {
  editingQuestionnaireId.value = row.id
  questionnaireForm.value = {
    title: row.title || '',
    description: row.description || '',
    totalScore: row.totalScore || 100,
    passScore: row.passScore || 60,
    gradeRulesText: formatGradeRulesText(row.gradeRules),
    status: row.status || 'DRAFT',
  }
  questionnaireDialogVisible.value = true
}

async function handleQuestionnaireSave() {
  try {
    const payload = {
      title: questionnaireForm.value.title,
      description: questionnaireForm.value.description,
      totalScore: Number(questionnaireForm.value.totalScore || 0),
      passScore: Number(questionnaireForm.value.passScore || 0),
      status: questionnaireForm.value.status,
      gradeRules: buildGradeRulesJson(questionnaireForm.value.gradeRulesText),
    }
    if (!payload.title) {
      ElMessage.warning('请填写问卷标题')
      return
    }
    if (editingQuestionnaireId.value) {
      await updateQuestionnaire(editingQuestionnaireId.value, payload)
      ElMessage.success('问卷已更新')
    } else {
      await createQuestionnaire(payload)
      ElMessage.success('问卷已创建')
    }
    questionnaireDialogVisible.value = false
    resetQuestionnaireForm()
    await fetchQuestionnaires()
  } catch (error) {
    console.warn('问卷保存失败', error)
    ElMessage.error(error?.message || '问卷保存失败')
  }
}

async function deleteQuestionnaireRow(row) {
  try {
    await ElMessageBox.confirm(`确认删除问卷「${row.title}」？`, '删除确认', { confirmButtonText: '删除', cancelButtonText: '取消', type: 'warning' })
    await deleteQuestionnaire(row.id)
    ElMessage.success('问卷已删除')
    if (selectedQuestionnaire.value?.id === row.id) {
      selectedQuestionnaire.value = null
      questions.value = []
    }
    await fetchQuestionnaires()
  } catch (error) {
    if (error && error !== 'cancel') {
      console.warn('删除失败', error)
      ElMessage.error('删除失败')
    }
  }
}

async function openQuestionnaireDetail(row) {
  selectedQuestionnaire.value = row
  await selectQuestionnaire(row)
  detailDialogVisible.value = true
}

function openCreateQuestion() {
  if (!selectedQuestionnaire.value) {
    ElMessage.warning('请先选择一个问卷')
    return
  }
  editingQuestionId.value = null
  questionForm.value = {
    content: '',
    type: 'SINGLE',
    scoreMode: '计分',
    optionsText: '',
    maxScore: 5,
    sortOrder: 1,
  }
  questionDialogVisible.value = true
}

async function openEditQuestion(row) {
  editingQuestionId.value = row.id
  questionForm.value = {
    content: row.content || '',
    type: row.type || 'SINGLE',
    scoreMode: row.scoreMode || '计分',
    optionsText: formatOptionsText(row.options),
    maxScore: row.maxScore || 5,
    sortOrder: row.sortOrder || 1,
  }
  questionDialogVisible.value = true
}

async function handleQuestionSave() {
  if (!selectedQuestionnaire.value) return
  try {
    const payload = {
      content: questionForm.value.content,
      type: questionForm.value.type,
      scoreMode: questionForm.value.scoreMode,
      options: buildOptionsJson(questionForm.value.optionsText, questionForm.value.scoreMode),
      maxScore: Number(questionForm.value.maxScore || 0),
      sortOrder: Number(questionForm.value.sortOrder || 1),
    }
    if (!payload.content) {
      ElMessage.warning('请填写题目内容')
      return
    }
    if (payload.type !== '文本' && !questionForm.value.optionsText.trim()) {
      ElMessage.warning('单选或多选题需要填写选项，例如：A.是 | 说明 | 10')
      return
    }
    if (editingQuestionId.value) {
      await updateQuestion(editingQuestionId.value, payload)
      ElMessage.success('题目已更新')
    } else {
      await createQuestion(selectedQuestionnaire.value.id, payload)
      ElMessage.success('题目已新增')
    }
    questionDialogVisible.value = false
    resetQuestionForm()
    await selectQuestionnaire(selectedQuestionnaire.value)
  } catch (error) {
    console.warn('题目保存失败', error)
    ElMessage.error(error?.message || '题目保存失败')
  }
}

async function deleteQuestionRow(row) {
  try {
    await ElMessageBox.confirm('确认删除当前题目吗？', '删除确认', { confirmButtonText: '删除', cancelButtonText: '取消', type: 'warning' })
    await deleteQuestion(row.id)
    ElMessage.success('题目已删除')
    await selectQuestionnaire(selectedQuestionnaire.value)
  } catch (error) {
    if (error && error !== 'cancel') {
      console.warn('题目删除失败', error)
      ElMessage.error('题目删除失败')
    }
  }
}

function showQuestionDetail(row) {
  selectedQuestionnaire.value = selectedQuestionnaire.value || { title: '题目详情' }
  questionDialogVisible.value = true
  editingQuestionId.value = row.id
  questionForm.value = {
    content: row.content || '',
    type: row.type || 'SINGLE',
    scoreMode: row.scoreMode || '计分',
    optionsText: formatOptionsText(row.options),
    maxScore: row.maxScore || 5,
    sortOrder: row.sortOrder || 1,
  }
}

onMounted(() => {
  fetchQuestionnaires()
})
</script>

<template>
  <div class="assessment-page">
    <div class="page-header">
      <div>
        <p class="eyebrow">健康运营</p>
        <h2>评测管理</h2>
      </div>
      <div class="header-actions">
        <el-button type="primary" @click="openCreateQuestionnaire">新增问卷</el-button>
      </div>
    </div>

    <div class="top-tabs">
      <button class="tab-button" :class="{ active: activeTab === 'overview' }" @click="switchTab('overview')">概览</button>
      <button class="tab-button" :class="{ active: activeTab === 'list' }" @click="switchTab('list')">问卷列表</button>
    </div>

    <div v-if="activeTab === 'overview'" class="tab-panel">
      <div class="stats-grid">
        <div class="stat-card blue">
          <span>问卷总数</span>
          <strong>{{ totalQuestionnaires }}</strong>
          <small>已维护评测</small>
        </div>
        <div class="stat-card green">
          <span>已发布</span>
          <strong>{{ publishedQuestionnaires }}</strong>
          <small>正在投放</small>
        </div>
        <div class="stat-card purple">
          <span>草稿</span>
          <strong>{{ draftQuestionnaires }}</strong>
          <small>待完善</small>
        </div>
      </div>

      <el-row :gutter="20">
        <el-col :span="16">
          <el-card shadow="never" class="panel-card">
            <template #header>
              <div class="card-title-row">
                <span class="card-title">近期问卷</span>
              </div>
            </template>
            <el-table :data="recentQuestionnaires" stripe>
              <el-table-column prop="title" label="问卷名称" min-width="220" />
              <el-table-column prop="status" label="状态" width="120">
                <template #default="scope">
                  <el-tag :type="scope.row.status === 'PUBLISHED' ? 'success' : 'warning'">{{ scope.row.status || 'DRAFT' }}</el-tag>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card shadow="never" class="panel-card">
            <template #header>
              <div class="card-title-row">
                <span class="card-title">管理摘要</span>
              </div>
            </template>
            <div class="mini-list">
              <div class="mini-item"><span>已维护</span><strong>{{ totalQuestionnaires }}</strong></div>
              <div class="mini-item"><span>已发布</span><strong>{{ publishedQuestionnaires }}</strong></div>
              <div class="mini-item"><span>待完善</span><strong>{{ draftQuestionnaires }}</strong></div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <div v-else-if="activeTab === 'list'" class="tab-panel">
      <el-card shadow="never" class="panel-card">
        <template #header>
          <div class="card-title-row">
            <span class="card-title">问卷列表</span>
            <el-button type="primary" size="small" @click="openCreateQuestionnaire">新增问卷</el-button>
          </div>
        </template>
        <el-table :data="questionnaires" stripe>
          <el-table-column prop="title" label="问卷名称" min-width="220" />
          <el-table-column prop="status" label="状态" width="110">
            <template #default="scope">
              <el-tag :type="scope.row.status === 'PUBLISHED' ? 'success' : 'warning'">{{ scope.row.status || 'DRAFT' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="totalScore" label="总分" width="90" />
          <el-table-column label="操作" width="260" fixed="right">
            <template #default="scope">
              <el-button size="small" @click="openQuestionnaireDetail(scope.row)">查询</el-button>
              <el-button size="small" type="primary" @click="openEditQuestionnaire(scope.row)">编辑</el-button>
              <el-button size="small" type="danger" @click="deleteQuestionnaireRow(scope.row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>

    <el-dialog v-model="questionnaireDialogVisible" title="问卷信息" width="620px" destroy-on-close>
      <el-form :model="questionnaireForm" label-position="top">
        <el-form-item label="问卷标题">
          <el-input v-model="questionnaireForm.title" placeholder="例如：基础健康状况调查问卷" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="questionnaireForm.description" type="textarea" :rows="3" placeholder="简单说明该问卷适用人群和用途" />
        </el-form-item>
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="总分（自动统计）">
              <el-input v-model.number="questionnaireForm.totalScore" type="number" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="及格分（百分制）">
              <el-input v-model.number="questionnaireForm.passScore" type="number" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="状态">
          <el-select v-model="questionnaireForm.status" style="width: 100%">
            <el-option label="草稿" value="DRAFT" />
            <el-option label="已发布" value="PUBLISHED" />
          </el-select>
        </el-form-item>
        <el-form-item label="等级规则（普通人可直接填写）">
          <el-input
            v-model="questionnaireForm.gradeRulesText"
            type="textarea"
            :rows="4"
            placeholder="90-100 = 优秀：整体健康状况良好；80-89 = 良好：整体状况较好；60-79 = 合格：需要继续保持；0-59 = 需关注：建议预约体检"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="questionnaireDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleQuestionnaireSave">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailDialogVisible" :title="selectedQuestionnaire?.title || '问卷详情'" width="980px" destroy-on-close>
      <div class="detail-summary">
        <div class="summary-item">
          <span>题目总数</span>
          <strong>{{ detailQuestionCount }}</strong>
        </div>
        <div class="summary-item">
          <span>总分值</span>
          <strong>{{ detailTotalScore }}</strong>
        </div>
        <div class="summary-item">
          <span>及格分</span>
          <strong>{{ selectedQuestionnaire?.passScore || 0 }}</strong>
        </div>
      </div>

      <div class="detail-toolbar">
        <el-button type="primary" size="small" @click="openCreateQuestion">新增题目</el-button>
      </div>

      <div class="question-card-list">
        <div v-for="(item, index) in questions" :key="item.id || index" class="question-info-card">
          <div class="question-card-top">
            <div class="question-card-index">题目 {{ item.sortOrder || index + 1 }}</div>
            <div class="question-card-tags">
              <el-tag size="small" type="primary">{{ item.type || '单选' }}</el-tag>
              <el-tag size="small" type="success">{{ item.scoreMode || '计分' }}</el-tag>
            </div>
          </div>
          <div class="question-card-content">{{ item.content || '未填写题干' }}</div>
          <div class="question-card-meta">
            <span>分值：{{ item.maxScore || 0 }}</span>
            <span>题型：{{ item.type || '单选' }}</span>
          </div>
          <div class="question-card-actions">
            <el-button size="small" @click="showQuestionDetail(item)">查看</el-button>
            <el-button size="small" type="primary" @click="openEditQuestion(item)">编辑</el-button>
            <el-button size="small" type="danger" plain @click="deleteQuestionRow(item)">删除</el-button>
          </div>
        </div>
      </div>
    </el-dialog>

    <el-dialog v-model="questionDialogVisible" :title="editingQuestionId ? '编辑题目' : '新增题目'" width="700px" destroy-on-close>
      <el-form :model="questionForm" label-position="top">
        <el-form-item label="题干">
          <el-input v-model="questionForm.content" type="textarea" :rows="3" placeholder="例如：您最近一周的睡眠质量如何？" />
        </el-form-item>
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="题型">
              <el-select v-model="questionForm.type" style="width: 100%">
                <el-option label="单选" value="单选" />
                <el-option label="多选" value="多选" />
                <el-option label="文本" value="文本" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="计分方式">
              <el-select v-model="questionForm.scoreMode" style="width: 100%">
                <el-option label="计分" value="计分" />
                <el-option label="非计分" value="非计分" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="分值">
              <el-input v-model.number="questionForm.maxScore" type="number" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="排序">
              <el-input v-model.number="questionForm.sortOrder" type="number" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item v-if="questionForm.type !== '文本'" label="选项（普通人填写方式）">
          <el-input
            v-model="questionForm.optionsText"
            type="textarea"
            :rows="5"
            placeholder="A. 很好 | 睡眠充足 | 10; B. 一般 | 偶尔失眠 | 6; C. 较差 | 经常失眠 | 3"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="questionDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleQuestionSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.assessment-page {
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
  grid-template-columns: repeat(2, minmax(0, 1fr));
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

.detail-summary {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
  margin-bottom: 18px;
}

.summary-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 18px 16px;
  border: 1px solid #e5e7eb;
  border-radius: 12px;
  background: linear-gradient(135deg, #f8fafc, #eef2ff);
}

.summary-item span {
  color: #64748b;
  font-size: 12px;
}

.summary-item strong {
  color: #0f172a;
  font-size: 28px;
}

.detail-toolbar {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 12px;
}

.question-card-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.question-info-card {
  border: 1px solid #e5e7eb;
  border-radius: 14px;
  background: linear-gradient(135deg, #ffffff, #f8fafc);
  padding: 16px 18px;
  box-shadow: 0 8px 18px rgba(15, 23, 42, 0.04);
}

.question-card-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.question-card-index {
  font-size: 14px;
  font-weight: 700;
  color: #1f2937;
}

.question-card-tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.question-card-content {
  font-size: 15px;
  line-height: 1.7;
  color: #0f172a;
  margin-bottom: 12px;
  white-space: pre-wrap;
}

.question-card-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 18px;
  color: #64748b;
  font-size: 13px;
  margin-bottom: 12px;
}

.question-card-actions {
  display: flex;
  gap: 8px;
  justify-content: flex-end;
}
</style>
