<template>
  <div class="page" v-loading="loading">
    <!-- 页头 -->
    <div class="page-head">
      <div>
        <div class="back-line">
          <el-button link :icon="ArrowLeft" @click="router.push('/admin/offerings')">返回教学班列表</el-button>
        </div>
        <h2>
          {{ offering?.courseName || '教学班成绩详情' }}
          <el-tag v-if="offering" :type="statusMeta(offering.gradeStatus).type" effect="light" round style="margin-left: 8px; vertical-align: 3px">{{ statusMeta(offering.gradeStatus).label }}</el-tag>
        </h2>
        <p class="sub" v-if="offering">
          教学班 #{{ offering.id }} · {{ offering.courseCode }} · {{ offering.credit }} 学分 · {{ offering.courseType }} · {{ offering.semesterName }} · 授课教师 {{ offering.teacherName }} · {{ offering.schedule || '待定时间' }} / {{ offering.location || '待定地点' }}
        </p>
      </div>
      <div class="page-head-actions">
        <el-button v-if="offering?.gradeStatus === 'SUBMITTED'" type="success" :icon="CircleCheck" @click="quickApprove">审核通过</el-button>
        <el-button v-if="offering?.gradeStatus === 'SUBMITTED'" type="danger" plain :icon="CircleClose" @click="openReview(false)">驳回修改</el-button>
        <el-button v-if="offering?.gradeStatus === 'PUBLISHED'" type="warning" plain :icon="RefreshLeft" @click="openWithdraw">撤回发布</el-button>
      </div>
    </div>

    <!-- 状态提示 -->
    <el-alert v-if="offering?.gradeStatus === 'SUBMITTED'" type="warning" :closable="false" show-icon
      title="该教学班成绩已由任课教师提交，等待教务管理员审核。审核通过后成绩将对学生可见，驳回时需填写具体修改意见。" />
    <el-alert v-else-if="offering?.gradeStatus === 'PUBLISHED'" type="success" :closable="false" show-icon
      title="该教学班成绩已审核通过并发布，学生可在“我的成绩”中查询；如需更正，可由管理员撤回发布后重新走审核流程。" />
    <el-alert v-else-if="offering?.gradeStatus === 'REJECTED'" type="error" :closable="false" show-icon
      :title="`该教学班成绩已被驳回：${rejectComment || '请任课教师核对后重新提交'}（等待任课教师修改后重新提交审核）`" />
    <el-alert v-else-if="offering" type="info" :closable="false" show-icon
      title="该教学班成绩尚在草稿阶段，任课教师录入完成后提交审核；草稿成绩仅授课教师与教务管理员可见。" />

    <!-- 统计指标条 -->
    <div class="card mini-card" v-if="stats">
      <div class="mini-stats">
        <div class="ms-item">
          <div class="ms-label">成绩录入进度</div>
          <div class="ms-value">{{ stats.gradedCount ?? 0 }}<small> / {{ totalStudents }} 人</small></div>
        </div>
        <div class="ms-item">
          <div class="ms-label">平均分</div>
          <div class="ms-value">{{ fmtScore(stats.avgScore) }}<small v-if="stats.avgScore != null"> 分</small></div>
        </div>
        <div class="ms-item">
          <div class="ms-label">最高分</div>
          <div class="ms-value">{{ fmtScore(stats.maxScore) }}</div>
        </div>
        <div class="ms-item">
          <div class="ms-label">最低分</div>
          <div class="ms-value">{{ fmtScore(stats.minScore) }}</div>
        </div>
        <div class="ms-item">
          <div class="ms-label">及格率</div>
          <div class="ms-value">{{ stats.passRate != null ? fmtNum(stats.passRate, 1) : '—' }}<small v-if="stats.passRate != null"> %</small></div>
        </div>
        <div class="ms-item">
          <div class="ms-label">优秀率</div>
          <div class="ms-value">{{ stats.excellentRate != null ? fmtNum(stats.excellentRate, 1) : '—' }}<small v-if="stats.excellentRate != null"> %</small></div>
        </div>
      </div>
    </div>

    <div class="grid-2-1" v-if="offering">
      <!-- 成绩明细 -->
      <div class="card">
        <div class="card-title">
          <span class="t">学生成绩明细</span>
          <span class="muted" style="font-weight: 400; font-size: 12.5px">总评 = 平时 × {{ usualRatioText }}% + 期末 × {{ examRatioText }}%</span>
        </div>
        <el-table :data="sheet?.students || []" stripe style="width: 100%">
          <el-table-column type="index" label="#" width="50" align="center" />
          <el-table-column prop="studentNo" label="学号" width="104" />
          <el-table-column prop="studentName" label="姓名" width="86">
            <template #default="{ row }"><b style="color: var(--c-ink)">{{ row.studentName }}</b></template>
          </el-table-column>
          <el-table-column prop="className" label="班级" width="96" />
          <el-table-column label="平时" width="68" align="center">
            <template #default="{ row }">{{ fmtScore(row.usualScore) }}</template>
          </el-table-column>
          <el-table-column label="期末" width="68" align="center">
            <template #default="{ row }">{{ fmtScore(row.examScore) }}</template>
          </el-table-column>
          <el-table-column label="总评" width="72" align="center">
            <template #default="{ row }">
              <span class="num" :class="{ 'fail-text': row.totalScore != null && row.totalScore < 60 }" style="font-weight: 700">{{ fmtScore(row.totalScore) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="等级" width="82" align="center">
            <template #default="{ row }">
              <el-tag v-if="row.gradeLevel" :type="gradeLevelType(row.gradeLevel)" effect="light" size="small" round>{{ row.gradeLevel }}</el-tag>
              <span v-else class="muted">未录入</span>
            </template>
          </el-table-column>
          <el-table-column label="绩点" width="64" align="center">
            <template #default="{ row }"><span class="num">{{ row.gradePoint != null ? fmtNum(row.gradePoint, 1) : '—' }}</span></template>
          </el-table-column>
        </el-table>
      </div>

      <!-- 右侧：分布与前列 -->
      <div class="side-col">
        <div class="card">
          <div class="card-title"><span class="t">成绩等级分布</span></div>
          <ChartBox v-if="distOption" :option="distOption" height="220px" />
          <el-empty v-else description="暂无成绩数据" :image-size="64" />
        </div>
        <div class="card">
          <div class="card-title"><span class="t">成绩前列学生</span></div>
          <div v-if="stats?.topStudents?.length" class="top-list">
            <div v-for="(s, i) in stats.topStudents" :key="s.studentId" class="top-item">
              <span class="rank" :class="'r' + (i + 1)">{{ i + 1 }}</span>
              <div class="top-info">
                <div class="top-name">{{ s.studentName }} <span class="muted">{{ s.studentNo }}</span></div>
                <div class="top-cls">{{ s.className }}</div>
              </div>
              <div class="top-score">{{ fmtScore(s.totalScore) }}<small>分</small></div>
            </div>
          </div>
          <el-empty v-else description="暂无已录入成绩" :image-size="64" />
        </div>
      </div>
    </div>

    <!-- 审核对话框 -->
    <el-dialog v-model="reviewVisible" :title="reviewForm.approved ? '审核通过并发布成绩' : '驳回成绩修改'" width="540px" destroy-on-close>
      <div class="rv-summary" v-if="offering">
        <div><b>{{ offering.courseName }}</b> · {{ offering.teacherName }} · {{ offering.semesterName }}</div>
        <div class="muted" style="margin-top: 4px">名单 {{ totalStudents }} 人，已录成绩 {{ stats?.gradedCount ?? 0 }} 人，平均分 {{ fmtScore(stats?.avgScore) }} 分，及格率 {{ stats?.passRate != null ? fmtNum(stats.passRate, 1) + '%' : '—' }}</div>
      </div>
      <el-form label-width="84px">
        <el-form-item label="审核结果">
          <el-radio-group v-model="reviewForm.approved">
            <el-radio :value="true">通过并发布</el-radio>
            <el-radio :value="false">驳回修改</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item :label="reviewForm.approved ? '审核意见' : '驳回原因'" :required="!reviewForm.approved">
          <el-input v-model="reviewForm.comment" type="textarea" :rows="4" maxlength="200" show-word-limit
            :placeholder="reviewForm.approved ? '选填，如：成绩核对无误，同意发布' : '请填写具体的驳回原因，便于任课教师修改'" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reviewVisible = false">取消</el-button>
        <el-button :type="reviewForm.approved ? 'success' : 'danger'" :loading="reviewing" @click="submitReview">确认提交</el-button>
      </template>
    </el-dialog>

    <!-- 撤回对话框 -->
    <el-dialog v-model="withdrawVisible" title="撤回已发布成绩" width="500px" destroy-on-close>
      <el-alert type="warning" :closable="false" show-icon title="撤回后，该教学班成绩将退回“草稿”状态，学生暂时无法查询，需授课教师修改后重新提交审核。" style="margin-bottom: 14px" />
      <el-form label-width="84px">
        <el-form-item label="撤回原因">
          <el-input v-model="withdrawReason" type="textarea" :rows="3" maxlength="200" show-word-limit placeholder="选填，如：个别学生成绩录入有误，需复核" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="withdrawVisible = false">取消</el-button>
        <el-button type="warning" :loading="withdrawing" @click="submitWithdraw">确认撤回</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, CircleCheck, CircleClose, RefreshLeft } from '@element-plus/icons-vue'
import ChartBox from '../../components/ChartBox.vue'
import { getOfferingStudents, offeringStats, reviewGrades, withdrawOffering } from '../../api'
import { GRADE_STATUS, fmtNum, fmtScore, gradeLevelType, distToArray, DIST_COLORS, DIST_LABELS, DIST_KEYS } from '../../utils/format'

const route = useRoute()
const router = useRouter()
const offeringId = Number(route.params.id)

const loading = ref(true)
const sheet = ref(null)
const stats = ref(null)

const offering = computed(() => sheet.value?.offering || null)

function ratioText(v, fallback) {
  const n = Number(v)
  if (!Number.isFinite(n)) return String(fallback)
  return Number.isInteger(n) ? String(n) : String(Number(n.toFixed(1)))
}
const usualRatioText = computed(() => ratioText(sheet.value?.usualRatio, 30))
const examRatioText = computed(() => ratioText(sheet.value?.examRatio, 70))
const totalStudents = computed(() => sheet.value?.students?.length || 0)
const rejectComment = computed(() => {
  const list = sheet.value?.students || []
  const hit = list.find((s) => s.reviewComment)
  return hit?.reviewComment || ''
})

function statusMeta(status) {
  return GRADE_STATUS[status] || { label: '草稿', type: 'info' }
}

const distOption = computed(() => {
  const d = stats.value?.distribution
  if (!d || !Object.values(d).some((v) => v > 0)) return null
  const arr = distToArray(d)
  return {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' }, backgroundColor: 'rgba(20,32,60,.92)', borderWidth: 0, textStyle: { color: '#fff', fontSize: 12 } },
    grid: { left: 8, right: 16, top: 22, bottom: 6, containLabel: true },
    xAxis: { type: 'category', data: DIST_LABELS, axisTick: { show: false }, axisLine: { lineStyle: { color: '#dfe5f0' } }, axisLabel: { color: '#5b667c', fontSize: 12 } },
    yAxis: { type: 'value', minInterval: 1, splitLine: { lineStyle: { color: '#eef1f7', type: 'dashed' } }, axisLabel: { color: '#9aa4b8', fontSize: 11 } },
    series: [
      {
        type: 'bar',
        barWidth: 26,
        data: arr.map((x) => ({ value: x.value, itemStyle: { color: x.itemStyle.color, borderRadius: [6, 6, 0, 0] } })),
        label: { show: true, position: 'top', color: '#2b3a55', fontWeight: 600, fontSize: 12 }
      }
    ]
  }
})

async function load() {
  loading.value = true
  try {
    const [sheetRes, statsRes] = await Promise.all([getOfferingStudents(offeringId), offeringStats(offeringId)])
    sheet.value = sheetRes.data
    stats.value = statsRes.data
  } catch (e) {
    // 忽略
  } finally {
    loading.value = false
  }
}

/* ---------- 审核 ---------- */
const reviewVisible = ref(false)
const reviewing = ref(false)
const reviewForm = reactive({ approved: true, comment: '' })

function openReview(approved) {
  reviewForm.approved = approved
  reviewForm.comment = approved ? '成绩核对无误，同意发布' : ''
  reviewVisible.value = true
}

function quickApprove() {
  ElMessageBox.confirm('确定审核通过该教学班成绩并立即发布给学生吗？', '审核通过', {
    type: 'success',
    confirmButtonText: '通过并发布',
    cancelButtonText: '取消'
  })
    .then(async () => {
      await reviewGrades({ offeringId, approved: true, comment: '成绩核对无误，同意发布' })
      ElMessage.success('审核通过，成绩已发布')
      await load()
    })
    .catch(() => {})
}

async function submitReview() {
  if (!reviewForm.approved && !reviewForm.comment.trim()) {
    ElMessage.warning('驳回成绩时必须填写驳回原因')
    return
  }
  reviewing.value = true
  try {
    await reviewGrades({ offeringId, approved: reviewForm.approved, comment: reviewForm.comment.trim() })
    ElMessage.success(reviewForm.approved ? '审核通过，成绩已发布' : '已驳回给任课教师')
    reviewVisible.value = false
    await load()
  } catch (e) {
    // 忽略
  } finally {
    reviewing.value = false
  }
}

/* ---------- 撤回 ---------- */
const withdrawVisible = ref(false)
const withdrawing = ref(false)
const withdrawReason = ref('')

function openWithdraw() {
  withdrawReason.value = ''
  withdrawVisible.value = true
}

async function submitWithdraw() {
  withdrawing.value = true
  try {
    await withdrawOffering(offeringId, withdrawReason.value.trim() || undefined)
    ElMessage.success('已撤回发布，成绩退回草稿状态')
    withdrawVisible.value = false
    await load()
  } catch (e) {
    // 忽略
  } finally {
    withdrawing.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.back-line {
  margin-bottom: 6px;
  margin-left: -6px;
}
.mini-card {
  padding: 16px 20px;
}
.mini-stats {
  display: grid;
  grid-template-columns: repeat(6, minmax(0, 1fr));
  gap: 10px;
}
.ms-item {
  padding: 2px 4px;
  border-left: 3px solid #e7edf9;
  padding-left: 12px;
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

.side-col {
  display: flex;
  flex-direction: column;
  gap: 14px;
  min-width: 0;
}

.fail-text {
  color: #ef4444;
}

.top-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.top-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 10px;
  border-radius: 10px;
  background: #f8faff;
}
.rank {
  width: 24px;
  height: 24px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12.5px;
  font-weight: 700;
  background: #e8edf8;
  color: #5b6b8c;
  flex-shrink: 0;
}
.rank.r1 {
  background: linear-gradient(135deg, #ffd666, #f5a623);
  color: #fff;
}
.rank.r2 {
  background: linear-gradient(135deg, #c9d6ea, #9fb2d1);
  color: #fff;
}
.rank.r3 {
  background: linear-gradient(135deg, #f3c39b, #d9935c);
  color: #fff;
}
.top-info {
  flex: 1;
  min-width: 0;
}
.top-name {
  font-weight: 600;
  color: var(--c-ink);
  font-size: 13.5px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.top-name .muted {
  font-weight: 400;
  font-size: 12px;
  margin-left: 4px;
}
.top-cls {
  font-size: 12px;
  color: var(--c-muted);
}
.top-score {
  font-weight: 800;
  color: var(--c-primary);
  font-size: 18px;
  font-variant-numeric: tabular-nums;
  white-space: nowrap;
}
.top-score small {
  font-size: 11px;
  font-weight: 500;
  color: var(--c-muted);
  margin-left: 2px;
}

.rv-summary {
  background: #f6f8fc;
  border-radius: 10px;
  padding: 12px 14px;
  margin-bottom: 16px;
  font-size: 13.5px;
  color: var(--c-ink);
}

@media (max-width: 1100px) {
  .mini-stats {
    grid-template-columns: repeat(3, minmax(0, 1fr));
    row-gap: 14px;
  }
}
@media (max-width: 560px) {
  .mini-stats {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}
</style>