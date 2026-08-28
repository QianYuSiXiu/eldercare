import { createRouter, createWebHashHistory } from 'vue-router'
import { adminRoutes, guardAdminRoute } from './admin'
import { userRoutes, guardUserRoute } from './user'

const routes = [...userRoutes, ...adminRoutes, { path: '/:pathMatch(.*)*', redirect: '/home' }]

const router = createRouter({
  // Hybrid 关键：改用 Hash 模式（URL 形如 file:///android_asset/index.html#/home）。
  // History 模式依赖 Web 服务器对任意路径都返回 index.html，
  // 而 Android 本地 file:// 协议没有服务器，刷新/直达子路由会 404 白屏；
  // Hash 模式的路径写在 # 之后，完全由浏览器前端接管，不触发文件系统请求，天然稳定。
  history: createWebHashHistory(),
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
