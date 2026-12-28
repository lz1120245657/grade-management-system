<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>课程管理</h2>
        <p class="sub">维护学校课程库，包括课程编码、学分、学时与课程性质，课程通过“教学班”在具体学期开设</p>
      </div>
      <div class="page-head-actions">
        <el-button type="primary" :icon="Plus" @click="openCreate">新增课程</el-button>
      </div>
    </div>

    <div class="card">
      <div class="toolbar">
        <el-input v-model="query.keyword" placeholder="搜索课程名称 / 编码" :prefix-icon="Search" clearable @keyup.enter="search" @clear="search" />
        <el-select v-model="query.deptId" placeholder="全部开课学院" clearable @change="search">
          <el-option v-for="d in depts" :key="d.id" :label="d.deptName" :value="d.id" />
        </el-select>
        <el-select v-model="query.courseType" placeholder="课程性质" clearable style="width: 130px" @change="search">
          <el-option v-for="t in COURSE_TYPES" :key="t" :label="t" :value="t" />
        </el-select>
        <el-button :icon="Search" @click="search">查询</el-button>
        <div class="spacer"></div>
        <span class="muted">共 {{ total }} 门课程</span>
      </div>

      <el-table v-loading="loading" :data="list" stripe style="width: 100%">
        <el-table-column prop="courseCode" label="课程编码" width="100" />
        <el-table-column prop="courseName" label="课程名称" min-width="180">
          <template #default="{ row }">
            <span style="font-weight: 600; color: var(--c-ink)">{{ row.courseName }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="deptName" label="开课学院" min-width="176" show-overflow-tooltip />
        <el-table-column prop="credit" label="学分" width="76" align="center">
          <template #default="{ row }"><span class="num">{{ row.credit }}</span></template>
        </el-table-column>
        <el-table-column prop="hours" label="学时" width="76" align="center" />
        <el-table-column prop="courseType" label="课程性质" width="96" align="center">
          <template #default="{ row }">
            <el-tag :type="row.courseType === '必修' ? 'primary' : row.courseType === '选修' ? 'success' : 'warning'" effect="light" size="small" round>{{ row.courseType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="offeringCount" label="开课次数" width="90" align="center" />
        <el-table-column prop="description" label="课程简介" min-width="200" show-overflow-tooltip />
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

    <el-dialog v-model="dialog" :title="form.id ? '编辑课程' : '新增课程'" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-row :gutter="16">
          <el-col :xs="24" :sm="12">
            <el-form-item label="课程编码" prop="courseCode">
              <el-input v-model="form.courseCode" placeholder="如 C021" maxlength="20" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="课程名称" prop="courseName">
              <el-input v-model="form.courseName" placeholder="如 软件工程导论" maxlength="50" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="开课学院" prop="deptId">
              <el-select v-model="form.deptId" placeholder="请选择学院" style="width: 100%">
                <el-option v-for="d in depts" :key="d.id" :label="d.deptName" :value="d.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="课程性质" prop="courseType">
              <el-select v-model="form.courseType" style="width: 100%">
                <el-option v-for="t in COURSE_TYPES" :key="t" :label="t" :value="t" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="学分" prop="credit">
              <el-input-number v-model="form.credit" :min="0.5" :max="10" :step="0.5" :precision="1" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="学时" prop="hours">
              <el-input-number v-model="form.hours" :min="8" :max="200" :step="8" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="课程简介" prop="description">
              <el-input v-model="form.description" type="textarea" :rows="3" maxlength="200" show-word-limit placeholder="简要介绍课程内容与教学目标" />
            </el-form-item>
          </el-col>
        </el-row>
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
import { Plus, Search, Edit, Delete } from '@element-plus/icons-vue'
import { pageCourses, createCourse, updateCourse, deleteCourse, listDepartments } from '../../api'
import { COURSE_TYPES } from '../../utils/format'

const list = ref([])
const total = ref(0)
const loading = ref(false)
const depts = ref([])
const query = reactive({ page: 1, size: 10, keyword: '', deptId: null, courseType: null })

const dialog = ref(false)
const saving = ref(false)
const formRef = ref(null)
const emptyForm = () => ({ id: null, courseCode: '', courseName: '', deptId: null, credit: 3.0, hours: 48, courseType: '必修', description: '' })
const form = reactive(emptyForm())

const rules = {
  courseCode: [{ required: true, message: '请输入课程编码', trigger: 'blur' }],
  courseName: [{ required: true, message: '请输入课程名称', trigger: 'blur' }],
  deptId: [{ required: true, message: '请选择开课学院', trigger: 'change' }],
  credit: [{ required: true, message: '请输入学分', trigger: 'blur' }],
  courseType: [{ required: true, message: '请选择课程性质', trigger: 'change' }]
}

async function load() {
  loading.value = true
  try {
    const res = await pageCourses({
      page: query.page,
      size: query.size,
      keyword: query.keyword || undefined,
      deptId: query.deptId || undefined,
      courseType: query.courseType || undefined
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
  dialog.value = true
}

function openEdit(row) {
  Object.assign(form, emptyForm(), row)
  dialog.value = true
}

async function submit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    if (form.id) {
      await updateCourse(form.id, { ...form })
      ElMessage.success('课程信息已更新')
    } else {
      await createCourse({ ...form })
      ElMessage.success('课程新增成功')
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
  ElMessageBox.confirm(`确定删除课程“${row.courseName}”吗？已开课的课程不可删除。`, '删除确认', {
    type: 'warning',
    confirmButtonText: '删除',
    cancelButtonText: '取消'
  })
    .then(async () => {
      await deleteCourse(row.id)
      ElMessage.success('课程已删除')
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