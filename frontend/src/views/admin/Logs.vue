<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>操作日志</h2>
        <p class="sub">系统自动记录关键业务操作（成绩提交、审核、撤回、基础数据维护、账号管理等），便于审计追溯</p>
      </div>
    </div>

    <div class="card">
      <div class="toolbar">
        <el-input v-model="query.keyword" placeholder="搜索操作人 / 操作内容 / 详情" :prefix-icon="Search" clearable @keyup.enter="search" @clear="search" />
        <el-select v-model="query.module" placeholder="全部模块" clearable style="width: 160px" @change="search">
          <el-option v-for="m in modules" :key="m" :label="m" :value="m" />
        </el-select>
        <el-button :icon="Search" @click="search">查询</el-button>
        <div class="spacer"></div>
        <span class="muted">共 {{ total }} 条日志</span>
      </div>

      <el-table v-loading="loading" :data="list" stripe style="width: 100%">
        <el-table-column label="操作时间" width="150">
          <template #default="{ row }">{{ fmtTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作人" width="130">
          <template #default="{ row }">
            <div class="cell-main">{{ row.realName || '—' }}</div>
            <div class="cell-sub">{{ row.username }}</div>
          </template>
        </el-table-column>
        <el-table-column label="角色" width="104" align="center">
          <template #default="{ row }">
            <el-tag :type="row.role === 'ADMIN' ? 'danger' : row.role === 'TEACHER' ? 'primary' : 'success'" effect="light" size="small" round>
              {{ ROLE_LABEL[row.role] || row.role }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="模块" width="120" align="center">
          <template #default="{ row }">
            <el-tag type="info" effect="plain" size="small" round>{{ row.module }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="action" label="操作" width="130" />
        <el-table-column prop="detail" label="操作详情" min-width="260" show-overflow-tooltip>
          <template #default="{ row }">{{ row.detail || '—' }}</template>
        </el-table-column>
        <el-table-column prop="ip" label="来源 IP" width="130" />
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
import { Search } from '@element-plus/icons-vue'
import { pageLogs } from '../../api'
import { ROLE_LABEL, fmtTime } from '../../utils/format'

const list = ref([])
const total = ref(0)
const loading = ref(false)
const modules = ['学院管理', '专业管理', '班级管理', '学生管理', '教师管理', '课程管理', '学期管理', '教学班管理', '成绩管理', '成绩审核', '公告管理', '用户管理']
const query = reactive({ page: 1, size: 10, keyword: '', module: null })

async function load() {
  loading.value = true
  try {
    const res = await pageLogs({
      page: query.page,
      size: query.size,
      keyword: query.keyword || undefined,
      module: query.module || undefined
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

onMounted(load)
</script>

<style scoped>
.cell-main {
  font-weight: 600;
  color: var(--c-ink);
  line-height: 1.4;
}
.cell-sub {
  font-size: 12px;
  color: var(--c-muted);
  line-height: 1.4;
}
</style>