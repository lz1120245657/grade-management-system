<template>
  <div class="app-shell">
    <!-- 桌面端侧边栏 -->
    <aside class="app-sidebar">
      <SidebarMenu :menus="menus" :pending-count="pendingCount" />
    </aside>

    <!-- 移动端抽屉菜单 -->
    <el-drawer v-model="drawer" direction="ltr" size="248px" :with-header="false" class="mobile-drawer">
      <SidebarMenu :menus="menus" :pending-count="pendingCount" @navigate="drawer = false" />
    </el-drawer>

    <div class="app-body">
      <header class="app-header">
        <div class="h-left">
          <button class="hamburger" type="button" aria-label="打开菜单" @click="drawer = true">
            <el-icon :size="20"><Expand /></el-icon>
          </button>
          <div class="crumb">
            <span class="crumb-parent">{{ roleLabel }}</span>
            <span class="sep">/</span>
            <span class="crumb-cur">{{ route.meta.title || '工作台' }}</span>
          </div>
        </div>

        <div class="h-right">
          <div class="h-date hide-sm">
            <el-icon><Calendar /></el-icon>
            <span>{{ today }}</span>
          </div>
          <el-dropdown trigger="click" @command="onCommand">
            <div class="user-chip">
              <div class="avatar">{{ initial }}</div>
              <div class="u-meta hide-sm">
                <div class="u-name">{{ userStore.displayName }}</div>
                <div class="u-role">{{ roleLabel }}</div>
              </div>
              <el-icon class="arrow hide-sm"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>个人中心
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <main class="app-main">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" :key="route.fullPath" />
          </transition>
        </router-view>
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox, ElMessage } from 'element-plus'
import { Expand, ArrowDown, User, SwitchButton, Calendar } from '@element-plus/icons-vue'
import SidebarMenu from './SidebarMenu.vue'
import { useUserStore } from '../stores/user'
import { ROLE_LABEL } from '../utils/format'
import { adminDashboard } from '../api'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const drawer = ref(false)
const pendingCount = ref(0)

const roleLabel = computed(() => ROLE_LABEL[userStore.role] || '用户')
const initial = computed(() => (userStore.displayName || '用').slice(0, 1))

const today = computed(() => {
  const d = new Date()
  const weeks = ['日', '一', '二', '三', '四', '五', '六']
  return `${d.getFullYear()}年${String(d.getMonth() + 1).padStart(2, '0')}月${String(d.getDate()).padStart(2, '0')}日 星期${weeks[d.getDay()]}`
})

const menus = computed(() => {
  const role = userStore.role
  if (role === 'ADMIN') {
    return [
      { path: '/admin/dashboard', title: '数据看板', icon: 'Odometer' },
      {
        group: '教务基础',
        icon: 'School',
        children: [
          { path: '/admin/departments', title: '学院管理', icon: 'OfficeBuilding' },
          { path: '/admin/majors', title: '专业管理', icon: 'Reading' },
          { path: '/admin/classes', title: '班级管理', icon: 'Collection' },
          { path: '/admin/students', title: '学生管理', icon: 'User' },
          { path: '/admin/teachers', title: '教师管理', icon: 'Avatar' },
          { path: '/admin/courses', title: '课程管理', icon: 'Notebook' },
          { path: '/admin/semesters', title: '学期管理', icon: 'Calendar' }
        ]
      },
      {
        group: '教学运行',
        icon: 'DataBoard',
        children: [
          { path: '/admin/offerings', title: '教学班管理', icon: 'Grid' },
          { path: '/admin/review', title: '成绩审核', icon: 'DocumentChecked', badgeKey: 'pending' },
          { path: '/admin/grades', title: '成绩查询', icon: 'Search' }
        ]
      },
      {
        group: '系统管理',
        icon: 'Setting',
        children: [
          { path: '/admin/users', title: '用户管理', icon: 'Key' },
          { path: '/admin/notices', title: '公告管理', icon: 'Bell' },
          { path: '/admin/logs', title: '操作日志', icon: 'Tickets' }
        ]
      },
      { path: '/profile', title: '个人中心', icon: 'User' }
    ]
  }
  if (role === 'TEACHER') {
    return [
      { path: '/teacher/dashboard', title: '工作台', icon: 'Odometer' },
      { path: '/teacher/offerings', title: '我的教学班', icon: 'Notebook' },
      { path: '/teacher/notices', title: '通知公告', icon: 'Bell' },
      { path: '/profile', title: '个人中心', icon: 'User' }
    ]
  }
  return [
    { path: '/student/overview', title: '成绩概览', icon: 'Odometer' },
    { path: '/student/grades', title: '我的成绩', icon: 'Notebook' },
    { path: '/student/transcript', title: '电子成绩单', icon: 'Document' },
    { path: '/student/notices', title: '通知公告', icon: 'Bell' },
    { path: '/profile', title: '个人中心', icon: 'User' }
  ]
})

async function loadPending() {
  if (userStore.role !== 'ADMIN') return
  try {
    const res = await adminDashboard({})
    pendingCount.value = res.data?.pendingReviewCount || 0
  } catch (e) {
    // 忽略
  }
}

function onCommand(cmd) {
  if (cmd === 'profile') {
    router.push('/profile')
  } else if (cmd === 'logout') {
    ElMessageBox.confirm('确定要退出当前账号吗？', '退出登录', {
      confirmButtonText: '退出登录',
      cancelButtonText: '取消',
      type: 'warning'
    })
      .then(() => {
        userStore.logout()
        ElMessage.success('已安全退出')
        router.push('/login')
      })
      .catch(() => {})
  }
}

watch(() => route.fullPath, () => loadPending())
onMounted(loadPending)
</script>

<style>
/* 布局骨架（非 scoped 以便打印样式覆盖） */
.app-shell {
  display: flex;
  height: 100vh;
  overflow: hidden;
}

.app-sidebar {
  width: 232px;
  flex-shrink: 0;
  height: 100%;
}

.app-body {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  height: 100%;
}

.app-header {
  height: 62px;
  flex-shrink: 0;
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: saturate(1.4) blur(8px);
  border-bottom: 1px solid var(--c-border);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  gap: 12px;
  z-index: 5;
}

.app-main {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  padding: 22px 24px 34px;
}

.mobile-drawer .el-drawer__body {
  padding: 0;
  background: #101b36;
}
</style>

<style scoped>
.h-left {
  display: flex;
  align-items: center;
  gap: 12px;
  min-width: 0;
}

.hamburger {
  display: none;
  width: 38px;
  height: 38px;
  border: 1px solid var(--c-border);
  background: #fff;
  border-radius: 10px;
  color: var(--c-text);
  align-items: center;
  justify-content: center;
  cursor: pointer;
  flex-shrink: 0;
}

.crumb {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14.5px;
  white-space: nowrap;
  overflow: hidden;
}
.crumb-parent {
  color: var(--c-muted);
}
.crumb .sep {
  color: #c3cbdb;
}
.crumb-cur {
  font-weight: 700;
  color: var(--c-ink);
  font-size: 15.5px;
}

.h-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.h-date {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: var(--c-muted);
  padding: 6px 12px;
  border-radius: 999px;
  background: #f4f6fb;
}

.user-chip {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 5px 10px 5px 6px;
  border-radius: 999px;
  cursor: pointer;
  transition: background 0.15s ease;
  outline: none;
}
.user-chip:hover {
  background: #f2f5fc;
}
.avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: linear-gradient(135deg, #5b86ff, #3d6df2);
  color: #fff;
  font-weight: 700;
  font-size: 15px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 10px rgba(61, 109, 242, 0.3);
  flex-shrink: 0;
}
.u-meta {
  line-height: 1.25;
}
.u-name {
  font-size: 13.5px;
  font-weight: 600;
  color: var(--c-ink);
  max-width: 96px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.u-role {
  font-size: 11.5px;
  color: var(--c-muted);
}
.arrow {
  color: #9aa4b8;
  font-size: 12px;
}

@media (max-width: 900px) {
  .app-sidebar {
    display: none;
  }
  .hamburger {
    display: inline-flex;
  }
  .app-header {
    padding: 0 14px;
    height: 56px;
  }
  .app-main {
    padding: 14px 12px 26px;
  }
  .h-right {
    gap: 6px;
  }
}
</style>