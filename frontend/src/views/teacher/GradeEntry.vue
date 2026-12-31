<template>
  <div class="page" v-loading="loading">
    <div class="page-head">
      <div>
        <div class="back-line">
          <el-button link :icon="ArrowLeft" @click="router.push('/teacher/offerings')">返回我的教学班</el-button>
        </div>
        <h2>
          {{ offering?.courseName || '成绩录入单' }}
          <el-tag v-if="offering" :type="statusMeta(offering.gradeStatus).type" effect="light" round style="margin-left: 8px; vertical-align: 3px">{{ statusMeta(offering.gradeStatus).label }}</el-tag>
        </h2>
        <p class="sub" v-if="offering">
          {{ offering.courseCode }} · {{ offering.credit }} 学分 · {{ offering.courseType }} · {{ offering.semesterName }} · {{ offering.schedule || '待定时间' }} · {{ offering.location || '待定地点' }} · 教学班 #{{ offering.id }}
        </p>
      </div>
      <div class="page-head-actions" v-if="offering && !forbidden">
        <el-button :icon="DataAnalysis" @click="openStats">统计分析</el-button>
        <template v-if="canEdit">
          <el-button :icon="Check" :disabled="dirtyCount === 0" :loading="saving" @click="saveAll">
            保存修改{{ dirtyCount ? `（${dirtyCount}）` : '' }}
          </el-button>
          <el-button type="primary" :icon="Upload" :loading="submitting" @click="submit">提交审核</el-button>
        </template>
      </div>
    </div>

    <!-- 无权访问 / 不存在 -->
    <div v-if="forbidden" class="card">
      <el-empty description="无法访问该教学班：仅授课教师本人或教务管理员可以查看与录入成绩">
        <el-button type="primary" @click="router.push('/teacher/offerings')">返回我的教学班</el-button>
      </el-empty>
    </div>

    <template v-else-if="offering">
      <!-- 状态提示 -->
      <el-alert v-if="offering.gradeStatus === 'REJECTED'" type="error" :closable="false" show-icon
        :title="`教务驳回意见：${rejectComment || '请核对成绩后重新提交'}`"
        description="请根据驳回意见核对并修改成绩，完成后点击右上角“提交审核”重新提交，等待教务管理员审核。" />
      <el-alert v-else-if="offering.gradeStatus === 'SUBMITTED'" type="warning" :closable="false" show-icon
        title="成绩已提交审核，等待教务管理员审核。审核期间成绩单与名单为只读状态。" />
      <el-alert v-else-if="offering.gradeStatus === 'PUBLISHED'" type="success" :closable="false" show-icon
        title="成绩已审核通过并发布，学生可在“我的成绩”中查询。当前为只读状态，如需更正请联系教务管理员撤回发布。" />

      <!-- 录入进度与规则 -->
      <div class="card prog-card">
        <div class="pc-left">
          <div class="pc-title">成绩录入进度</div>
          <div class="pc-nums">
            <b>{{ enteredCount }}</b> / {{ rows.length }} 人已录入
            <span class="muted">（未录入 {{ rows.length - enteredCount }} 人）</span>
          </div>
          <el-progress :percentage="pct" :stroke-width="9" :color="pct === 100 ? '#22b573' : '#3d6df2'" />
        </div>
        <div class="pc-rules">
          <div class="pc-rule"><span>总评计算</span><b>平时 × {{ usualRatioText }}% + 期末 × {{ examRatioText }}%（按本课程设置，保留 1 位小数）</b></div>
          <div class="pc-rule"><span>等级划分</span><b>优秀 ≥90 · 良好 ≥80 · 中等 ≥70 · 及格 ≥60 · 不及格 &lt;60</b></div>
          <div class="pc-rule"><span>绩点规则</span><b>90→4.0　85→3.7　82→3.3　78→3.0　75→2.7　72→2.3　68→2.0　64→1.5　60→1.0</b></div>
        </div>
      </div>

      <!-- 成绩单表格 -->
      <div class="card">
        <div class="card-title">
          <span class="t">学生成绩录入单</span>
          <span class="muted" style="font-weight: 400; font-size: 12.5px" v-if="canEdit">
            平时、期末成绩范围为 0–100 分；修改后点击行内“保存”或右上角“保存修改”，全部录入完成后提交审核
          </span>
          <span class="muted" style="font-weight: 400; font-size: 12.5px" v-else>当前为只读模式，仅供查看</span>
        </div>

        <el-table :data="rows" stripe :row-class-name="rowClass" style="width: 100%">
          <el-table-column type="index" label="#" width="50" align="center" />
          <el-table-column prop="studentNo" label="学号" width="108" />
          <el-table-column prop="studentName" label="姓名" width="90">
            <template #default="{ row }"><b style="color: var(--c-ink)">{{ row.studentName }}</b></template>
          </el-table-column>
          <el-table-column prop="className" label="班级" width="100" />
          <el-table-column :label="`平时成绩（${usualRatioText}%）`" width="150" align="center">
            <template #default="{ row }">
              <el-input-number
                v-if="canEdit"
                v-model="row._u"
                :min="0"
                :max="100"
                :precision="1"
                :step="1"
                controls-position="right"
                size="small"
                class="score-input"
                @change="onEdited(row)"
              />
              <span v-else class="score-text">{{ fmtScore(row._u) }}</span>
            </template>
          </el-table-column>
          <el-table-column :label="`期末成绩（${examRatioText}%）`" width="150" align="center">
            <template #default="{ row }">
              <el-input-number
                v-if="canEdit"
                v-model="row._e"
                :min="0"
                :max="100"
                :precision="1"
                :step="1"
                controls-position="right"
                size="small"
                class="score-input"
                @change="onEdited(row)"
              />
              <span v-else class="score-text">{{ fmtScore(row._e) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="总评成绩" width="94" align="center">
            <template #default="{ row }">
              <span class="num" :class="{ 'fail-text': rowTotal(row) != null && rowTotal(row) < 60 }" style="font-weight: 700; font-size: 15px">
                {{ fmtScore(rowTotal(row)) }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="等级" width="88" align="center">
            <template #default="{ row }">
              <el-tag v-if="rowLevel(row)" :type="gradeLevelType(rowLevel(row))" effect="light" size="small" round>{{ rowLevel(row) }}</el-tag>
              <span v-else class="muted">—</span>
            </template>
          </el-table-column>
          <el-table-column label="绩点" width="72" align="center">
            <template #default="{ row }">
              <span class="num">{{ rowPoint(row) != null ? fmtNum(rowPoint(row), 1) : '—' }}</span>
            </template>
          </el-table-column>
          <el-table-column v-if="canEdit" label="操作" width="106" align="center" fixed="right">
            <template #default="{ row }">
              <el-button v-if="isDirty(row)" link type="primary" :loading="row._saving" @click="saveRow(row)">保存</el-button>
              <span v-else-if="row._saved" class="saved-mark"><el-icon><CircleCheckFilled /></el-icon>已保存</span>
              <span v-else class="muted">—</span>
            </template>
          </el-table-column>
          <template #empty>
            <el-empty description="该教学班暂无选课学生，请联系教务管理员导入名单" :image-size="80" />
          </template>
        </el-table>
      </div>
    </template>

    <!-- 统计分析弹窗 -->
    <el-dialog v-model="statsVisible" width="700px" destroy-on-close title="教学班成绩统计分析">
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
              <ChartBox v-if="statsOption" :option="statsOption" height="230px" />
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
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, Check, Upload, DataAnalysis, CircleCheckFilled } from '@element-plus/icons-vue'
import ChartBox from '../../components/ChartBox.vue'
import { getOfferingStudents, saveGrade, batchSaveGrades, submitOffering, offeringStats } from '../../api'
import { GRADE_STATUS, fmtNum, fmtScore, gradeLevelType, distToArray, DIST_LABELS } from '../../utils/format'

const route = useRoute()
const router = useRouter()
const offeringId = Number(route.params.offeringId)

const loading = ref(true)
const forbidden = ref(false)
const sheet = ref(null)
const rows = ref([])
const saving = ref(false)
const submitting = ref(false)

const offering = computed(() => sheet.value?.offering || null)
const canEdit = computed(() => !!sheet.value?.canEdit)

function ratioText(v, fallback) {
  const n = Number(v)
  if (!Number.isFinite(n)) return String(fallback)
  return Number.isInteger(n) ? String(n) : String(Number(n.toFixed(1)))
}
const usualRatio = computed(() => {
  const n = Number(sheet.value?.usualRatio)
  return Number.isFinite(n) ? n : 30
})
const examRatio = computed(() => {
  const n = Number(sheet.value?.examRatio)
  return Number.isFinite(n) ? n : 70
})
const usualRatioText = computed(() => ratioText(sheet.value?.usualRatio, 30))
const examRatioText = computed(() => ratioText(sheet.value?.examRatio, 70))

const rejectComment = computed(() => {
  const hit = (sheet.value?.students || []).find((s) => s.reviewComment)
  return hit?.reviewComment || ''
})

function statusMeta(status) {
  return GRADE_STATUS[status] || { label: '草稿', type: 'info' }
}

/* ---------- 成绩计算（与后端规则保持一致） ---------- */
function isNum(v) {
  return v !== null && v !== undefined && v !== '' && !Number.isNaN(Number(v))
}
function sameVal(a, b) {
  if (!isNum(a) && !isNum(b)) return true
  if (!isNum(a) || !isNum(b)) return false
  return Number(a) === Number(b)
}
function rowTotal(row) {
  if (!isNum(row._u) || !isNum(row._e)) return null
  const weighted = (Number(row._u) * usualRatio.value + Number(row._e) * examRatio.value) / 100
  return Math.round((weighted + Number.EPSILON) * 10) / 10
}
function rowLevel(row) {
  const t = rowTotal(row)
  if (t === null) return ''
  if (t >= 90) return '优秀'
  if (t >= 80) return '良好'
  if (t >= 70) return '中等'
  if (t >= 60) return '及格'
  return '不及格'
}
function rowPoint(row) {
  const t = rowTotal(row)
  if (t === null || t < 60) return null
  const table = [
    [90, 4.0],
    [85, 3.7],
    [82, 3.3],
    [78, 3.0],
    [75, 2.7],
    [72, 2.3],
    [68, 2.0],
    [64, 1.5],
    [60, 1.0]
  ]
  for (const [min, gp] of table) {
    if (t >= min) return gp
  }
  return 0
}
function isDirty(row) {
  return !sameVal(row._u, row._origU) || !sameVal(row._e, row._origE)
}
function rowClass({ row }) {
  const t = rowTotal(row)
  return t !== null && t < 60 ? 'fail-row' : ''
}

const dirtyCount = computed(() => rows.value.filter(isDirty).length)
const enteredCount = computed(() => rows.value.filter((r) => isNum(r._u) && isNum(r._e)).length)
const pct = computed(() => (rows.value.length ? Math.round((enteredCount.value / rows.value.length) * 100) : 0))

function buildRows(students) {
  return (students || []).map((s) => ({
    ...s,
    _u: s.usualScore ?? null,
    _e: s.examScore ?? null,
    _origU: s.usualScore ?? null,
    _origE: s.examScore ?? null,
    _saved: false,
    _saving: false
  }))
}

async function loadSheet(silent = false) {
  if (!silent) loading.value = true
  try {
    const res = await getOfferingStudents(offeringId)
    sheet.value = res.data
    rows.value = buildRows(res.data.students)
    forbidden.value = false
  } catch (e) {
    forbidden.value = true
  } finally {
    loading.value = false
  }
}

function onEdited(row) {
  row._saved = false
}

/* ---------- 保存 ---------- */
async function persistRow(row) {
  if (!isNum(row._u) || !isNum(row._e)) {
    ElMessage.warning(`${row.studentName} 的平时成绩和期末成绩均需填写（0–100）`)
    return false
  }
  row._saving = true
  try {
    await saveGrade({ offeringId, studentId: row.studentId, usualScore: row._u, examScore: row._e })
    row._origU = row._u
    row._origE = row._e
    row._saved = true
    return true
  } catch (e) {
    return false
  } finally {
    row._saving = false
  }
}

async function saveRow(row) {
  const ok = await persistRow(row)
  if (ok) ElMessage.success(`${row.studentName} 的成绩已保存`)
}

async function saveAll() {
  const dirtyRows = rows.value.filter(isDirty)
  if (!dirtyRows.length) return
  const invalid = dirtyRows.find((r) => !isNum(r._u) || !isNum(r._e))
  if (invalid) {
    ElMessage.warning(`${invalid.studentName} 的平时成绩和期末成绩均需填写完整（0–100）`)
    return
  }
  saving.value = true
  try {
    await batchSaveGrades(dirtyRows.map((r) => ({ offeringId, studentId: r.studentId, usualScore: r._u, examScore: r._e })))
    ElMessage.success(`已保存 ${dirtyRows.length} 名学生的成绩`)
    await loadSheet(true)
  } catch (e) {
    // 忽略
  } finally {
    saving.value = false
  }
}

/* ---------- 提交审核 ---------- */
async function submit() {
  const missing = rows.value.filter((r) => !isNum(r._u) || !isNum(r._e))
  if (missing.length) {
    ElMessage.warning(`还有 ${missing.length} 名学生未录入完整成绩，请全部录入后再提交审核`)
    return
  }
  const dirtyRows = rows.value.filter(isDirty)
  const tip = dirtyRows.length
    ? `本次有 ${dirtyRows.length} 条修改尚未保存，提交时将自动保存。共 ${rows.value.length} 名学生成绩，提交后成绩与名单将被锁定并进入教务审核，审核期间不能修改。`
    : `共 ${rows.value.length} 名学生成绩，提交后成绩与名单将被锁定并进入教务审核，审核期间不能修改。`
  ElMessageBox.confirm(tip, '提交成绩审核', {
    type: 'warning',
    confirmButtonText: '保存并提交',
    cancelButtonText: '取消'
  })
    .then(async () => {
      submitting.value = true
      try {
        if (dirtyRows.length) {
          await batchSaveGrades(dirtyRows.map((r) => ({ offeringId, studentId: r.studentId, usualScore: r._u, examScore: r._e })))
        }
        await submitOffering(offeringId)
        ElMessage.success('成绩已提交审核，请等待教务管理员审核')
        await loadSheet()
      } catch (e) {
        // 忽略
      } finally {
        submitting.value = false
      }
    })
    .catch(() => {})
}

/* ---------- 统计分析 ---------- */
const statsVisible = ref(false)
const statsLoading = ref(false)
const statsData = ref(null)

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

async function openStats() {
  statsData.value = null
  statsVisible.value = true
  statsLoading.value = true
  try {
    const res = await offeringStats(offeringId)
    statsData.value = res.data
  } catch (e) {
    // 忽略
  } finally {
    statsLoading.value = false
  }
}

onMounted(() => loadSheet())
</script>

<style scoped>
.back-line {
  margin-bottom: 6px;
  margin-left: -6px;
}

.prog-card {
  display: flex;
  align-items: center;
  gap: 28px;
  flex-wrap: wrap;
  padding: 16px 20px;
}
.pc-left {
  width: 280px;
  flex-shrink: 0;
}
.pc-title {
  font-size: 13px;
  color: var(--c-muted);
  margin-bottom: 4px;
}
.pc-nums {
  font-size: 14px;
  color: var(--c-text);
  margin-bottom: 10px;
}
.pc-nums b {
  font-size: 24px;
  font-weight: 800;
  color: var(--c-primary);
  margin-right: 2px;
  font-variant-numeric: tabular-nums;
}
.pc-rules {
  flex: 1;
  min-width: 260px;
  display: flex;
  flex-direction: column;
  gap: 5px;
  padding-left: 24px;
  border-left: 1px dashed #e3e8f2;
}
.pc-rule {
  display: flex;
  gap: 10px;
  font-size: 12.5px;
  line-height: 1.6;
}
.pc-rule span {
  color: var(--c-muted);
  flex-shrink: 0;
  width: 60px;
}
.pc-rule b {
  color: #465269;
  font-weight: 500;
}

.score-input {
  width: 110px;
}
.score-input :deep(.el-input__inner) {
  text-align: center;
  font-weight: 600;
  font-variant-numeric: tabular-nums;
}
.score-text {
  font-weight: 600;
  font-variant-numeric: tabular-nums;
  color: var(--c-ink);
}
.fail-text {
  color: #ef4444;
}
:deep(.el-table .fail-row) {
  --el-table-tr-bg-color: #fff7f7;
}
.saved-mark {
  display: inline-flex;
  align-items: center;
  gap: 3px;
  color: #22b573;
  font-size: 12.5px;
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

@media (max-width: 760px) {
  .pc-left {
    width: 100%;
  }
  .pc-rules {
    padding-left: 0;
    border-left: none;
    padding-top: 12px;
    border-top: 1px dashed #e3e8f2;
    width: 100%;
  }
  .st-grid {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }
}
</style>