<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>学院管理</h2>
        <p class="sub">维护学校各二级学院的基本信息，学院是专业、课程与班级的归属单位</p>
      </div>
      <div class="page-head-actions">
        <el-button type="primary" :icon="Plus" @click="openCreate">新增学院</el-button>
      </div>
    </div>

    <div class="card">
      <div class="toolbar">
        <el-input v-model="keyword" placeholder="搜索学院名称 / 编码 / 院长" :prefix-icon="Search" clearable @keyup.enter="load" @clear="load" />
        <el-button :icon="Search" @click="load">查询</el-button>
        <div class="spacer"></div>
        <span class="muted">共 {{ list.length }} 个学院</span>
      </div>

      <el-table v-loading="loading" :data="list" stripe style="width: 100%">
        <el-table-column prop="deptCode" label="学院编码" width="110" />
        <el-table-column prop="deptName" label="学院名称" min-width="170">
          <template #default="{ row }">
            <span style="font-weight: 600; color: var(--c-ink)">{{ row.deptName }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="deanName" label="院长" width="100" />
        <el-table-column prop="officePhone" label="办公电话" width="140" />
        <el-table-column prop="majorCount" label="专业数" width="90" align="center" />
        <el-table-column prop="studentCount" label="学生数" width="90" align="center" />
        <el-table-column prop="description" label="学院简介" min-width="220" show-overflow-tooltip />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" :icon="Edit" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" :icon="Delete" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialog" :title="form.id ? '编辑学院' : '新增学院'" width="540px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="学院编码" prop="deptCode">
          <el-input v-model="form.deptCode" placeholder="如 D06" maxlength="20" />
        </el-form-item>
        <el-form-item label="学院名称" prop="deptName">
          <el-input v-model="form.deptName" placeholder="如 信息工程学院" maxlength="50" />
        </el-form-item>
        <el-form-item label="院长" prop="deanName">
          <el-input v-model="form.deanName" placeholder="院长姓名" maxlength="20" />
        </el-form-item>
        <el-form-item label="办公电话" prop="officePhone">
          <el-input v-model="form.officePhone" placeholder="如 0797-8312001" maxlength="20" />
        </el-form-item>
        <el-form-item label="学院简介" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" maxlength="200" show-word-limit placeholder="简要介绍学院专业设置与办学特色" />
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
import { Plus, Search, Edit, Delete } from '@element-plus/icons-vue'
import { listDepartments, createDepartment, updateDepartment, deleteDepartment } from '../../api'

const list = ref([])
const loading = ref(false)
const keyword = ref('')
const dialog = ref(false)
const saving = ref(false)
const formRef = ref(null)

const emptyForm = () => ({ id: null, deptCode: '', deptName: '', deanName: '', officePhone: '', description: '' })
const form = reactive(emptyForm())

const rules = {
  deptCode: [{ required: true, message: '请输入学院编码', trigger: 'blur' }],
  deptName: [{ required: true, message: '请输入学院名称', trigger: 'blur' }]
}

async function load() {
  loading.value = true
  try {
    const res = await listDepartments({ keyword: keyword.value || undefined })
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
  Object.assign(form, emptyForm(), row)
  dialog.value = true
}

async function submit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    if (form.id) {
      await updateDepartment(form.id, { ...form })
      ElMessage.success('学院信息已更新')
    } else {
      await createDepartment({ ...form })
      ElMessage.success('学院新增成功')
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
  ElMessageBox.confirm(`确定删除学院“${row.deptName}”吗？若学院下仍有关联的专业、班级或课程，将无法删除。`, '删除确认', {
    type: 'warning',
    confirmButtonText: '删除',
    cancelButtonText: '取消'
  })
    .then(async () => {
      await deleteDepartment(row.id)
      ElMessage.success('学院已删除')
      load()
    })
    .catch(() => {})
}

onMounted(load)
</script>