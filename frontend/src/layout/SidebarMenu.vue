<template>
  <div class="side">
    <div class="side-brand" @click="goHome">
      <div class="logo">
        <el-icon :size="22"><School /></el-icon>
      </div>
      <div class="brand-text">
        <div class="bn">成绩管理系统</div>
        <div class="be">Grade Management</div>
      </div>
    </div>

    <el-scrollbar class="side-scroll">
      <el-menu :key="menuKey" :default-active="activePath" :default-openeds="openeds" router class="side-menu" @select="onSelect">
        <template v-for="m in menus" :key="m.path || m.group">
          <el-sub-menu v-if="m.children" :index="m.group">
            <template #title>
              <el-icon><component :is="m.icon" /></el-icon>
              <span>{{ m.group }}</span>
            </template>
            <el-menu-item v-for="c in m.children" :key="c.path" :index="c.path">
              <el-icon><component :is="c.icon" /></el-icon>
              <template #title>
                <span>{{ c.title }}</span>
                <span v-if="c.badgeKey === 'pending' && pendingCount > 0" class="menu-badge">{{ pendingCount }}</span>
              </template>
            </el-menu-item>
          </el-sub-menu>
          <el-menu-item v-else :index="m.path">
            <el-icon><component :is="m.icon" /></el-icon>
            <template #title>
              <span>{{ m.title }}</span>
              <span v-if="m.badgeKey === 'pending' && pendingCount > 0" class="menu-badge">{{ pendingCount }}</span>
            </template>
          </el-menu-item>
        </template>
      </el-menu>
    </el-scrollbar>

    <div class="side-foot">
      <div class="sf-line">江西理工大学 · 工业软件学院</div>
      <div class="sf-sub">Java Web 应用课程设计 · v1.0.0</div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { homePathByRole } from '../utils/format'

const props = defineProps({
  menus: { type: Array, default: () => [] },
  pendingCount: { type: Number, default: 0 }
})
const emit = defineEmits(['navigate'])

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const activePath = computed(() => {
  if (route.meta.activeMenu) return route.meta.activeMenu
  return route.path
})

const openeds = computed(() => {
  const groups = []
  props.menus.forEach((m) => {
    if (m.children && m.children.some((c) => c.path === activePath.value)) {
      groups.push(m.group)
    }
  })
  return groups
})

// 当激活路由所属分组变化时重新渲染菜单，保证当前项所在分组处于展开状态
const menuKey = computed(() => openeds.value.join('|') || 'root')

function onSelect() {
  emit('navigate')
}

function goHome() {
  router.push(homePathByRole(userStore.role))
  emit('navigate')
}
</script>

<style scoped>
.side {
  height: 100%;
  display: flex;
  flex-direction: column;
  background: linear-gradient(180deg, #0f1a36 0%, #13224a 55%, #16295c 100%);
  color: #fff;
  overflow: hidden;
}

.side-brand {
  display: flex;
  align-items: center;
  gap: 11px;
  padding: 20px 18px 16px;
  cursor: pointer;
  flex-shrink: 0;
}
.logo {
  width: 40px;
  height: 40px;
  border-radius: 11px;
  background: linear-gradient(135deg, #5b86ff, #3d6df2);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8px 18px rgba(6, 15, 45, 0.5);
  flex-shrink: 0;
}
.bn {
  font-size: 16.5px;
  font-weight: 700;
  letter-spacing: 1px;
  white-space: nowrap;
}
.be {
  font-size: 10px;
  letter-spacing: 1.2px;
  color: rgba(214, 224, 248, 0.5);
  text-transform: uppercase;
  margin-top: 2px;
  white-space: nowrap;
}

.side-scroll {
  flex: 1;
  min-height: 0;
}

.side-menu {
  border-right: none;
  background: transparent;
  padding: 6px 10px 12px;
}

.side-menu :deep(.el-menu-item),
.side-menu :deep(.el-sub-menu__title) {
  height: 44px;
  line-height: 44px;
  border-radius: 10px;
  margin: 3px 0;
  color: rgba(214, 224, 248, 0.72);
  font-size: 14px;
  transition: all 0.16s ease;
}

.side-menu :deep(.el-menu-item:hover),
.side-menu :deep(.el-sub-menu__title:hover) {
  background: rgba(255, 255, 255, 0.07);
  color: #fff;
}

.side-menu :deep(.el-menu-item.is-active) {
  background: linear-gradient(90deg, #3d6df2, #5b86ff);
  color: #fff;
  font-weight: 600;
  box-shadow: 0 8px 18px rgba(23, 55, 160, 0.45);
}

.side-menu :deep(.el-sub-menu .el-menu) {
  background: transparent;
}

.side-menu :deep(.el-sub-menu .el-menu-item) {
  padding-left: 40px !important;
  min-width: 0;
}

.side-menu :deep(.el-sub-menu__icon-arrow) {
  color: inherit;
}

.menu-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 18px;
  height: 18px;
  padding: 0 5px;
  margin-left: 8px;
  border-radius: 9px;
  background: #ff6b6b;
  color: #fff;
  font-size: 11px;
  font-weight: 700;
  line-height: 1;
  vertical-align: 1px;
}

.side-foot {
  flex-shrink: 0;
  padding: 12px 18px 16px;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
  background: rgba(6, 13, 32, 0.25);
}
.sf-line {
  font-size: 11.5px;
  color: rgba(214, 224, 248, 0.62);
  letter-spacing: 0.3px;
}
.sf-sub {
  font-size: 10.5px;
  color: rgba(214, 224, 248, 0.38);
  margin-top: 3px;
}
</style>