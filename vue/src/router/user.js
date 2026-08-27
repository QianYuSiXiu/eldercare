import { useUserStore } from '@/stores/user'

export const userRoutes = [
  {
    path: '/login',
    component: () => import('@/views/login/index.vue'),
    meta: { public: true },
  },
  {
    path: '/register',
    component: () => import('@/views/login/register.vue'),
    meta: { public: true },
  },
  {
    path: '/reset-password',
    component: () => import('@/views/login/reset-password.vue'),
    meta: { public: true },
  },
  {
    path: '/',
    component: () => import('@/views/layout/index.vue'),
    redirect: '/home',
    children: [
      { path: 'home', component: () => import('@/views/home/index.vue'), meta: { title: '首页' } },
      { path: 'health', component: () => import('@/views/health/index.vue'), meta: { title: '健康中心' } },
      { path: 'health/record', component: () => import('@/views/health/record.vue'), meta: { title: '健康打卡' } },
      { path: 'health/history', component: () => import('@/views/health/history.vue'), meta: { title: '健康记录' } },
      { path: 'health/trend', component: () => import('@/views/health/trend.vue'), meta: { title: '健康趋势' } },
      { path: 'appointment', component: () => import('@/views/appointment/index.vue'), meta: { title: '体检预约' } },
      { path: 'appointment/my', component: () => import('@/views/appointment/my-appointments.vue'), meta: { title: '我的预约' } },
      { path: 'activity', component: () => import('@/views/activity/list.vue'), meta: { title: '社区活动' } },
      { path: 'activity/my', component: () => import('@/views/activity/my-activities.vue'), meta: { title: '我的活动' } },
      { path: 'activity/my/:id', component: () => import('@/views/activity/detail.vue'), meta: { title: '我的活动详情' } },
      { path: 'activity/:id', component: () => import('@/views/activity/detail.vue'), meta: { title: '活动详情' } },
      { path: 'assessment', component: () => import('@/views/assessment/index.vue'), meta: { title: '健康评测' } },
      { path: 'chat', component: () => import('@/views/chat/index.vue'), meta: { title: 'AI 健康助手' } },
      { path: 'ai-health', component: () => import('@/views/ai/health.vue'), meta: { title: 'AI 健康分析' } },
      { path: 'messages', component: () => import('@/views/message/index.vue'), meta: { title: '消息中心' } },
      { path: 'user', component: () => import('@/views/user/index.vue'), meta: { title: '个人中心' } },
      { path: 'user/profile', component: () => import('@/views/user/profile.vue'), meta: { title: '个人档案' } },
      { path: 'user/password', component: () => import('@/views/user/password.vue'), meta: { title: '修改密码' } },
      { path: 'user/points', component: () => import('@/views/user/points.vue'), meta: { title: '积分明细' } },
    ],
  },
]

export function guardUserRoute(to, from, next) {
  const userStore = useUserStore()

  if (to.meta.public) {
    next()
    return
  }

  if (!userStore.accessToken) {
    next('/login')
    return
  }

  next()
}
