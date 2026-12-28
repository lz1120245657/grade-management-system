<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>我的教学班</h2>
        <p class="sub">查看本人承担的教学班，按教学班录入或修改成绩，并在提交前随时查看统计分析</p>
      </div>
      <div class="page-head-actions">
        <el-button :icon="Refresh" @click="load">刷新</el-button>
      </div>
    </div>

    <div class="card filter-card">
      <div class="toolbar" style="margin-bottom: 0">
        <el-select v-model="query.semesterId" placeholder="全部学期" clearable style="width: 220px" @change="search">
          <el-option v-for="s in semesters" :key="s.id" :label="s.name + (s.isCurrent === 1 ? '（当前学期）' : '')" :value="s.id" />
        </el-select>
        <el-radio-group v-model="query.gradeStatus" @change="search">
          <el-radio-button value="">全部状态</el-radio-button>
          <el-radio-button value="DRAFT">草稿</el-radio-button>
          <el-radio-button value="SUBMITTED">待审核</el-radio-button>
          <el-radio-button value="REJECTED">已驳回</el-radio-button>
          <el-radio-button value="PUBLISHED">已发布</el-radio-button>
        </el-radio-group>
        <div class="spacer"></div>
        <span class="muted">共 {{ total }} 个教学班</span>
      </div>
    </div>

    <div v-loading="loading" class="offering-grid">
      <div v-for="o in list" :key="o.id" class="offering-card" :class="{ rejected: o.gradeStatus === 'REJECTED' }">
        <div class="oc-top">
          <div class="oc-course">
            <div class="oc-name">{{ o.courseName }}</div>
            <div class="oc-code">{{ o.courseCode }} · {{ o.credit }} 学分 · {{ o.courseType }}</div>
          </div>
          <el-tag :type="statusMeta(o.gradeStatus).type" effect="light" round>{{ statusMeta(o.gradeStatus).label }}</el-tag>
        </div>

        <div class="oc-meta">
          <div class="oc-meta-item"><el-icon><Calendar /></el-icon><span>{{ o.semesterName }}</span></div>
          <div class="oc-meta-item"><el-icon><Clock /></el-icon><span>{{ o.schedule || '待定时间' }}</span></div>
          <div class="oc-meta-item"><el-icon><Location /></el-icon><span>{{ o.location || '待定地点' }}</span></div>
          <div class="oc-meta-item"><el-icon><User /></el-icon><span>选课 {{ o.enrolledCount || 0 }} / {{ o.capacity }} 人</span></div>
        </div>

        <div class="oc-progress">
          <div class="oc-prog-head">
            <span>成绩录入进度</span>
            <span class="num"><b>{{ o.gradedCount || 0 }}</b> / {{ o.enrolledCount || 0 }} 人</span>
          </div>
          <el-progress
            :percentage="o.enrolledCount ? Math.round(((o.gradedCount || 0) / o.enrolledCount) * 100) : 0"
            :stroke-width="8"
            :show-text="false"
            :color="statusMeta(o.gradeStatus).color"
          />
        </div>

        <div v-if="o.gradeStatus === 'REJECTED'" class="oc-reject-tip">
          <el-icon><WarningFilled /></el-icon>教务已驳回，请查看驳回意见并修改后重新提交
        </div>

        <div class="oc-actions">
          <el-button type="primary" :icon="o.gradeStatus === 'DRAFT' || o.gradeStatus === 'REJECTED' ? 'EditPen' : 'View'" @click="router.push(`/teacher/grade/${o.id}`)">
            {{ o.gradeStatus === 'DRAFT' || o.gradeStatus === 'REJECTED' ? (o.gradedCount > 0 ? '继续录入 / 修改' : '开始录入成绩') : '查看成绩单' }}
          </el-button>
          <el-button :icon="DataAnalysis" @click="openStats(o)">统计分析</el-button>
        </div>
      </div>

      <div v-if="!loading && !list.length" class="card empty-card">
        <el-empty description="所选条件下暂无教学班" :image-size="90" />
      </div>
    </div>

    <div class="pager" v-if="total > query.size">
      <el-pagination
        v-model:current-page="query.page"
        :page-size="query.size"
        :total="total"
        layout="total, prev, pager, next"
        background
        @current-change="load"
      />
    </div>

    <!-- 统计分析弹窗 -->
    <el-dialog v-model="statsVisible" width="720px" destroy-on-close>
      <template #header>
        <div class="st-head">
          <div>
            <div class="st-title">{{ statsOffering?.courseName }} · 成绩统计分析</div>
            <div class="st-sub">{{ statsOffering?.semesterName }} · 选课 {{ statsOffering?.enrolledCount }} 人</div>
          </div>
        </div>
      </template>
      <div v-loading="statsLoading">
        <template v-if="statsData">
          <div class="st-grid">
            <div class="st-item"><span>已录成绩</span><b>{{ statsData.gradedCount }} 人</b></div>
            <div class="st-item"><span>平均分</span><b>{{ fmtScore(statsData.avgScore) }}</b></div>
            <div class="st-item"><span>最高分</span><b>{{ fmtScore(statsData.maxScore) }}</b></div>
            <div class="st-item"><span>最低分</span><b>{{ fmtScore(statsData.minScore) }}</b></div>
            <div class="st-item"><span>及格率</span><b>{{ statsData.passRate != null ? fmtNum(statsData.passRate, 1) + '%' : '—' }}</b></div>
            <div class="st-item"><span>优秀率</span><b>{{ statsData.excellentRate != null ? fmtNum(statsData.excellentRate, 1) + '%' : '—' }}</b></div>
          </div>
          <div class="grid-2" style="margin-top: 16px">
            <div>
              <div class="st-block-title">成绩等级分布</div>
              <ChartBox v-if="statsOption" :option="statsOption" height="240px" />
              <el-empty v-else description="暂无成绩数据" :image-size="60" />
            </div>
            <div>
              <div class="st-block-title">成绩前列学生</div>
              <div v-if="statsData.topStudents?.length" class="st-top">
                <div v-for="(s, i) in statsData.topStudents" :key="s.studentId" class="st-top-item">
                  <span class="st-rank" :class="'r' + (i + 1)">{{ i + 1 }}</span>
                  <span class="st-name">{{ s.studentName }}</span>
                  <span class="st-no">{{ s.studentNo }}</span>
                  <b class="st-score">{{ fmtScore(s.totalScore) }}</b>
                </div>
              </div>
              <el-empty v-else description="暂无成绩数据" :image-size="60" />
            </div>
          </div>
        </template>
      </div>
      <template #footer>
        <el-button @click="statsVisible = false">关闭</el-button>
        <el-button v-if="statsOffering" type="primary" @click="goEntryFromStats">进入成绩录入单</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Refresh, Calendar, Clock, Location, User, WarningFilled, DataAnalysis } from '@element-plus/icons-vue'
import ChartBox from '../../components/ChartBox.vue'
import { myOfferings, listSemesters, offeringStats } from '../../api'
import { GRADE_STATUS, fmtNum, fmtScore, distToArray, DIST_LABELS, DIST_KEYS, DIST_COLORS } from '../../utils/format'

const route = useRoute()
const router = useRouter()

const list = ref([])
const total = ref(0)
const loading = ref(false)
const semesters = ref([])
const query = reactive({ page: 1, size: 12, semesterId: null, gradeStatus: '' })

const statsVisible = ref(false)
const statsLoading = ref(false)
const statsOffering = ref(null)
const statsData = ref(null)

function statusMeta(status) {
  const map = {
    DRAFT: { type: 'info', color: '#9aa6bc' },
    SUBMITTED: { type: 'warning', color: '#f59e0b' },
    PUBLISHED: { type: 'success', color: '#22b573' },
    REJECTED: { type: 'danger', color: '#ef4444' }
  }
  return { ...(GRADE_STATUS[status] || { label: '未知', type: 'info' }), color: (map[status] || {}).color || '#9aa6bc' }
}

async function load() {
  loading.value = true
  try {
    const res = await myOfferings({
      page: query.page,
      size: query.size,
      semesterId: query.semesterId || undefined,
      gradeStatus: query.gradeStatus || undefined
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

const statsOption = computed(() => {
  const d = statsData.value?.distribution
  if (!d || !Object.values(d).some((v) => v > 0)) return null
  return {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' }, backgroundColor: 'rgba(20,32,60,.92)', borderWidth: 0, textStyle: { color: '#fff', fontSize: 12 } },
    grid: { left: 6, right: 14, top: 24, bottom: 4, containLabel: true },
    xAxis: { type: 'category', data: DIST_LABELS, axisTick: { show: false }, axisLine: { lineStyle: { color: '#dfe5f0' } }, axisLabel: { color: '#5b667c', fontSize: 12 } },
    yAxis: { type: 'value', minInterval: 1, splitLine: { lineStyle: { color: '#eef1f7', type: 'dashed' } }, axisLabel: { color: '#9aa4b8', fontSize: 11 } },
    series: [
      {
        type: 'bar',
        barWidth: 30,
        data: distToArray(d).map((x) => ({ value: x.value, itemStyle: { color: x.itemStyle.color, borderRadius: [6, 6, 0, 0] } })),
        label: { show: true, position: 'top', color: '#2b3a55', fontWeight: 600, fontSize: 12 }
      }
    ]
  }
})

async function openStats(o) {
  statsOffering.value = o
  statsData.value = null
  statsVisible.value = true
  statsLoading.value = true
  try {
    const res = await offeringStats(o.id)
    statsData.value = res.data
  } catch (e) {
    // 忽略
  } finally {
    statsLoading.value = false
  }
}

function goEntryFromStats() {
  statsVisible.value = false
  router.push(`/teacher/grade/${statsOffering.value.id}`)
}

onMounted(async () => {
  try {
    const res = await listSemesters()
    semesters.value = res.data || []
    const cur = semesters.value.find((s) => s.isCurrent === 1)
    query.semesterId = cur ? cur.id : null
  } catch (e) {
    // 忽略
  }
  if (route.query.gradeStatus) {
    query.gradeStatus = route.query.gradeStatus
    query.semesterId = null
  }
  load()
})
</script>

<style scoped>
.filter-card {
  padding: 14px 18px;
}

.offering-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(340px, 1fr));
  gap: 16px;
  min-height: 120px;
}
.offering-card {
  background: #fff;
  border-radius: 16px;
  border: 1px solid rgba(231, 235, 243, 0.95);
  box-shadow: 0 4px 20px rgba(23, 43, 77, 0.05);
  padding: 18px 18px 16px;
  display: flex;
  flex-direction: column;
  gap: 14px;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
  position: relative;
  overflow: hidden;
}
.offering-card::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, #3d6df2, #6b90f7);
}
.offering-card.rejected::before {
  background: linear-gradient(90deg, #ef4444, #f87171);
}
.offering-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 14px 32px rgba(23, 43, 77, 0.1);
}
.oc-top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 10px;
}
.oc-name {
  font-size: 18px;
  font-weight: 700;
  color: var(--c-ink);
  margin-bottom: 4px;
}
.oc-code {
  font-size: 12.5px;
  color: var(--c-muted);
}
.oc-meta {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 8px 10px;
}
.oc-meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #56627a;
  min-width: 0;
}
.oc-meta-item span {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.oc-meta-item .el-icon {
  color: #97a3b9;
  flex-shrink: 0;
}
.oc-progress {
  background: #f7f9fd;
  border-radius: 10px;
  padding: 10px 12px;
}
.oc-prog-head {
  display: flex;
  justify-content: space-between;
  font-size: 12.8px;
  color: var(--c-muted);
  margin-bottom: 7px;
}
.oc-prog-head b {
  color: var(--c-ink);
  font-weight: 700;
}
.oc-reject-tip {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12.5px;
  color: #d64545;
  background: #fff3f3;
  border-radius: 8px;
  padding: 7px 10px;
}
.oc-actions {
  display: flex;
  gap: 10px;
  margin-top: auto;
}
.oc-actions .el-button {
  flex: 1;
}
.empty-card {
  grid-column: 1 / -1;
}

.st-head {
  padding-right: 20px;
}
.st-title {
  font-size: 17px;
  font-weight: 700;
  color: var(--c-ink);
}
.st-sub {
  font-size: 12.5px;
  color: var(--c-muted);
  margin-top: 4px;
}
.st-grid {
  display: grid;
  grid-template-columns: repeat(6, minmax(0, 1fr));
  gap: 8px;
}
.st-item {
  background: #f6f8fc;
  border-radius: 10px;
  padding: 10px 6px;
  text-align: center;
}
.st-item span {
  display: block;
  font-size: 11.5px;
  color: var(--c-muted);
  margin-bottom: 3px;
  white-space: nowrap;
}
.st-item b {
  font-size: 16px;
  color: var(--c-ink);
  font-variant-numeric: tabular-nums;
  white-space: nowrap;
}
.st-block-title {
  font-size: 13.5px;
  font-weight: 600;
  color: var(--c-ink);
  margin-bottom: 8px;
}
.st-top {
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.st-top-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 7px 10px;
  border-radius: 9px;
  background: #f8faff;
  font-size: 13px;
}
.st-rank {
  width: 22px;
  height: 22px;
  border-radius: 7px;
  background: #e8edf8;
  color: #5b6b8c;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 700;
  flex-shrink: 0;
}
.st-rank.r1 {
  background: linear-gradient(135deg, #ffd666, #f5a623);
  color: #fff;
}
.st-rank.r2 {
  background: linear-gradient(135deg, #c9d6ea, #9fb2d1);
  color: #fff;
}
.st-rank.r3 {
  background: linear-gradient(135deg, #f3c39b, #d9935c);
  color: #fff;
}
.st-name {
  font-weight: 600;
  color: var(--c-ink);
}
.st-no {
  flex: 1;
  color: var(--c-muted);
  font-size: 12px;
  font-variant-numeric: tabular-nums;
}
.st-score {
  color: var(--c-primary);
  font-size: 15px;
  font-weight: 800;
}

@media (max-width: 700px) {
  .st-grid {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }
  .offering-grid {
    grid-template-columns: 1fr;
  }
}
</style>