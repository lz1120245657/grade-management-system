<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>我的成绩</h2>
        <p class="sub">查询本人各学期已发布的课程成绩，成绩须经任课教师提交、教务管理员审核发布后方可查看</p>
      </div>
      <div class="page-head-actions">
        <el-button :icon="Printer" @click="router.push('/student/transcript')">查看电子成绩单</el-button>
      </div>
    </div>

    <div class="card filter-card">
      <div class="term-bar">
        <span class="term-label">学期筛选</span>
        <div class="term-pills">
          <button type="button" class="pill" :class="{ active: semesterId === 0 }" @click="pick(0)">全部学期</button>
          <button v-for="s in semesters" :key="s.id" type="button" class="pill" :class="{ active: semesterId === s.id }" @click="pick(s.id)">
            {{ s.name }}
          </button>
        </div>
      </div>
    </div>

    <!-- 小结 -->
    <div class="card mini-card" v-if="!loading && list.length">
      <div class="mini-stats">
        <div class="ms-item">
          <div class="ms-label">课程门数</div>
          <div class="ms-value">{{ summary.count }}<small> 门</small></div>
        </div>
        <div class="ms-item">
          <div class="ms-label">加权平均分</div>
          <div class="ms-value">{{ fmtNum(summary.weightedAvg, 2) }}<small> 分</small></div>
        </div>
        <div class="ms-item">
          <div class="ms-label">平均学分绩点</div>
          <div class="ms-value accent">{{ fmtNum(summary.gpa, 2) }}</div>
        </div>
        <div class="ms-item">
          <div class="ms-label">获得学分</div>
          <div class="ms-value">{{ fmtScore(summary.earnedCredits) }}<small> / {{ fmtScore(summary.totalCredits) }}</small></div>
        </div>
        <div class="ms-item">
          <div class="ms-label">不及格课程</div>
          <div class="ms-value" :class="{ fail: summary.failCount > 0 }">{{ summary.failCount }}<small> 门</small></div>
        </div>
      </div>
    </div>

    <div class="card">
      <div class="card-title">
        <span class="t">成绩明细</span>
        <span class="muted" style="font-weight: 400; font-size: 12.5px">共 {{ list.length }} 条已发布成绩记录</span>
      </div>
      <el-table v-loading="loading" :data="list" stripe :row-class-name="rowClass" style="width: 100%">
        <el-table-column prop="semesterName" label="学期" width="176" />
        <el-table-column label="课程" min-width="190">
          <template #default="{ row }">
            <div class="cell-main">{{ row.courseName }}</div>
            <div class="cell-sub">{{ row.courseCode }}</div>
          </template>
        </el-table-column>
        <el-table-column label="课程性质" width="92" align="center">
          <template #default="{ row }">
            <el-tag :type="row.courseType === '必修' ? 'primary' : row.courseType === '选修' ? 'success' : 'warning'" effect="light" size="small" round>{{ row.courseType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="学分" width="72" align="center">
          <template #default="{ row }"><span class="num">{{ row.credit }}</span></template>
        </el-table-column>
        <el-table-column prop="teacherName" label="任课教师" width="96" />
        <el-table-column label="平时" width="74" align="center">
          <template #default="{ row }">{{ fmtScore(row.usualScore) }}</template>
        </el-table-column>
        <el-table-column label="期末" width="74" align="center">
          <template #default="{ row }">{{ fmtScore(row.examScore) }}</template>
        </el-table-column>
        <el-table-column label="总评" width="80" align="center">
          <template #default="{ row }">
            <span class="num" :class="{ 'fail-text': row.totalScore < 60 }" style="font-weight: 700; font-size: 15px">{{ fmtScore(row.totalScore) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="等级" width="86" align="center">
          <template #default="{ row }">
            <el-tag :type="gradeLevelType(row.gradeLevel)" effect="light" size="small" round>{{ row.gradeLevel }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="绩点" width="72" align="center">
          <template #default="{ row }"><span class="num" style="font-weight: 600">{{ fmtNum(row.gradePoint, 1) }}</span></template>
        </el-table-column>
        <template #empty>
          <el-empty :description="semesterId === 0 ? '暂无已发布的成绩记录' : '该学期暂无可查询的已发布成绩，成绩发布后将第一时间显示'" :image-size="84" />
        </template>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Printer } from '@element-plus/icons-vue'
import { myGrades, listSemesters } from '../../api'
import { fmtNum, fmtScore, gradeLevelType } from '../../utils/format'

const router = useRouter()
const loading = ref(false)
const list = ref([])
const semesters = ref([])
const semesterId = ref(0)

const summary = computed(() => {
  const arr = list.value
  let credits = 0
  let weighted = 0
  let gpCredit = 0
  let earned = 0
  let fail = 0
  arr.forEach((g) => {
    const c = Number(g.credit) || 0
    credits += c
    weighted += (Number(g.totalScore) || 0) * c
    gpCredit += (Number(g.gradePoint) || 0) * c
    if (Number(g.totalScore) >= 60) earned += c
    else fail += 1
  })
  return {
    count: arr.length,
    totalCredits: credits,
    earnedCredits: earned,
    weightedAvg: credits ? weighted / credits : 0,
    gpa: credits ? gpCredit / credits : 0,
    failCount: fail
  }
})

function rowClass({ row }) {
  return Number(row.totalScore) < 60 ? 'fail-row' : ''
}

async function load() {
  loading.value = true
  try {
    const res = await myGrades({ semesterId: semesterId.value || undefined })
    list.value = res.data || []
  } catch (e) {
    // 忽略
  } finally {
    loading.value = false
  }
}

function pick(id) {
  semesterId.value = id
  load()
}

onMounted(async () => {
  try {
    const res = await listSemesters()
    semesters.value = res.data || []
  } catch (e) {
    // 忽略
  }
  load()
})
</script>

<style scoped>
.filter-card {
  padding: 14px 18px;
}
.term-bar {
  display: flex;
  align-items: center;
  gap: 14px;
  flex-wrap: wrap;
}
.term-label {
  font-size: 13.5px;
  font-weight: 600;
  color: var(--c-ink);
  white-space: nowrap;
}
.term-pills {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}
.pill {
  border: 1px solid #e1e7f2;
  background: #f8fafd;
  color: #4c5870;
  font-size: 13px;
  padding: 6px 14px;
  border-radius: 999px;
  cursor: pointer;
  transition: all 0.16s ease;
  font-family: inherit;
  white-space: nowrap;
}
.pill:hover {
  border-color: #b7c9ff;
  color: #2b55d4;
  background: #f2f6ff;
}
.pill.active {
  background: linear-gradient(90deg, #3d6df2, #5b86ff);
  border-color: transparent;
  color: #fff;
  font-weight: 600;
  box-shadow: 0 6px 14px rgba(61, 109, 242, 0.28);
}

.mini-card {
  padding: 16px 20px;
}
.mini-stats {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 10px;
}
.ms-item {
  padding: 2px 4px 2px 12px;
  border-left: 3px solid #e7edf9;
}
.ms-item:first-child {
  border-left-color: #3d6df2;
}
.ms-label {
  font-size: 12.5px;
  color: var(--c-muted);
  margin-bottom: 4px;
  white-space: nowrap;
}
.ms-value {
  font-size: 23px;
  font-weight: 800;
  color: var(--c-ink);
  font-variant-numeric: tabular-nums;
  white-space: nowrap;
  line-height: 1.2;
}
.ms-value small {
  font-size: 12.5px;
  font-weight: 500;
  color: var(--c-muted);
}
.ms-value.accent {
  color: var(--c-primary);
}
.ms-value.fail {
  color: #ef4444;
}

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
:deep(.el-table .fail-row) {
  --el-table-tr-bg-color: #fff7f7;
}

@media (max-width: 760px) {
  .mini-stats {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    row-gap: 14px;
  }
}
</style>