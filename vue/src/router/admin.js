import { useUserStore } from '@/stores/user'

export const adminRoutes = [
  {
    path: '/admin/login',
    component: () => import('@/views/admin/Login.vue'),
    meta: { public: true, admin: true },
  },
  {
    path: '/admin',
    component: () => import('@/views/admin/AdminLayout.vue'),
    meta: { admin: true },
    children: [
      { path: '', redirect: '/admin/dashboard' },
      { path: 'dashboard', component: () => import('@/views/admin/dashboard/Dashboard.vue') },
      { path: 'members', component: () => import('@/views/admin/member/MemberList.vue') },
      { path: 'health-record', component: () => import('@/views/admin/health/HealthRecord.vue') },
      { path: 'appointment', component: () => import('@/views/admin/appointment/AppointmentList.vue') },
      { path: 'assessment', component: () => import('@/views/admin/assessment/AssessmentList.vue') },
      { path: 'activity', component: () => import('@/views/admin/activity/ActivityList.vue') },
      { path: 'message', component: () => import('@/views/admin/message/MessageList.vue') },
      { path: 'config', component: () => import('@/views/admin/config/ConfigList.vue') },
    ],
  },
]

export function guardAdminRoute(to, from, next) {
  const userStore = useUserStore()

  if (to.meta.public) {
    next()
    return
  }

  if (!userStore.accessToken) {
    next('/admin/login')
    return
  }

  const role = String(userStore.userInfo?.role || '').toUpperCase()
  if (role !== 'ADMIN') {
    next('/login')
    return
  }

  next()
}
