<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>教学班管理</h2>
        <p class="sub">教学班是课程在某一学期的具体开课实例，管理授课教师、上课安排、选课名单与成绩状态</p>
      </div>
      <div class="page-head-actions">
        <el-button type="primary" :icon="Plus" @click="openCreate">新增教学班</el-button>
      </div>
    </div>

    <div class="card">
      <div class="toolbar">
        <el-select v-model="query.semesterId" placeholder="全部学期" clearable style="width: 210px" @change="search">
          <el-option v-for="s in semesters" :key="s.id" :label="s.name" :value="s.id" />
        </el-select>
        <el-select v-model="query.deptId" placeholder="开课学院" clearable @change="search">
          <el-option v-for="d in depts" :key="d.id" :label="d.deptName" :value="d.id" />
        </el-select>
        <el-select v-model="query.gradeStatus" placeholder="成绩状态" clearable style="width: 130px" @change="search">
          <el-option v-for="o in GRADE_STATUS_OPTIONS" :key="o.value" :label="o.label" :value="o.value" />
        </el-select>
        <el-input v-model="query.keyword" placeholder="搜索课程 / 教师" :prefix-icon="Search" clearable @keyup.enter="search" @clear="search" />
        <el-button :icon="Search" @click="search">查询</el-button>
        <div class="spacer"></div>
        <span class="muted">共 {{ total }} 个教学班</span>
      </div>

      <el-table v-loading="loading" :data="list" stripe style="width: 100%">
        <el-table-column label="课程" min-width="166" fixed="left">
          <template #default="{ row }">
            <div class="cell-main">{{ row.courseName }}</div>
            <div class="cell-sub">{{ row.courseCode }} · {{ row.credit }} 学分 · {{ row.courseType }}</div>
          </template>
        </el-table-column>
        <el-table-column label="授课教师" width="132">
          <template #default="{ row }">
            <div>{{ row.teacherName }}</div>
            <div class="cell-sub">{{ row.deptName }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="semesterName" label="学期" width="192">
          <template #default="{ row }"><span class="sem-text">{{ row.semesterName }}</span></template>
        </el-table-column>
        <el-table-column label="上课安排" min-width="134">
          <template #default="{ row }">
            <div>{{ row.schedule || '—' }}</div>
            <div class="cell-sub">{{ row.location || '—' }}</div>
          </template>
        </el-table-column>
        <el-table-column label="选课人数" width="90" align="center">
          <template #default="{ row }">
            <span class="num"><b>{{ row.enrolledCount || 0 }}</b> / {{ row.capacity }}</span>
          </template>
        </el-table-column>
        <el-table-column label="成绩录入" width="96" align="center">
          <template #default="{ row }">
            <span class="num">{{ row.gradedCount || 0 }} / {{ row.enrolledCount || 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column label="成绩状态" width="92" align="center">
          <template #default="{ row }">
            <el-tag :type="statusMeta(row.gradeStatus).type" effect="light" size="small" round>{{ statusMeta(row.gradeStatus).label }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="198" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openRoster(row)">名单</el-button>
            <el-button link type="primary" @click="router.push(`/admin/offering/${row.id}`)">成绩</el-button>
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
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

    <!-- 新增 / 编辑教学班 -->
    <el-dialog v-model="dialog" :title="form.id ? '编辑教学班' : '新增教学班'" width="620px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="96px">
        <el-form-item label="课程" prop="courseId">
          <el-select v-model="form.courseId" placeholder="请选择课程" filterable style="width: 100%">
            <el-option v-for="c in courses" :key="c.id" :label="`${c.courseName}（${c.courseCode} · ${c.credit} 学分）`" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="授课教师" prop="teacherId">
          <el-select v-model="form.teacherId" placeholder="请选择授课教师" filterable style="width: 100%">
            <el-option v-for="t in teachers" :key="t.id" :label="`${t.name}（${t.title} · ${t.deptName}）`" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="开课学期" prop="semesterId">
          <el-select v-model="form.semesterId" placeholder="请选择学期" style="width: 100%">
            <el-option v-for="s in semesters" :key="s.id" :label="s.name + (s.isCurrent === 1 ? '（当前学期）' : '')" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-row :gutter="16">
          <el-col :xs="24" :sm="12">
            <el-form-item label="容量上限" prop="capacity">
              <el-input-number v-model="form.capacity" :min="1" :max="300" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="上课地点" prop="location">
              <el-input v-model="form.location" placeholder="如 主楼A201" maxlength="50" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="上课时间" prop="schedule">
          <el-input v-model="form.schedule" placeholder="如 周一 3-4节" maxlength="50" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">保存</el-button>
      </template>
    </el-dialog>

    <!-- 选课名单管理 -->
    <el-dialog v-model="rosterVisible" width="860px" top="6vh" destroy-on-close class="roster-dialog">
      <template #header>
        <div class="roster-head">
          <div>
            <div class="roster-title">
              {{ sheet?.offering?.courseName || '教学班' }} · 选课名单
              <el-tag v-if="sheet?.offering" :type="statusMeta(sheet.offering.gradeStatus).type" effect="light" size="small" round style="margin-left: 8px">
                {{ statusMeta(sheet.offering.gradeStatus).label }}
              </el-tag>
            </div>
            <div class="roster-sub" v-if="sheet?.offering">
              {{ sheet.offering.semesterName }} · {{ sheet.offering.teacherName }} · {{ sheet.offering.schedule || '待定时间' }} · {{ sheet.offering.location || '待定地点' }}
            </div>
          </div>
          <div class="roster-count">
            <span>已选 <b>{{ sheet?.students?.length || 0 }}</b> 人</span>
            <span class="muted">容量 {{ sheet?.offering?.capacity || 0 }} 人</span>
          </div>
        </div>
      </template>

      <div v-loading="rosterLoading">
        <el-alert
          v-if="sheet && !sheet.canEdit"
          type="info"
          :closable="false"
          show-icon
          style="margin-bottom: 12px"
          :title="sheet.offering?.gradeStatus === 'PUBLISHED' ? '该教学班成绩已发布，名单已锁定，不能新增或移除学生。' : '该教学班成绩已提交审核，名单暂时锁定，待教务审核后处理。'"
        />
        <el-alert
          v-else-if="sheet && sheet.offering?.gradeStatus === 'REJECTED'"
          type="warning"
          :closable="false"
          show-icon
          style="margin-bottom: 12px"
          title="该教学班成绩已被教务驳回，可在草稿或已驳回状态下调整名单并修改成绩后重新提交。"
        />

        <div v-if="sheet?.canEdit" class="roster-ops">
          <div class="op-group">
            <div class="op-label"><el-icon><Collection /></el-icon>按班级批量导入</div>
            <div class="op-row">
              <el-select v-model="batchClassId" placeholder="选择班级" filterable style="flex: 1">
                <el-option v-for="c in classes" :key="c.id" :label="`${c.className}（${c.majorName || ''}）`" :value="c.id" />
              </el-select>
              <el-button type="primary" plain :disabled="!batchClassId" @click="importClass">导入名单</el-button>
            </div>
          </div>
          <div class="op-group">
            <div class="op-label"><el-icon><User /></el-icon>添加单个学生</div>
            <div class="op-row">
              <el-select v-model="addStudentId" placeholder="输入学号或姓名搜索" filterable style="flex: 1">
                <el-option v-for="s in allStudents" :key="s.id" :label="`${s.studentNo} ${s.name}（${s.className}）`" :value="s.id" />
              </el-select>
              <el-button type="primary" plain :disabled="!addStudentId" @click="addOne">添加学生</el-button>
            </div>
          </div>
        </div>

        <el-table :data="sheet?.students || []" stripe max-height="420" style="width: 100%">
          <el-table-column type="index" label="#" width="52" align="center" />
          <el-table-column prop="studentNo" label="学号" width="110" />
          <el-table-column prop="studentName" label="姓名" width="90">
            <template #default="{ row }">
              <span style="font-weight: 600; color: var(--c-ink)">{{ row.studentName }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="className" label="班级" width="100" />
          <el-table-column label="平时" width="76" align="center">
            <template #default="{ row }">{{ fmtScore(row.usualScore) }}</template>
          </el-table-column>
          <el-table-column label="期末" width="76" align="center">
            <template #default="{ row }">{{ fmtScore(row.examScore) }}</template>
          </el-table-column>
          <el-table-column label="总评" width="80" align="center">
            <template #default="{ row }">
              <span class="num" :style="{ color: row.totalScore != null && row.totalScore < 60 ? '#ef4444' : '', fontWeight: row.totalScore != null ? 600 : 400 }">{{ fmtScore(row.totalScore) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="等级" width="84" align="center">
            <template #default="{ row }">
              <el-tag v-if="row.gradeLevel" :type="gradeLevelType(row.gradeLevel)" effect="light" size="small" round>{{ row.gradeLevel }}</el-tag>
              <span v-else class="muted">—</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="84" align="center" fixed="right">
            <template #default="{ row }">
              <el-button
                v-if="sheet?.canEdit"
                link
                type="danger"
                :disabled="row.totalScore !== null && row.totalScore !== undefined"
                :title="row.totalScore !== null && row.totalScore !== undefined ? '已录入成绩，不可移除' : ''"
                @click="removeStudent(row)"
              >
                移除
              </el-button>
              <span v-else class="muted">—</span>
            </template>
          </el-table-column>
          <template #empty>
            <el-empty description="暂无选课学生，可通过上方“按班级批量导入”快速添加" :image-size="70" />
          </template>
        </el-table>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Edit, Delete, UserFilled, View, Collection, User } from '@element-plus/icons-vue'
import {
  pageOfferings,
  createOffering,
  updateOffering,
  deleteOffering,
  getOfferingStudents,
  addEnrollment,
  batchEnrollClass,
  removeEnrollment,
  listSemesters,
  listDepartments,
  courseOptions,
  teacherOptions,
  classOptions,
  pageStudents
} from '../../api'
import { GRADE_STATUS, GRADE_STATUS_OPTIONS, fmtScore, gradeLevelType } from '../../utils/format'

const router = useRouter()
const list = ref([])
const total = ref(0)
const loading = ref(false)
const semesters = ref([])
const depts = ref([])
const courses = ref([])
const teachers = ref([])
const classes = ref([])
const allStudents = ref([])

const query = reactive({ page: 1, size: 10, semesterId: null, deptId: null, gradeStatus: null, keyword: '' })

const dialog = ref(false)
const saving = ref(false)
const formRef = ref(null)
const emptyForm = () => ({ id: null, courseId: null, teacherId: null, semesterId: null, capacity: 40, location: '', schedule: '' })
const form = reactive(emptyForm())

const rules = {
  courseId: [{ required: true, message: '请选择课程', trigger: 'change' }],
  teacherId: [{ required: true, message: '请选择授课教师', trigger: 'change' }],
  semesterId: [{ required: true, message: '请选择开课学期', trigger: 'change' }],
  capacity: [{ required: true, message: '请输入容量上限', trigger: 'blur' }]
}

/* ---------- 名单管理 ---------- */
const rosterVisible = ref(false)
const rosterLoading = ref(false)
const sheet = ref(null)
const currentOffering = ref(null)
const batchClassId = ref(null)
const addStudentId = ref(null)

function statusMeta(status) {
  return GRADE_STATUS[status] || { label: '草稿', type: 'info' }
}

async function load() {
  loading.value = true
  try {
    const res = await pageOfferings({
      page: query.page,
      size: query.size,
      semesterId: query.semesterId || undefined,
      deptId: query.deptId || undefined,
      gradeStatus: query.gradeStatus || undefined,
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

function openCreate() {
  Object.assign(form, emptyForm())
  const cur = semesters.value.find((s) => s.isCurrent === 1)
  form.semesterId = cur ? cur.id : null
  dialog.value = true
}

function openEdit(row) {
  Object.assign(form, emptyForm(), {
    id: row.id,
    courseId: row.courseId,
    teacherId: row.teacherId,
    semesterId: row.semesterId,
    capacity: row.capacity,
    location: row.location || '',
    schedule: row.schedule || ''
  })
  dialog.value = true
}

async function submit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    if (form.id) {
      await updateOffering(form.id, { ...form })
      ElMessage.success('教学班信息已更新')
    } else {
      await createOffering({ ...form })
      ElMessage.success('教学班创建成功，请继续导入选课名单')
    }
    dialog.value = false
    load()
  } catch (e) {
    // 忽略
  } finally {
    saving.value = false
  }
}

function remove(row) {
  ElMessageBox.confirm(`确定删除“${row.courseName}（${row.teacherName} · ${row.semesterName}）”教学班吗？若已有选课学生或成绩记录将无法删除。`, '删除确认', {
    type: 'warning',
    confirmButtonText: '删除',
    cancelButtonText: '取消'
  })
    .then(async () => {
      await deleteOffering(row.id)
      ElMessage.success('教学班已删除')
      load()
    })
    .catch(() => {})
}

async function loadRoster(offeringId) {
  rosterLoading.value = true
  try {
    const res = await getOfferingStudents(offeringId)
    sheet.value = res.data
  } catch (e) {
    // 忽略
  } finally {
    rosterLoading.value = false
  }
}

async function openRoster(row) {
  currentOffering.value = row
  sheet.value = null
  batchClassId.value = null
  addStudentId.value = null
  rosterVisible.value = true
  await loadRoster(row.id)
  if (!allStudents.value.length) {
    try {
      const res = await pageStudents({ page: 1, size: 500 })
      allStudents.value = res.data.records || []
    } catch (e) {
      // 忽略
    }
  }
}

async function refreshAfterChange() {
  if (currentOffering.value) await loadRoster(currentOffering.value.id)
  load()
}

function importClass() {
  const c = classes.value.find((x) => x.id === batchClassId.value)
  ElMessageBox.confirm(`确定将班级“${c?.className || ''}”的全部在读学生导入本教学班吗？已在本班的学生会自动跳过。`, '按班级导入名单', {
    type: 'info',
    confirmButtonText: '导入',
    cancelButtonText: '取消'
  })
    .then(async () => {
      const res = await batchEnrollClass({ offeringId: currentOffering.value.id, classId: batchClassId.value })
      ElMessage.success(res.message || '导入成功')
      batchClassId.value = null
      await refreshAfterChange()
    })
    .catch(() => {})
}

async function addOne() {
  const stu = allStudents.value.find((s) => s.id === addStudentId.value)
  if (!stu) return
  try {
    await addEnrollment({ offeringId: currentOffering.value.id, classId: stu.classId, studentId: stu.id })
    ElMessage.success(`已添加学生 ${stu.name}`)
    addStudentId.value = null
    await refreshAfterChange()
  } catch (e) {
    // 忽略
  }
}

function removeStudent(row) {
  ElMessageBox.confirm(`确定将“${row.studentName}（${row.studentNo}）”移出本教学班吗？`, '移除学生', {
    type: 'warning',
    confirmButtonText: '移除',
    cancelButtonText: '取消'
  })
    .then(async () => {
      await removeEnrollment(row.id)
      ElMessage.success('学生已移出教学班')
      await refreshAfterChange()
    })
    .catch(() => {})
}

onMounted(async () => {
  try {
    const [s, d, c, t, cl] = await Promise.all([listSemesters(), listDepartments(), courseOptions(), teacherOptions(), classOptions()])
    semesters.value = s.data || []
    depts.value = d.data || []
    courses.value = c.data || []
    teachers.value = t.data || []
    classes.value = cl.data || []
    const cur = semesters.value.find((x) => x.isCurrent === 1) || semesters.value[0]
    query.semesterId = cur ? cur.id : null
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
.sem-text {
  white-space: nowrap;
  font-size: 13.5px;
}

.roster-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
  padding-right: 30px;
}
.roster-title {
  font-size: 17px;
  font-weight: 700;
  color: var(--c-ink);
  display: flex;
  align-items: center;
  flex-wrap: wrap;
}
.roster-sub {
  font-size: 12.5px;
  color: var(--c-muted);
  margin-top: 6px;
}
.roster-count {
  display: flex;
  align-items: baseline;
  gap: 10px;
  font-size: 13px;
  white-space: nowrap;
}
.roster-count b {
  font-size: 20px;
  color: var(--c-primary);
  font-weight: 800;
}

.roster-ops {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  margin-bottom: 14px;
}
.op-group {
  background: #f7f9fd;
  border: 1px solid #edf1f8;
  border-radius: 11px;
  padding: 10px 12px 12px;
  min-width: 0;
}
.op-label {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 12.5px;
  font-weight: 600;
  color: #4a566e;
  margin-bottom: 8px;
}
.op-row {
  display: flex;
  gap: 8px;
}

@media (max-width: 700px) {
  .roster-ops {
    grid-template-columns: 1fr;
  }
}
</style>