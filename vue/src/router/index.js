import { createRouter, createWebHistory } from 'vue-router'
import { adminRoutes, guardAdminRoute } from './admin'
import { userRoutes, guardUserRoute } from './user'

const routes = [...userRoutes, ...adminRoutes, { path: '/:pathMatch(.*)*', redirect: '/home' }]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach((to, from, next) => {
  if (to.path.startsWith('/admin')) {
    guardAdminRoute(to, from, next)
    return
  }

  guardUserRoute(to, from, next)
})

export default router
