<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>学期管理</h2>
        <p class="sub">维护学年学期并指定当前学期，统计看板与教师工作台默认展示当前学期数据</p>
      </div>
      <div class="page-head-actions">
        <el-button type="primary" :icon="Plus" @click="openCreate">新增学期</el-button>
      </div>
    </div>

    <div class="card">
      <el-table v-loading="loading" :data="list" stripe style="width: 100%">
        <el-table-column prop="semesterCode" label="学期编码" width="130" />
        <el-table-column prop="name" label="学期名称" min-width="170">
          <template #default="{ row }">
            <span style="font-weight: 600; color: var(--c-ink)">{{ row.name }}</span>
            <el-tag v-if="row.isCurrent === 1" type="success" effect="light" size="small" round style="margin-left: 8px">当前学期</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="startDate" label="开始日期" width="130" align="center" />
        <el-table-column prop="endDate" label="结束日期" width="130" align="center" />
        <el-table-column prop="offeringCount" label="教学班数" width="100" align="center" />
        <el-table-column label="操作" min-width="230" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" :icon="Check" :disabled="row.isCurrent === 1" @click="setCurrent(row)">设为当前</el-button>
            <el-button link type="primary" :icon="Edit" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" :icon="Delete" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialog" :title="form.id ? '编辑学期' : '新增学期'" width="540px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="96px">
        <el-form-item label="学期编码" prop="semesterCode">
          <el-input v-model="form.semesterCode" placeholder="如 2026-2027-2" maxlength="30" />
        </el-form-item>
        <el-form-item label="学期名称" prop="name">
          <el-input v-model="form.name" placeholder="如 2026-2027学年第二学期" maxlength="50" />
        </el-form-item>
        <el-form-item label="开始日期" prop="startDate">
          <el-date-picker v-model="form.startDate" type="date" value-format="YYYY-MM-DD" placeholder="选择开学日期" style="width: 100%" />
        </el-form-item>
        <el-form-item label="结束日期" prop="endDate">
          <el-date-picker v-model="form.endDate" type="date" value-format="YYYY-MM-DD" placeholder="选择学期结束日期" style="width: 100%" />
        </el-form-item>
        <el-form-item label="设为当前学期">
          <el-switch v-model="form.isCurrent" :active-value="1" :inactive-value="0" />
          <span class="muted" style="margin-left: 10px; font-size: 12.5px">开启后，其他学期将自动取消当前标记</span>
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Edit, Delete, Check } from '@element-plus/icons-vue'
import { listSemesters, createSemester, updateSemester, deleteSemester, setCurrentSemester } from '../../api'

const list = ref([])
const loading = ref(false)
const dialog = ref(false)
const saving = ref(false)
const formRef = ref(null)
const emptyForm = () => ({ id: null, semesterCode: '', name: '', startDate: '', endDate: '', isCurrent: 0 })
const form = reactive(emptyForm())

const rules = {
  semesterCode: [{ required: true, message: '请输入学期编码', trigger: 'blur' }],
  name: [{ required: true, message: '请输入学期名称', trigger: 'blur' }],
  startDate: [{ required: true, message: '请选择开始日期', trigger: 'change' }],
  endDate: [{ required: true, message: '请选择结束日期', trigger: 'change' }]
}

async function load() {
  loading.value = true
  try {
    const res = await listSemesters()
    list.value = res.data || []
  } catch (e) {
    // 忽略
  } finally {
    loading.value = false
  }
}

function openCreate() {
  Object.assign(form, emptyForm())
  dialog.value = true
}

function openEdit(row) {
  Object.assign(form, emptyForm(), {
    id: row.id,
    semesterCode: row.semesterCode,
    name: row.name,
    startDate: row.startDate,
    endDate: row.endDate,
    isCurrent: row.isCurrent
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
      await updateSemester(form.id, payload)
      ElMessage.success('学期信息已更新')
    } else {
      await createSemester(payload)
      ElMessage.success('学期新增成功')
    }
    dialog.value = false
    load()
  } catch (e) {
    // 忽略
  } finally {
    saving.value = false
  }
}

function setCurrent(row) {
  ElMessageBox.confirm(`确定将“${row.name}”设为当前学期吗？`, '设为当前学期', {
    type: 'info',
    confirmButtonText: '确定',
    cancelButtonText: '取消'
  })
    .then(async () => {
      await setCurrentSemester(row.id)
      ElMessage.success('当前学期已切换')
      load()
    })
    .catch(() => {})
}

function remove(row) {
  ElMessageBox.confirm(`确定删除学期“${row.name}”吗？已有开课记录的学期不可删除。`, '删除确认', {
    type: 'warning',
    confirmButtonText: '删除',
    cancelButtonText: '取消'
  })
    .then(async () => {
      await deleteSemester(row.id)
      ElMessage.success('学期已删除')
      load()
    })
    .catch(() => {})
}

onMounted(load)
</script>