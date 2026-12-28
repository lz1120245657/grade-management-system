<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>教师管理</h2>
        <p class="sub">维护任课教师档案与登录账号，新增教师后可使用工号登录系统（初始密码 123456）</p>
      </div>
      <div class="page-head-actions">
        <el-button type="primary" :icon="Plus" @click="openCreate">新增教师</el-button>
      </div>
    </div>

    <div class="card">
      <div class="toolbar">
        <el-input v-model="query.keyword" placeholder="姓名 / 工号" :prefix-icon="Search" clearable @keyup.enter="search" @clear="search" />
        <el-select v-model="query.deptId" placeholder="全部学院" clearable @change="search">
          <el-option v-for="d in depts" :key="d.id" :label="d.deptName" :value="d.id" />
        </el-select>
        <el-button :icon="Search" @click="search">查询</el-button>
        <div class="spacer"></div>
        <span class="muted">共 {{ total }} 名教师</span>
      </div>

      <el-table v-loading="loading" :data="list" stripe style="width: 100%">
        <el-table-column prop="teacherNo" label="工号" width="96" />
        <el-table-column prop="name" label="姓名" width="84">
          <template #default="{ row }">
            <span style="font-weight: 600; color: var(--c-ink)">{{ row.name }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="gender" label="性别" width="60" align="center" />
        <el-table-column prop="deptName" label="所属学院" min-width="140" show-overflow-tooltip />
        <el-table-column prop="title" label="职称" width="90">
          <template #default="{ row }">
            <el-tag type="primary" effect="plain" size="small" round>{{ row.title }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" width="116" />
        <el-table-column prop="email" label="邮箱" min-width="144" show-overflow-tooltip />
        <el-table-column prop="offeringCount" label="授课门次" width="84" align="center" />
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
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          background
          @size-change="load"
          @current-change="load"
        />
      </div>
    </div>

    <el-dialog v-model="dialog" :title="form.id ? '编辑教师' : '新增教师'" width="620px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-row :gutter="16">
          <el-col :xs="24" :sm="12">
            <el-form-item label="工号" prop="teacherNo">
              <el-input v-model="form.teacherNo" placeholder="如 t2013" maxlength="20" :disabled="!!form.id" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="姓名" prop="name">
              <el-input v-model="form.name" placeholder="教师姓名" maxlength="20" />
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
            <el-form-item label="职称" prop="title">
              <el-select v-model="form.title" style="width: 100%">
                <el-option v-for="t in TITLES" :key="t" :label="t" :value="t" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="24">
            <el-form-item label="所属学院" prop="deptId">
              <el-select v-model="form.deptId" placeholder="请选择所属学院" style="width: 100%">
                <el-option v-for="d in depts" :key="d.id" :label="d.deptName" :value="d.id" />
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
          保存后系统将自动创建登录账号（账号为工号，初始密码 123456）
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Edit, Delete, Key, InfoFilled } from '@element-plus/icons-vue'
import {
  pageTeachers,
  createTeacher,
  updateTeacher,
  deleteTeacher,
  resetTeacherPassword,
  listDepartments
} from '../../api'
import { TITLES } from '../../utils/format'

const list = ref([])
const total = ref(0)
const loading = ref(false)
const depts = ref([])
const query = reactive({ page: 1, size: 10, keyword: '', deptId: null })

const dialog = ref(false)
const saving = ref(false)
const formRef = ref(null)
const emptyForm = () => ({ id: null, teacherNo: '', name: '', gender: '男', deptId: null, title: '讲师', phone: '', email: '' })
const form = reactive(emptyForm())

const rules = {
  teacherNo: [{ required: true, message: '请输入工号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  deptId: [{ required: true, message: '请选择所属学院', trigger: 'change' }],
  title: [{ required: true, message: '请选择职称', trigger: 'change' }],
  phone: [{ pattern: /^$|^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }]
}

async function load() {
  loading.value = true
  try {
    const res = await pageTeachers({ page: query.page, size: query.size, keyword: query.keyword || undefined, deptId: query.deptId || undefined })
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
  dialog.value = true
}

function openEdit(row) {
  Object.assign(form, emptyForm(), {
    id: row.id,
    teacherNo: row.teacherNo,
    name: row.name,
    gender: row.gender || '男',
    deptId: row.deptId,
    title: row.title,
    phone: row.phone || '',
    email: row.email || ''
  })
  dialog.value = true
}

async function submit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    if (form.id) {
      await updateTeacher(form.id, { ...form })
      ElMessage.success('教师信息已更新')
    } else {
      await createTeacher({ ...form })
      ElMessage.success('教师新增成功，初始密码为 123456')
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
  ElMessageBox.confirm(`确定将教师“${row.name}（${row.teacherNo}）”的登录密码重置为 123456 吗？`, '重置密码', {
    type: 'warning',
    confirmButtonText: '重置',
    cancelButtonText: '取消'
  })
    .then(async () => {
      await resetTeacherPassword(row.id)
      ElMessage.success('密码已重置为 123456')
    })
    .catch(() => {})
}

function remove(row) {
  ElMessageBox.confirm(`确定删除教师“${row.name}（${row.teacherNo}）”吗？若其仍承担教学班授课任务，将无法删除。`, '删除确认', {
    type: 'warning',
    confirmButtonText: '删除',
    cancelButtonText: '取消'
  })
    .then(async () => {
      await deleteTeacher(row.id)
      ElMessage.success('教师已删除')
      load()
    })
    .catch(() => {})
}

onMounted(async () => {
  try {
    const res = await listDepartments()
    depts.value = res.data || []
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