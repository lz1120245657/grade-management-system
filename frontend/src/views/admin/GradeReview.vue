<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>成绩审核</h2>
        <p class="sub">任课教师提交成绩后进入待审核队列；审核通过即对学生发布，驳回须填写具体原因并退回教师修改</p>
      </div>
      <div class="page-head-actions">
        <el-tag type="warning" effect="light" round size="large" v-if="activeTab === 'SUBMITTED'">待审核 {{ total }} 个教学班</el-tag>
      </div>
    </div>

    <div class="card">
      <el-tabs v-model="activeTab" class="review-tabs" @tab-change="search">
        <el-tab-pane name="SUBMITTED">
          <template #label><span class="tab-label"><i class="dot d-warn"></i>待审核</span></template>
        </el-tab-pane>
        <el-tab-pane name="REJECTED">
          <template #label><span class="tab-label"><i class="dot d-danger"></i>已驳回</span></template>
        </el-tab-pane>
        <el-tab-pane name="PUBLISHED">
          <template #label><span class="tab-label"><i class="dot d-ok"></i>已发布</span></template>
        </el-tab-pane>
        <el-tab-pane name="DRAFT">
          <template #label><span class="tab-label"><i class="dot d-info"></i>草稿中</span></template>
        </el-tab-pane>
      </el-tabs>

      <div class="toolbar">
        <el-select v-model="query.semesterId" placeholder="全部学期" clearable style="width: 220px" @change="search">
          <el-option v-for="s in semesters" :key="s.id" :label="s.name + (s.isCurrent === 1 ? '（当前学期）' : '')" :value="s.id" />
        </el-select>
        <el-input v-model="query.keyword" placeholder="搜索课程名称 / 教师" :prefix-icon="Search" clearable @keyup.enter="search" @clear="search" />
        <el-button :icon="Search" @click="search">查询</el-button>
        <div class="spacer"></div>
        <span class="muted">共 {{ total }} 条记录</span>
      </div>

      <el-table v-loading="loading" :data="list" stripe style="width: 100%">
        <el-table-column label="课程" min-width="190">
          <template #default="{ row }">
            <div class="cell-main">{{ row.courseName }}</div>
            <div class="cell-sub">{{ row.courseCode }} · {{ row.credit }} 学分 · {{ row.courseType }}</div>
          </template>
        </el-table-column>
        <el-table-column label="任课教师" width="120">
          <template #default="{ row }">
            <div>{{ row.teacherName }}</div>
            <div class="cell-sub">{{ row.deptName }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="semesterName" label="学期" width="175" />
        <el-table-column label="成绩录入进度" width="150">
          <template #default="{ row }">
            <div class="prog-cell">
              <span class="num"><b>{{ row.gradedCount || 0 }}</b> / {{ row.enrolledCount || 0 }} 人</span>
              <el-progress :percentage="row.enrolledCount ? Math.round(((row.gradedCount || 0) / row.enrolledCount) * 100) : 0" :stroke-width="5" :show-text="false" :color="row.gradedCount === row.enrolledCount ? '#22b573' : '#3d6df2'" />
            </div>
          </template>
        </el-table-column>
        <el-table-column label="成绩状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="statusMeta(row.gradeStatus).type" effect="light" size="small" round>{{ statusMeta(row.gradeStatus).label }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="230" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" :icon="View" @click="router.push(`/admin/offering/${row.id}`)">查看明细</el-button>
            <template v-if="row.gradeStatus === 'SUBMITTED'">
              <el-button link type="success" :icon="CircleCheck" @click="openReview(row, true)">通过</el-button>
              <el-button link type="danger" :icon="CircleClose" @click="openReview(row, false)">驳回</el-button>
            </template>
            <el-button v-if="row.gradeStatus === 'PUBLISHED'" link type="warning" :icon="RefreshLeft" @click="openWithdraw(row)">撤回</el-button>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty :description="emptyText" :image-size="84" />
        </template>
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

    <!-- 审核对话框 -->
    <el-dialog v-model="reviewVisible" :title="reviewForm.approved ? '审核通过并发布成绩' : '驳回成绩修改'" width="580px" destroy-on-close>
      <div class="rv-summary" v-if="current">
        <div class="rv-title"><b>{{ current.courseName }}</b> · {{ current.teacherName }} · {{ current.semesterName }}</div>
        <div class="rv-stats" v-if="rvStats">
          <div><span>名单人数</span><b>{{ current.enrolledCount }} 人</b></div>
          <div><span>已录成绩</span><b>{{ rvStats.gradedCount }} 人</b></div>
          <div><span>平均分</span><b>{{ fmtScore(rvStats.avgScore) }}</b></div>
          <div><span>及格率</span><b>{{ rvStats.passRate != null ? fmtNum(rvStats.passRate, 1) + '%' : '—' }}</b></div>
          <div><span>优秀率</span><b>{{ rvStats.excellentRate != null ? fmtNum(rvStats.excellentRate, 1) + '%' : '—' }}</b></div>
        </div>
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
      <el-alert type="warning" :closable="false" show-icon title="撤回后成绩将退回“草稿”状态，学生暂时无法查询，需任课教师修改后重新提交审核。" style="margin-bottom: 14px" />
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
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search, View, CircleCheck, CircleClose, RefreshLeft } from '@element-plus/icons-vue'
import { pageOfferings, listSemesters, offeringStats, reviewGrades, withdrawOffering } from '../../api'
import { GRADE_STATUS, fmtNum, fmtScore } from '../../utils/format'

const router = useRouter()
const activeTab = ref('SUBMITTED')
const list = ref([])
const total = ref(0)
const loading = ref(false)
const semesters = ref([])
const query = reactive({ page: 1, size: 10, semesterId: null, keyword: '' })

const emptyText = computed(() => {
  const map = { SUBMITTED: '暂无待审核的教学班，所有提交均已处理', REJECTED: '暂无被驳回的教学班', PUBLISHED: '暂无已发布的教学班', DRAFT: '暂无处于草稿状态的教学班' }
  return map[activeTab.value] || '暂无数据'
})

function statusMeta(status) {
  return GRADE_STATUS[status] || { label: '草稿', type: 'info' }
}

async function load() {
  loading.value = true
  try {
    const res = await pageOfferings({
      page: query.page,
      size: query.size,
      gradeStatus: activeTab.value,
      semesterId: query.semesterId || undefined,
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

/* ---------- 审核 ---------- */
const reviewVisible = ref(false)
const reviewing = ref(false)
const current = ref(null)
const rvStats = ref(null)
const reviewForm = reactive({ approved: true, comment: '' })

async function openReview(row, approved) {
  current.value = row
  rvStats.value = null
  reviewForm.approved = approved
  reviewForm.comment = approved ? '成绩核对无误，同意发布' : ''
  reviewVisible.value = true
  try {
    const res = await offeringStats(row.id)
    rvStats.value = res.data
  } catch (e) {
    // 忽略
  }
}

async function submitReview() {
  if (!current.value) return
  if (!reviewForm.approved && !reviewForm.comment.trim()) {
    ElMessage.warning('驳回成绩时必须填写驳回原因')
    return
  }
  reviewing.value = true
  try {
    await reviewGrades({ offeringId: current.value.id, approved: reviewForm.approved, comment: reviewForm.comment.trim() })
    ElMessage.success(reviewForm.approved ? '审核通过，成绩已发布' : '已驳回给任课教师')
    reviewVisible.value = false
    load()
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

function openWithdraw(row) {
  current.value = row
  withdrawReason.value = ''
  withdrawVisible.value = true
}

async function submitWithdraw() {
  if (!current.value) return
  withdrawing.value = true
  try {
    await withdrawOffering(current.value.id, withdrawReason.value.trim() || undefined)
    ElMessage.success('已撤回发布，成绩退回草稿状态')
    withdrawVisible.value = false
    load()
  } catch (e) {
    // 忽略
  } finally {
    withdrawing.value = false
  }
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
  load()
})
</script>

<style scoped>
.review-tabs {
  margin-bottom: 4px;
}
.review-tabs :deep(.el-tabs__header) {
  margin-bottom: 14px;
}
.review-tabs :deep(.el-tabs__item) {
  font-size: 14.5px;
  height: 42px;
}
.tab-label {
  display: inline-flex;
  align-items: center;
  gap: 7px;
}
.dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  display: inline-block;
}
.d-warn {
  background: #f59e0b;
}
.d-danger {
  background: #ef4444;
}
.d-ok {
  background: #22b573;
}
.d-info {
  background: #9aa6bc;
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
.prog-cell {
  display: flex;
  flex-direction: column;
  gap: 5px;
  font-size: 12.5px;
  color: var(--c-muted);
}
.prog-cell b {
  color: var(--c-ink);
  font-weight: 700;
}

.rv-summary {
  background: #f6f8fc;
  border-radius: 11px;
  padding: 13px 15px;
  margin-bottom: 16px;
}
.rv-title {
  font-size: 14px;
  color: var(--c-ink);
}
.rv-stats {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 8px;
  margin-top: 12px;
}
.rv-stats > div {
  background: #fff;
  border-radius: 8px;
  padding: 8px 6px;
  text-align: center;
  border: 1px solid #edf1f8;
}
.rv-stats span {
  display: block;
  font-size: 11.5px;
  color: var(--c-muted);
  margin-bottom: 3px;
  white-space: nowrap;
}
.rv-stats b {
  font-size: 15px;
  color: var(--c-ink);
  font-variant-numeric: tabular-nums;
  white-space: nowrap;
}
@media (max-width: 560px) {
  .rv-stats {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }
}
</style>