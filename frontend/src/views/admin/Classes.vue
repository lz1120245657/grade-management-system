<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>班级管理</h2>
        <p class="sub">按“学院—专业—班级”三级结构维护行政班，班级是学生归属与选课导入的基本单位</p>
      </div>
      <div class="page-head-actions">
        <el-button type="primary" :icon="Plus" @click="openCreate">新增班级</el-button>
      </div>
    </div>

    <div class="card">
      <div class="toolbar">
        <el-input v-model="query.keyword" placeholder="搜索班级名称 / 编码 / 辅导员" :prefix-icon="Search" clearable @keyup.enter="search" @clear="search" />
        <el-select v-model="query.deptId" placeholder="全部学院" clearable @change="onDeptChange">
          <el-option v-for="d in depts" :key="d.id" :label="d.deptName" :value="d.id" />
        </el-select>
        <el-select v-model="query.majorId" placeholder="全部专业" clearable @change="search">
          <el-option v-for="m in filterMajors" :key="m.id" :label="m.majorName" :value="m.id" />
        </el-select>
        <el-button :icon="Search" @click="search">查询</el-button>
        <div class="spacer"></div>
        <span class="muted">共 {{ total }} 个班级</span>
      </div>

      <el-table v-loading="loading" :data="list" stripe style="width: 100%">
        <el-table-column prop="classCode" label="班级编码" width="110" />
        <el-table-column prop="className" label="班级名称" width="130">
          <template #default="{ row }">
            <span style="font-weight: 600; color: var(--c-ink)">{{ row.className }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="majorName" label="所属专业" min-width="150" />
        <el-table-column prop="deptName" label="所属学院" min-width="150" />
        <el-table-column prop="grade" label="年级" width="90" align="center">
          <template #default="{ row }">{{ row.grade }} 级</template>
        </el-table-column>
        <el-table-column prop="counselor" label="辅导员" width="100" />
        <el-table-column prop="studentCount" label="学生数" width="90" align="center" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" :icon="Edit" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" :icon="Delete" @click="remove(row)">删除</el-button>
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

    <el-dialog v-model="dialog" :title="form.id ? '编辑班级' : '新增班级'" width="560px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="班级编码" prop="classCode">
          <el-input v-model="form.classCode" placeholder="如 SE2401" maxlength="20" />
        </el-form-item>
        <el-form-item label="班级名称" prop="className">
          <el-input v-model="form.className" placeholder="如 软工2401" maxlength="30" />
        </el-form-item>
        <el-form-item label="所属学院" prop="deptId">
          <el-select v-model="form.deptId" placeholder="请选择学院" style="width: 100%" @change="onFormDeptChange">
            <el-option v-for="d in depts" :key="d.id" :label="d.deptName" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="所属专业" prop="majorId">
          <el-select v-model="form.majorId" placeholder="请选择专业" style="width: 100%" :disabled="!form.deptId">
            <el-option v-for="m in formMajors" :key="m.id" :label="m.majorName" :value="m.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="年级" prop="grade">
          <el-input-number v-model="form.grade" :min="2000" :max="2100" :step="1" />
          <span class="muted" style="margin-left: 10px">表示入学年份，如 2024</span>
        </el-form-item>
        <el-form-item label="辅导员" prop="counselor">
          <el-input v-model="form.counselor" placeholder="辅导员姓名" maxlength="20" />
        </el-form-item>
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
import { Plus, Search, Edit, Delete } from '@element-plus/icons-vue'
import { pageClasses, createClass, updateClass, deleteClass, listDepartments, majorOptions } from '../../api'

const list = ref([])
const total = ref(0)
const loading = ref(false)
const depts = ref([])
const majors = ref([])
const query = reactive({ page: 1, size: 10, keyword: '', deptId: null, majorId: null })

const dialog = ref(false)
const saving = ref(false)
const formRef = ref(null)
const emptyForm = () => ({ id: null, classCode: '', className: '', deptId: null, majorId: null, grade: 2024, counselor: '' })
const form = reactive(emptyForm())

const filterMajors = computed(() => (query.deptId ? majors.value.filter((m) => m.deptId === query.deptId) : majors.value))
const formMajors = computed(() => (form.deptId ? majors.value.filter((m) => m.deptId === form.deptId) : []))

const rules = {
  classCode: [{ required: true, message: '请输入班级编码', trigger: 'blur' }],
  className: [{ required: true, message: '请输入班级名称', trigger: 'blur' }],
  deptId: [{ required: true, message: '请选择所属学院', trigger: 'change' }],
  majorId: [{ required: true, message: '请选择所属专业', trigger: 'change' }],
  grade: [{ required: true, message: '请输入年级', trigger: 'blur' }]
}

async function load() {
  loading.value = true
  try {
    const res = await pageClasses({
      page: query.page,
      size: query.size,
      keyword: query.keyword || undefined,
      deptId: query.deptId || undefined,
      majorId: query.majorId || undefined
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

function onDeptChange() {
  query.majorId = null
  search()
}

function onFormDeptChange() {
  form.majorId = null
}

function openCreate() {
  Object.assign(form, emptyForm())
  dialog.value = true
}

function openEdit(row) {
  Object.assign(form, emptyForm(), { ...row, deptId: row.deptId || majors.value.find((m) => m.id === row.majorId)?.deptId || null })
  dialog.value = true
}

async function submit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    const payload = { ...form }
    if (form.id) {
      await updateClass(form.id, payload)
      ElMessage.success('班级信息已更新')
    } else {
      await createClass(payload)
      ElMessage.success('班级新增成功')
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
  ElMessageBox.confirm(`确定删除班级“${row.className}”吗？班级下如仍有学生将无法删除。`, '删除确认', {
    type: 'warning',
    confirmButtonText: '删除',
    cancelButtonText: '取消'
  })
    .then(async () => {
      await deleteClass(row.id)
      ElMessage.success('班级已删除')
      load()
    })
    .catch(() => {})
}

onMounted(async () => {
  try {
    const [d, m] = await Promise.all([listDepartments(), majorOptions()])
    depts.value = d.data || []
    majors.value = m.data || []
  } catch (e) {
    // 忽略
  }
  load()
})
</script>