<script setup>
import { onMounted, reactive, ref } from 'vue'
import { showToast } from 'vant'
import { listMemberQuestionnaires, getMemberQuestionnaire, submitAssessment } from '@/api/assessment'
import { analyzeAssessment } from '@/api/ai'

const questionnaires = ref([])
const loading = ref(false)
const selectedQuestionnaire = ref(null)
const dialogVisible = ref(false)
const answerMap = reactive({})

// AI 分析结果
const aiDialogVisible = ref(false)
const aiLoading = ref(false)
const aiResult = ref(null)

onMounted(async () => {
  await loadQuestionnaires()
})

async function loadQuestionnaires() {
  try {
    const result = await listMemberQuestionnaires()
    questionnaires.value = Array.isArray(result) ? result : []
  } catch (error) {
    console.error(error)
    showToast('问卷列表加载失败')
  }
}

async function openQuestionnaire(questionnaire) {
  try {
    const detail = await getMemberQuestionnaire(questionnaire.id)
    selectedQuestionnaire.value = detail || questionnaire
    dialogVisible.value = true
    const answers = {}
    ;(selectedQuestionnaire.value.questions || []).forEach((q) => {
      answers[q.id] = ''
    })
    answerMap[selectedQuestionnaire.value.id] = answers
  } catch (error) {
    console.error(error)
    showToast('问卷详情获取失败')
  }
}

async function submitQuestionnaire(questionnaire) {
  const currentAnswers = answerMap[questionnaire.id] || {}
  const payload = {
    questionnaireId: questionnaire.id,
    answers: Object.entries(currentAnswers).map(([questionId, answer]) => ({
      questionId: Number(questionId),
      answer: typeof answer === 'string' ? answer.trim() : answer,
    })),
  }

  if (!payload.answers.length) {
    showToast('当前问卷暂无题目可提交')
    return
  }

  loading.value = true
  try {
    const submitResult = await submitAssessment(payload)
    showToast(`提交成功，规则分 ${submitResult?.ruleScore ?? '--'}`)
    await loadQuestionnaires()

    // 提交成功后触发 AI 评测分析
    if (submitResult?.id) {
      await runAiAnalysis(submitResult.id)
    }
  } catch (error) {
    console.error(error)
    showToast(error?.response?.data?.message || '提交失败')
  } finally {
    loading.value = false
  }
}

async function runAiAnalysis(assessmentId) {
  aiLoading.value = true
  aiDialogVisible.value = true
  aiResult.value = null
  try {
    aiResult.value = await analyzeAssessment(assessmentId)
  } catch (error) {
    console.error(error)
    showToast(error?.response?.data?.message || 'AI 分析失败')
    aiDialogVisible.value = false
  } finally {
    aiLoading.value = false
  }
}

function updateAnswer(questionnaireId, questionId, value) {
  if (!answerMap[questionnaireId]) answerMap[questionnaireId] = {}
  answerMap[questionnaireId][questionId] = value
}
</script>

<template>
  <div class="page-container">
    <div class="page-header">
      <h2>健康评测</h2>
      <van-tag type="primary" plain>在线测评</van-tag>
    </div>

    <div v-if="questionnaires.length" class="list-block">
      <van-card
        v-for="item in questionnaires"
        :key="item.id"
        :title="item.title || '问卷'"
        :desc="item.description || '健康评测问卷'"
      >
        <template #tags>
          <div style="display: flex; gap: 8px; flex-wrap: wrap; margin-top: 8px;">
            <van-tag plain type="primary">{{ item.totalScore || 0 }} 分</van-tag>
            <van-tag plain type="success">及格 {{ item.passScore || 60 }} 分</van-tag>
          </div>
        </template>
        <template #footer>
          <div style="display: flex; justify-content: flex-end; gap: 8px;">
            <van-button size="small" plain @click="openQuestionnaire(item)">查看详情</van-button>
            <van-button size="small" type="primary" @click="submitQuestionnaire(item)" :loading="loading">提交</van-button>
          </div>
        </template>
      </van-card>
    </div>

    <div v-else class="empty-state">暂无评测问卷</div>

    <van-dialog v-model:show="dialogVisible" title="题目详情" :show-cancel-button="false" confirm-button-text="关闭" @closed="selectedQuestionnaire = null">
      <div style="padding: 0 16px 16px; max-height: 420px; overflow-y: auto;">
        <div v-if="selectedQuestionnaire && selectedQuestionnaire.questions && selectedQuestionnaire.questions.length">
          <div v-for="(question, index) in selectedQuestionnaire.questions" :key="question.id || index" style="margin-top: 14px; border: 1px solid #edf1f7; border-radius: 12px; padding: 12px; background: #fafcff;">
            <div style="font-weight: 700; margin-bottom: 8px;">{{ index + 1 }}. {{ question.content || '题目' }}</div>
            <div v-if="question.options && question.options.length">
              <van-radio-group :model-value="answerMap[selectedQuestionnaire.id]?.[question.id] || ''" @update:model-value="value => updateAnswer(selectedQuestionnaire.id, question.id, value)">
                <van-cell-group inset>
                  <van-cell v-for="option in question.options" :key="option.text" :title="option.text" clickable @click="updateAnswer(selectedQuestionnaire.id, question.id, option.text)">
                    <template #right-icon>
                      <van-radio :name="option.text" />
                    </template>
                  </van-cell>
                </van-cell-group>
              </van-radio-group>
            </div>
            <van-field
              v-else
              :model-value="answerMap[selectedQuestionnaire.id]?.[question.id] || ''"
              type="textarea"
              rows="2"
              :placeholder="'请输入答案'"
              @update:model-value="value => updateAnswer(selectedQuestionnaire.id, question.id, value)"
            />
          </div>
        </div>
        <div v-else style="padding: 12px 0; color: #8893a7;">暂无题目</div>
      </div>
    </van-dialog>

    <!-- AI 评测分析结果 -->
    <van-dialog v-model:show="aiDialogVisible" title="AI 评测分析" :show-cancel-button="false" confirm-button-text="知道了">
      <div style="padding: 0 16px 16px; max-height: 420px; overflow-y: auto;">
        <div v-if="aiLoading" style="padding: 20px 0; text-align: center; color: #8893a7;">AI 正在分析...</div>
        <div v-else-if="aiResult">
          <div style="text-align: center; padding: 12px 0;">
            <div style="font-size: 40px; font-weight: 800; color: #4a8bff;">{{ aiResult.aiScore }}</div>
            <div style="color: #8692a6; font-size: 12px; margin-top: 4px;">AI 综合评分</div>
          </div>
          <div style="border-top: 1px solid #f0f3f8; padding-top: 12px; line-height: 1.8; color: #4b5563; white-space: pre-wrap;">{{ aiResult.aiSuggestion }}</div>
        </div>
      </div>
    </van-dialog>
  </div>
</template>
