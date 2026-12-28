<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>学生管理</h2>
        <p class="sub">维护学生学籍信息与账号状态，新增学生后系统自动开通账号（初始密码 123456）</p>
      </div>
      <div class="page-head-actions">
        <el-button type="primary" :icon="Plus" @click="openCreate">新增学生</el-button>
      </div>
    </div>

    <div class="card">
      <div class="toolbar">
        <el-input v-model="query.keyword" placeholder="学号 / 姓名" :prefix-icon="Search" clearable style="width: 150px" @keyup.enter="search" @clear="search" />
        <el-select v-model="query.deptId" placeholder="全部学院" clearable style="width: 152px" @change="onFilterDept">
          <el-option v-for="d in depts" :key="d.id" :label="d.deptName" :value="d.id" />
        </el-select>
        <el-select v-model="query.majorId" placeholder="全部专业" clearable style="width: 152px" @change="onFilterMajor">
          <el-option v-for="m in filterMajors" :key="m.id" :label="m.majorName" :value="m.id" />
        </el-select>
        <el-select v-model="query.classId" placeholder="全部班级" clearable style="width: 116px" @change="search">
          <el-option v-for="c in filterClasses" :key="c.id" :label="c.className" :value="c.id" />
        </el-select>
        <el-select v-model="query.status" placeholder="学籍状态" clearable style="width: 112px" @change="search">
          <el-option v-for="s in STUDENT_STATUS" :key="s" :label="s" :value="s" />
        </el-select>
        <el-button :icon="Search" @click="search">查询</el-button>
        <div class="spacer"></div>
        <span class="muted">共 {{ total }} 名学生</span>
      </div>

      <el-table v-loading="loading" :data="list" stripe style="width: 100%">
        <el-table-column prop="studentNo" label="学号" width="96" fixed="left" />
        <el-table-column prop="name" label="姓名" width="72" fixed="left">
          <template #default="{ row }">
            <span style="font-weight: 600; color: var(--c-ink)">{{ row.name }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="gender" label="性别" width="56" align="center" />
        <el-table-column prop="className" label="班级" width="96" />
        <el-table-column prop="majorName" label="专业" min-width="104" show-overflow-tooltip />
        <el-table-column prop="deptName" label="学院" min-width="112" show-overflow-tooltip />
        <el-table-column prop="enrollmentYear" label="入学年份" width="88" align="center" />
        <el-table-column prop="phone" label="手机号" width="116" />
        <el-table-column prop="status" label="状态" width="72" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === '在读' ? 'success' : row.status === '休学' ? 'warning' : 'info'" effect="light" size="small" round>{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="188" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="warning" @click="resetPwd(row)">重置密码</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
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

    <el-dialog v-model="dialog" :title="form.id ? '编辑学生' : '新增学生'" width="620px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-row :gutter="16">
          <el-col :xs="24" :sm="12">
            <el-form-item label="学号" prop="studentNo">
              <el-input v-model="form.studentNo" placeholder="8-12 位数字" maxlength="12" :disabled="!!form.id" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="姓名" prop="name">
              <el-input v-model="form.name" placeholder="学生姓名" maxlength="20" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="性别" prop="gender">
              <el-radio-group v-model="form.gender">
                <el-radio value="男">男</el-radio>
                <el-radio value="女">女</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="学籍状态" prop="status">
              <el-select v-model="form.status" style="width: 100%">
                <el-option v-for="s in STUDENT_STATUS" :key="s" :label="s" :value="s" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="24">
            <el-form-item label="所属班级" prop="classId">
              <el-select v-model="form.classId" placeholder="请选择班级" filterable style="width: 100%">
                <el-option-group v-for="g in classGroups" :key="g.label" :label="g.label">
                  <el-option v-for="c in g.items" :key="c.id" :label="`${c.className}（${c.grade}级）`" :value="c.id" />
                </el-option-group>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="form.phone" placeholder="选填" maxlength="11" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="form.email" placeholder="选填" maxlength="60" />
            </el-form-item>
          </el-col>
        </el-row>
        <div v-if="!form.id" class="form-tip">
          <el-icon><InfoFilled /></el-icon>
          保存后系统将自动创建登录账号（账号为学号，初始密码 123456）
        </div>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Edit, Delete, Key, InfoFilled } from '@element-plus/icons-vue'
import {
  pageStudents,
  createStudent,
  updateStudent,
  deleteStudent,
  resetStudentPassword,
  listDepartments,
  majorOptions,
  classOptions
} from '../../api'
import { STUDENT_STATUS } from '../../utils/format'

const list = ref([])
const total = ref(0)
const loading = ref(false)
const depts = ref([])
const majors = ref([])
const classes = ref([])
const query = reactive({ page: 1, size: 10, keyword: '', deptId: null, majorId: null, classId: null, status: null })

const dialog = ref(false)
const saving = ref(false)
const formRef = ref(null)
const emptyForm = () => ({ id: null, studentNo: '', name: '', gender: '男', classId: null, phone: '', email: '', status: '在读' })
const form = reactive(emptyForm())

const filterMajors = computed(() => (query.deptId ? majors.value.filter((m) => m.deptId === query.deptId) : majors.value))
const filterClasses = computed(() => {
  if (query.majorId) return classes.value.filter((c) => c.majorId === query.majorId)
  if (query.deptId) {
    const ids = filterMajors.value.map((m) => m.id)
    return classes.value.filter((c) => ids.includes(c.majorId))
  }
  return classes.value
})

const classGroups = computed(() => {
  const map = {}
  classes.value.forEach((c) => {
    const key = `${c.deptName || '其他学院'} · ${c.majorName || ''}`
    if (!map[key]) map[key] = []
    map[key].push(c)
  })
  return Object.keys(map).map((label) => ({ label, items: map[label] }))
})

const rules = {
  studentNo: [
    { required: true, message: '请输入学号', trigger: 'blur' },
    { pattern: /^\d{8,12}$/, message: '学号应为 8-12 位数字', trigger: 'blur' }
  ],
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  classId: [{ required: true, message: '请选择所属班级', trigger: 'change' }],
  phone: [{ pattern: /^$|^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }]
}

async function load() {
  loading.value = true
  try {
    const res = await pageStudents({
      page: query.page,
      size: query.size,
      keyword: query.keyword || undefined,
      deptId: query.deptId || undefined,
      majorId: query.majorId || undefined,
      classId: query.classId || undefined,
      status: query.status || undefined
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

function onFilterDept() {
  query.majorId = null
  query.classId = null
  search()
}

function onFilterMajor() {
  query.classId = null
  search()
}

function openCreate() {
  Object.assign(form, emptyForm())
  dialog.value = true
}

function openEdit(row) {
  Object.assign(form, emptyForm(), {
    id: row.id,
    studentNo: row.studentNo,
    name: row.name,
    gender: row.gender || '男',
    classId: row.classId,
    phone: row.phone || '',
    email: row.email || '',
    status: row.status || '在读'
  })
  dialog.value = true
}

async function submit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    const payload = { ...form }
    if (form.id) {
      await updateStudent(form.id, payload)
      ElMessage.success('学生信息已更新')
    } else {
      await createStudent(payload)
      ElMessage.success('学生新增成功，初始密码为 123456')
    }
    dialog.value = false
    load()
  } catch (e) {
    // 忽略
  } finally {
    saving.value = false
  }
}

function resetPwd(row) {
  ElMessageBox.confirm(`确定将学生“${row.name}（${row.studentNo}）”的登录密码重置为 123456 吗？`, '重置密码', {
    type: 'warning',
    confirmButtonText: '重置',
    cancelButtonText: '取消'
  })
    .then(async () => {
      await resetStudentPassword(row.id)
      ElMessage.success('密码已重置为 123456')
    })
    .catch(() => {})
}

function remove(row) {
  ElMessageBox.confirm(`确定删除学生“${row.name}（${row.studentNo}）”吗？已产生成绩记录的学生不可删除。`, '删除确认', {
    type: 'warning',
    confirmButtonText: '删除',
    cancelButtonText: '取消'
  })
    .then(async () => {
      await deleteStudent(row.id)
      ElMessage.success('学生已删除')
      load()
    })
    .catch(() => {})
}

onMounted(async () => {
  try {
    const [d, m, c] = await Promise.all([listDepartments(), majorOptions(), classOptions()])
    depts.value = d.data || []
    majors.value = m.data || []
    classes.value = c.data || []
  } catch (e) {
    // 忽略
  }
  load()
})
</script>

<style scoped>
.form-tip {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 9px 12px;
  border-radius: 8px;
  background: #f0f5ff;
  color: #4661a8;
  font-size: 12.5px;
  margin-top: 4px;
}
</style>