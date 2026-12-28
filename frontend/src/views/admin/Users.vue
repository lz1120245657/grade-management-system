<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>用户管理</h2>
        <p class="sub">统一管理系统的登录账号（管理员、教师、学生），可停用 / 启用账号或重置登录密码</p>
      </div>
    </div>

    <div class="card">
      <div class="toolbar">
        <el-input v-model="query.keyword" placeholder="搜索账号 / 姓名 / 手机号" :prefix-icon="Search" clearable @keyup.enter="search" @clear="search" />
        <el-select v-model="query.role" placeholder="全部角色" clearable style="width: 150px" @change="search">
          <el-option label="教务管理员" value="ADMIN" />
          <el-option label="任课教师" value="TEACHER" />
          <el-option label="学生" value="STUDENT" />
        </el-select>
        <el-select v-model="query.status" placeholder="账号状态" clearable style="width: 130px" @change="search">
          <el-option label="启用" :value="1" />
          <el-option label="停用" :value="0" />
        </el-select>
        <el-button :icon="Search" @click="search">查询</el-button>
        <div class="spacer"></div>
        <span class="muted">共 {{ total }} 个账号</span>
      </div>

      <el-table v-loading="loading" :data="list" stripe style="width: 100%">
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="username" label="登录账号" width="118">
          <template #default="{ row }"><span class="num" style="font-weight: 600; color: var(--c-ink)">{{ row.username }}</span></template>
        </el-table-column>
        <el-table-column prop="realName" label="姓名" width="96" />
        <el-table-column label="角色" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="roleTag(row.role)" effect="light" size="small" round>{{ ROLE_LABEL[row.role] || row.role }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" width="124">
          <template #default="{ row }">{{ row.phone || '—' }}</template>
        </el-table-column>
        <el-table-column prop="email" label="邮箱" min-width="170" show-overflow-tooltip>
          <template #default="{ row }">{{ row.email || '—' }}</template>
        </el-table-column>
        <el-table-column label="账号状态" width="100" align="center">
          <template #default="{ row }">
            <el-switch :model-value="row.status === 1" inline-prompt active-text="启用" inactive-text="停用" @change="(val) => toggleStatus(row, val)" />
          </template>
        </el-table-column>
        <el-table-column label="最近登录" width="146">
          <template #default="{ row }">{{ fmtTime(row.lastLoginTime) }}</template>
        </el-table-column>
        <el-table-column label="创建时间" width="146">
          <template #default="{ row }">{{ fmtTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="110" fixed="right">
          <template #default="{ row }">
            <el-button link type="warning" :icon="Key" @click="resetPwd(row)">重置密码</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pager">
        <el-pagination
          v-model:current-page="query.page"
          v-model:page-size="query.size"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          background
          @size-change="load"
          @current-change="load"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Key } from '@element-plus/icons-vue'
import { pageUsers, updateUserStatus, resetUserPassword } from '../../api'
import { ROLE_LABEL, fmtTime } from '../../utils/format'
import { useUserStore } from '../../stores/user'

const userStore = useUserStore()
const list = ref([])
const total = ref(0)
const loading = ref(false)
const query = reactive({ page: 1, size: 10, keyword: '', role: null, status: null })

function roleTag(role) {
  if (role === 'ADMIN') return 'danger'
  if (role === 'TEACHER') return 'primary'
  return 'success'
}

async function load() {
  loading.value = true
  try {
    const res = await pageUsers({
      page: query.page,
      size: query.size,
      keyword: query.keyword || undefined,
      role: query.role || undefined,
      status: query.status === null || query.status === '' ? undefined : query.status
    })
    list.value = res.data.records
    total.value = Number(res.data.total)
  } catch (e) {
    // 忽略
  } finally {
    loading.value = false
  }
}

function search() {
  query.page = 1
  load()
}

function toggleStatus(row, val) {
  const target = val ? 1 : 0
  if (row.username === userStore.user?.username && target === 0) {
    ElMessage.warning('不能停用当前登录的账号')
    return
  }
  ElMessageBox.confirm(
    target === 1 ? `确定启用账号“${row.username}（${row.realName}）”吗？` : `确定停用账号“${row.username}（${row.realName}）”吗？停用后该账号将无法登录系统。`,
    target === 1 ? '启用账号' : '停用账号',
    { type: 'warning', confirmButtonText: '确定', cancelButtonText: '取消' }
  )
    .then(async () => {
      await updateUserStatus(row.id, target)
      ElMessage.success(target === 1 ? '账号已启用' : '账号已停用')
      load()
    })
    .catch(() => {})
}

function resetPwd(row) {
  ElMessageBox.confirm(`确定将账号“${row.username}（${row.realName}）”的登录密码重置为 123456 吗？`, '重置密码', {
    type: 'warning',
    confirmButtonText: '重置',
    cancelButtonText: '取消'
  })
    .then(async () => {
      await resetUserPassword(row.id)
      ElMessage.success('密码已重置为 123456')
    })
    .catch(() => {})
}

onMounted(load)
</script>