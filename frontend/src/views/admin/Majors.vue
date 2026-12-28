<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>专业管理</h2>
        <p class="sub">维护各学院下设的本科专业，专业下可设置多个行政班级</p>
      </div>
      <div class="page-head-actions">
        <el-button type="primary" :icon="Plus" @click="openCreate">新增专业</el-button>
      </div>
    </div>

    <div class="card">
      <div class="toolbar">
        <el-input v-model="query.keyword" placeholder="搜索专业名称 / 编码" :prefix-icon="Search" clearable @keyup.enter="search" @clear="search" />
        <el-select v-model="query.deptId" placeholder="全部学院" clearable @change="search">
          <el-option v-for="d in depts" :key="d.id" :label="d.deptName" :value="d.id" />
        </el-select>
        <el-button :icon="Search" @click="search">查询</el-button>
        <div class="spacer"></div>
        <span class="muted">共 {{ total }} 个专业</span>
      </div>

      <el-table v-loading="loading" :data="list" stripe style="width: 100%">
        <el-table-column prop="majorCode" label="专业编码" width="110" />
        <el-table-column prop="majorName" label="专业名称" min-width="160">
          <template #default="{ row }">
            <span style="font-weight: 600; color: var(--c-ink)">{{ row.majorName }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="deptName" label="所属学院" min-width="150" />
        <el-table-column prop="duration" label="学制" width="80" align="center">
          <template #default="{ row }">{{ row.duration }} 年</template>
        </el-table-column>
        <el-table-column prop="degree" label="授予学位" width="110" align="center" />
        <el-table-column prop="classCount" label="班级数" width="90" align="center" />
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

    <el-dialog v-model="dialog" :title="form.id ? '编辑专业' : '新增专业'" width="540px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="专业编码" prop="majorCode">
          <el-input v-model="form.majorCode" placeholder="如 M08" maxlength="20" />
        </el-form-item>
        <el-form-item label="专业名称" prop="majorName">
          <el-input v-model="form.majorName" placeholder="如 数据科学与大数据技术" maxlength="50" />
        </el-form-item>
        <el-form-item label="所属学院" prop="deptId">
          <el-select v-model="form.deptId" placeholder="请选择所属学院" style="width: 100%">
            <el-option v-for="d in depts" :key="d.id" :label="d.deptName" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="学制（年）" prop="duration">
          <el-input-number v-model="form.duration" :min="2" :max="8" />
        </el-form-item>
        <el-form-item label="授予学位" prop="degree">
          <el-select v-model="form.degree" placeholder="请选择学位类别" style="width: 100%">
            <el-option v-for="d in degrees" :key="d" :label="d" :value="d" />
          </el-select>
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
import { pageMajors, createMajor, updateMajor, deleteMajor, listDepartments } from '../../api'

const list = ref([])
const total = ref(0)
const loading = ref(false)
const depts = ref([])
const degrees = ['工学', '理学', '管理学', '经济学', '文学', '法学', '艺术学']
const query = reactive({ page: 1, size: 10, keyword: '', deptId: null })

const dialog = ref(false)
const saving = ref(false)
const formRef = ref(null)
const emptyForm = () => ({ id: null, majorCode: '', majorName: '', deptId: null, duration: 4, degree: '工学' })
const form = reactive(emptyForm())

const rules = {
  majorCode: [{ required: true, message: '请输入专业编码', trigger: 'blur' }],
  majorName: [{ required: true, message: '请输入专业名称', trigger: 'blur' }],
  deptId: [{ required: true, message: '请选择所属学院', trigger: 'change' }]
}

async function load() {
  loading.value = true
  try {
    const res = await pageMajors({ ...query, keyword: query.keyword || undefined, deptId: query.deptId || undefined })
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
      await updateMajor(form.id, { ...form })
      ElMessage.success('专业信息已更新')
    } else {
      await createMajor({ ...form })
      ElMessage.success('专业新增成功')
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
  ElMessageBox.confirm(`确定删除专业“${row.majorName}”吗？`, '删除确认', { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' })
    .then(async () => {
      await deleteMajor(row.id)
      ElMessage.success('专业已删除')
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