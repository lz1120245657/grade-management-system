<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>成绩查询</h2>
        <p class="sub">按学期、学院、课程、教师、班级、成绩状态与关键字组合检索全校成绩记录，支持查看审核意见</p>
      </div>
    </div>

    <div class="card">
      <div class="toolbar">
        <el-select v-model="query.semesterId" placeholder="全部学期" clearable style="width: 200px" @change="search">
          <el-option v-for="s in semesters" :key="s.id" :label="s.name" :value="s.id" />
        </el-select>
        <el-select v-model="query.deptId" placeholder="全部学院" clearable @change="search">
          <el-option v-for="d in depts" :key="d.id" :label="d.deptName" :value="d.id" />
        </el-select>
        <el-select v-model="query.courseId" placeholder="全部课程" clearable filterable @change="search">
          <el-option v-for="c in courses" :key="c.id" :label="c.courseName" :value="c.id" />
        </el-select>
        <el-select v-model="query.teacherId" placeholder="全部教师" clearable filterable @change="search">
          <el-option v-for="t in teachers" :key="t.id" :label="t.name" :value="t.id" />
        </el-select>
        <el-select v-model="query.status" placeholder="成绩状态" clearable style="width: 125px" @change="search">
          <el-option v-for="o in GRADE_STATUS_OPTIONS" :key="o.value" :label="o.label" :value="o.value" />
        </el-select>
        <el-input v-model="query.keyword" placeholder="学号 / 姓名 / 课程 / 班级" :prefix-icon="Search" clearable @keyup.enter="search" @clear="search" />
        <el-button type="primary" :icon="Search" @click="search">查询</el-button>
        <el-button :icon="RefreshLeft" @click="reset">重置</el-button>
      </div>

      <el-table v-loading="loading" :data="list" stripe style="width: 100%">
        <el-table-column prop="semesterName" label="学期" width="168" fixed="left" />
        <el-table-column label="课程" min-width="150">
          <template #default="{ row }">
            <div class="cell-main">{{ row.courseName }}</div>
            <div class="cell-sub">{{ row.courseCode }} · {{ row.credit }} 学分</div>
          </template>
        </el-table-column>
        <el-table-column label="学生" width="150">
          <template #default="{ row }">
            <div class="cell-main">{{ row.studentName }}</div>
            <div class="cell-sub">{{ row.studentNo }} · {{ row.className }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="className" label="班级" width="100" />
        <el-table-column prop="teacherName" label="任课教师" width="96" />
        <el-table-column label="平时" width="70" align="center">
          <template #default="{ row }">{{ fmtScore(row.usualScore) }}</template>
        </el-table-column>
        <el-table-column label="期末" width="70" align="center">
          <template #default="{ row }">{{ fmtScore(row.examScore) }}</template>
        </el-table-column>
        <el-table-column label="总评" width="74" align="center">
          <template #default="{ row }">
            <span class="num" :class="{ 'fail-text': row.totalScore != null && row.totalScore < 60 }" style="font-weight: 700">{{ fmtScore(row.totalScore) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="等级" width="80" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.gradeLevel" :type="gradeLevelType(row.gradeLevel)" effect="light" size="small" round>{{ row.gradeLevel }}</el-tag>
            <span v-else class="muted">—</span>
          </template>
        </el-table-column>
        <el-table-column label="绩点" width="64" align="center">
          <template #default="{ row }">{{ row.gradePoint != null ? fmtNum(row.gradePoint, 1) : '—' }}</template>
        </el-table-column>
        <el-table-column label="状态" width="88" align="center">
          <template #default="{ row }">
            <el-tag :type="statusMeta(row.status).type" effect="light" size="small" round>{{ statusMeta(row.status).label }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reviewComment" label="审核意见" min-width="160" show-overflow-tooltip>
          <template #default="{ row }">{{ row.reviewComment || '—' }}</template>
        </el-table-column>
        <el-table-column label="更新时间" width="140">
          <template #default="{ row }">{{ fmtTime(row.updateTime) }}</template>
        </el-table-column>
      </el-table>

      <div class="pager">
        <el-pagination
          v-model:current-page="query.page"
          v-model:page-size="query.size"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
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
import { Search, RefreshLeft } from '@element-plus/icons-vue'
import { queryGrades, listSemesters, listDepartments, courseOptions, teacherOptions } from '../../api'
import { GRADE_STATUS, GRADE_STATUS_OPTIONS, fmtNum, fmtScore, fmtTime, gradeLevelType } from '../../utils/format'

const list = ref([])
const total = ref(0)
const loading = ref(false)
const semesters = ref([])
const depts = ref([])
const courses = ref([])
const teachers = ref([])

const initialQuery = () => ({ page: 1, size: 10, semesterId: null, deptId: null, courseId: null, teacherId: null, status: null, keyword: '' })
const query = reactive(initialQuery())

function statusMeta(status) {
  return GRADE_STATUS[status] || { label: '未知', type: 'info' }
}

async function load() {
  loading.value = true
  try {
    const res = await queryGrades({
      page: query.page,
      size: query.size,
      semesterId: query.semesterId || undefined,
      deptId: query.deptId || undefined,
      courseId: query.courseId || undefined,
      teacherId: query.teacherId || undefined,
      status: query.status || undefined,
      keyword: query.keyword || undefined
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

function reset() {
  Object.assign(query, initialQuery())
  load()
}

onMounted(async () => {
  try {
    const [s, d, c, t] = await Promise.all([listSemesters(), listDepartments(), courseOptions(), teacherOptions()])
    semesters.value = s.data || []
    depts.value = d.data || []
    courses.value = c.data || []
    teachers.value = t.data || []
  } catch (e) {
    // 忽略
  }
  load()
})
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
.fail-text {
  color: #ef4444;
}
</style>