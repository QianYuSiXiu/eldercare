<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElContainer, ElAside, ElMain, ElHeader, ElMenu, ElMenuItem, ElDropdown, ElDropdownMenu, ElDropdownItem } from 'element-plus'
import { logout as logoutApi } from '@/api/auth'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const menuItems = [
  { path: '/admin/dashboard', label: 'Dashboard', icon: 'House' },
  { path: '/admin/members', label: '会员管理', icon: 'User' },
  { path: '/admin/health-record', label: '健康档案', icon: 'Document' },
  { path: '/admin/appointment', label: '体检管理', icon: 'Calendar' },
  { path: '/admin/assessment', label: '评测管理', icon: 'List' },
  { path: '/admin/activity', label: '活动管理', icon: 'Star' },
  { path: '/admin/message', label: '消息管理', icon: 'Bell' },
  { path: '/admin/config', label: '系统配置', icon: 'Setting' },
]

const activePath = computed(() => route.path)

async function handleLogout() {
  try {
    await logoutApi()
  } catch (error) {
    console.warn('退出登录失败', error)
  } finally {
    userStore.clearAuth()
    router.replace('/admin/login')
  }
}
</script>

<template>
  <el-container class="admin-layout">
    <el-aside width="220px" class="admin-sidebar">
      <div class="brand-wrap">
        <div class="brand-mark">E</div>
        <div>
          <div class="brand-title">养老院后台</div>
          <div class="brand-subtitle">Admin Console</div>
        </div>
      </div>

      <el-menu :default-active="activePath" :router="true" class="admin-menu" unique-opened>
        <el-menu-item v-for="item in menuItems" :key="item.path" :index="item.path">
          <span>{{ item.label }}</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container class="admin-main-panel">
      <el-header class="admin-header">
        <div class="header-left">
          <span class="title">运营管理中心</span>
        </div>
        <div class="header-right">
          <span class="user-name">{{ userStore.userInfo?.realName || userStore.userInfo?.name || '管理员' }}</span>
          <el-dropdown trigger="click">
            <span class="dropdown-trigger">操作</span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="router.push('/admin/dashboard')">首页</el-dropdown-item>
                <el-dropdown-item divided @click="handleLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="admin-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped>
.admin-layout {
  width: 100%;
  min-height: 100vh;
  background: #f5f7fb;
}

.admin-sidebar {
  width: 250px !important;
  background: linear-gradient(180deg, #1e2a49 0%, #16233e 100%);
  color: #fff;
}

.brand-wrap {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 22px 18px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.brand-mark {
  width: 38px;
  height: 38px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #5ea7ff, #7a6cff);
  font-weight: 700;
}

.brand-title {
  font-size: 18px;
  font-weight: 700;
}

.brand-subtitle {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.7);
}

.admin-menu {
  background: transparent;
  border-right: none;
  padding-top: 12px;
}

.admin-menu :deep(.el-menu-item) {
  color: rgba(255, 255, 255, 0.8);
  background: transparent;
  border-left: 3px solid transparent;
  margin: 6px 12px;
  border-radius: 10px;
}

.admin-menu :deep(.el-menu-item.is-active) {
  background: rgba(94, 167, 255, 0.18);
  color: #fff;
  border-left-color: #7dc5ff;
}

.admin-main-panel {
  display: flex;
  flex-direction: column;
}

.admin-header {
  background: #fff;
  border-bottom: 1px solid #e5e7eb;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 32px;
}

.header-left .title {
  font-size: 24px;
  font-weight: 700;
  color: #1f2937;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 14px;
}

.user-name {
  font-weight: 600;
  color: #374151;
}

.dropdown-trigger {
  cursor: pointer;
  color: #4b5563;
}

.admin-content {
  padding: 24px;
  min-width: 0;
}

@media (min-width: 1200px) {
  .admin-content {
    padding: 32px 36px;
  }

  .admin-header {
    padding: 0 36px;
    height: 72px;
  }
}
</style>
