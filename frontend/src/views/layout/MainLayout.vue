<template>
  <el-container class="layout">
    <el-aside width="232px" class="sidebar">
      <div class="brand">学生信息管理系统</div>
      <el-menu router :default-active="$route.path" class="menu">
        <el-menu-item v-for="item in menus" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.label }}</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="topbar">
        <div>
          <strong>{{ auth.user?.realName }}</strong>
          <span class="role">{{ roleText }}</span>
        </div>
        <el-button :icon="SwitchButton" @click="handleLogout">退出登录</el-button>
      </el-header>
      <el-main class="content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../../stores/auth'
import { DataBoard, Document, Notebook, OfficeBuilding, Reading, SwitchButton, Tickets, User } from '@element-plus/icons-vue'

const auth = useAuthStore()
const router = useRouter()

const allMenus = [
  { path: '/dashboard', label: '系统概览', icon: DataBoard, roles: ['ADMIN'] },
  { path: '/dashboard', label: '教学概览', icon: DataBoard, roles: ['TEACHER'] },
  { path: '/dashboard', label: '学习首页', icon: DataBoard, roles: ['STUDENT'] },
  { path: '/students', label: '学生管理', icon: User, roles: ['ADMIN'] },
  { path: '/students', label: '学生查询', icon: User, roles: ['TEACHER'] },
  { path: '/students', label: '个人信息', icon: User, roles: ['STUDENT'] },
  { path: '/classes', label: '班级管理', icon: OfficeBuilding, roles: ['ADMIN'] },
  { path: '/classes', label: '班级信息', icon: OfficeBuilding, roles: ['TEACHER'] },
  { path: '/courses', label: '课程管理', icon: Reading, roles: ['ADMIN'] },
  { path: '/courses', label: '授课课程', icon: Reading, roles: ['TEACHER'] },
  { path: '/courses', label: '我的课程', icon: Reading, roles: ['STUDENT'] },
  { path: '/scores', label: '成绩管理', icon: Notebook, roles: ['ADMIN'] },
  { path: '/scores', label: '成绩录入', icon: Notebook, roles: ['TEACHER'] },
  { path: '/scores', label: '我的成绩', icon: Notebook, roles: ['STUDENT'] },
  { path: '/users', label: '用户管理', icon: Tickets, roles: ['ADMIN'] },
  { path: '/logs', label: '操作日志', icon: Document, roles: ['ADMIN'] },
]

const menus = computed(() => allMenus.filter((item) => !item.roles || item.roles.includes(auth.role)))
const roleText = computed(() => ({ ADMIN: '管理员', TEACHER: '教师', STUDENT: '学生' }[auth.role] || ''))

async function handleLogout() {
  await auth.logout()
  router.push('/login')
}
</script>

<style scoped>
.layout {
  min-height: 100vh;
}

.sidebar {
  background: #18202f;
  color: #fff;
}

.brand {
  height: 64px;
  display: flex;
  align-items: center;
  padding: 0 20px;
  font-size: 18px;
  font-weight: 700;
}

.menu {
  border-right: 0;
  background: transparent;
}

.menu :deep(.el-menu-item) {
  color: #cbd5e1;
}

.menu :deep(.el-menu-item.is-active),
.menu :deep(.el-menu-item:hover) {
  color: #fff;
  background: #2563eb;
}

.topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid #e5eaf3;
  background: #fff;
}

.role {
  margin-left: 10px;
  color: #667085;
}

.content {
  padding: 22px;
}
</style>
