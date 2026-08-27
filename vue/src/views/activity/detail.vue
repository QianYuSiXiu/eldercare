<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast } from 'vant'
import { cancelActivityRegistration, getActivityDetail, listMyActivities, registerActivity } from '@/api/activity'

const route = useRoute()
const router = useRouter()
const activity = ref({})
const registrationInfo = ref(null)
const loading = ref(false)
const canceling = ref(false)

const isMyActivity = computed(() => route.path.startsWith('/activity/my/'))
const registrationStatus = computed(() => registrationInfo.value?.checkInStatus || '未报名')

function formatTime(value) {
 if (!value) return '待定'
 return new Date(value).toLocaleString('zh-CN', {
   month: 'short',
   day: 'numeric',
   hour: '2-digit',
   minute: '2-digit',
 })
}

async function loadMyRegistrationMeta(activityId) {
 if (!activityId) return
 try {
   const result = await listMyActivities()
   const match = Array.isArray(result)
     ? result.find(item => String(item.activityId ?? item.id) === String(activityId))
     : null
   registrationInfo.value = match || null
 } catch (error) {
   console.error('loadMyRegistrationMeta error:', error)
   registrationInfo.value = null
 }
}

async function loadDetail() {
 try {
   const result = await getActivityDetail(route.params.id)
   activity.value = result || {}
   if (isMyActivity.value) {
     await loadMyRegistrationMeta(route.params.id)
   }
 } catch (error) {
   console.error(error)
   showToast(error?.response?.data?.message || '活动信息加载失败')
 }
}

async function handleRegister() {
 if (loading.value) return
 loading.value = true
 try {
   await registerActivity(route.params.id)
   showToast('报名成功')
   await loadDetail()
 } catch (error) {
   console.error(error)
   const message = error?.response?.data?.message || error?.message || '报名失败'
   showToast(message)
 } finally {
   loading.value = false
 }
}

async function handleCancel() {
 if (canceling.value) return
 canceling.value = true
 try {
   await cancelActivityRegistration(route.params.id)
   showToast('已取消报名')
   registrationInfo.value = null
   await loadDetail()
 } catch (error) {
   console.error(error)
   const message = error?.response?.data?.message || error?.message || '取消报名失败'
   showToast(message)
 } finally {
   canceling.value = false
 }
}

onMounted(() => {
 loadDetail()
})
</script>

<template>
 <div class="page-container">
   <div class="page-header">
     <h2>{{ isMyActivity ? '我的活动详情' : '活动详情' }}</h2>
     <van-button size="small" type="primary" @click="isMyActivity ? router.push('/activity/my') : router.push('/activity')">{{ isMyActivity ? '返回我的活动' : '返回列表' }}</van-button>
   </div>

   <div v-if="activity && activity.id" class="panel" style="overflow: hidden; background: #fff;">
     <img :src="activity.coverUrl || 'https://img.yzcdn.cn/vant/ipad.jpeg'" style="width: 100%; height: 200px; object-fit: cover; display: block;" />
     <div style="padding: 18px 16px 20px;">
       <div style="display: flex; justify-content: space-between; align-items: center; gap: 10px; margin-bottom: 12px;">
         <h3 style="margin: 0; font-size: 22px;">{{ activity.title || '活动名称' }}</h3>
         <van-tag plain type="primary">{{ activity.currentParticipants || 0 }}/{{ activity.maxParticipants || 0 }}</van-tag>
       </div>

       <div style="display: grid; gap: 8px; color: #5d6b85; font-size: 13px; line-height: 1.8;">
         <div>报名时间：{{ formatTime(activity.registrationStartTime) }} - {{ formatTime(activity.registrationEndTime) }}</div>
         <div>活动时间：{{ formatTime(activity.activityStartTime) }} - {{ formatTime(activity.activityEndTime) }}</div>
         <div>状态：{{ activity.status || '可报名' }}</div>
       </div>

       <div v-if="isMyActivity" style="margin-top: 18px; background: #f5f7ff; border-radius: 12px; padding: 12px 14px; color: #2f4665;">
         <div style="font-size: 12px; color: #6b7a90; margin-bottom: 6px;">我的报名状态</div>
         <div style="display: flex; justify-content: space-between; gap: 10px; align-items: center;">
           <span>报名状态：<strong>{{ registrationInfo ? '已报名' : '未报名' }}</strong></span>
           <van-tag :type="registrationInfo ? 'success' : 'default'">{{ registrationStatus }}</van-tag>
         </div>
       </div>

       <div style="margin-top: 18px; line-height: 1.8; color: #334155;">
         {{ activity.content || '活动内容暂未完善。' }}
       </div>

       <div v-if="isMyActivity" style="margin-top: 22px; display: grid; gap: 12px;">
         <van-button v-if="registrationInfo" plain type="danger" block :loading="canceling" @click="handleCancel">取消报名</van-button>
         <van-button v-else round block type="primary" @click="router.push(`/activity/${route.params.id}`)">查看公开详情</van-button>
       </div>

       <div v-else style="margin-top: 22px;">
         <van-button round block type="primary" :loading="loading" @click="handleRegister">立即报名</van-button>
       </div>
     </div>
   </div>

   <div v-else class="empty-state">活动信息加载中...</div>
 </div>
</template>
