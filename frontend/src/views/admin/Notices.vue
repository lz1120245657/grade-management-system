<template>
  <div class="page">
    <!-- 管理员：公告管理 -->
    <template v-if="isAdmin">
      <div class="page-head">
        <div>
          <h2>公告管理</h2>
          <p class="sub">发布教务通知与系统公告，可按对象定向推送给全体用户、教师或学生，支持置顶显示</p>
        </div>
        <div class="page-head-actions">
          <el-button type="primary" :icon="Plus" @click="openCreate">发布公告</el-button>
        </div>
      </div>

      <div class="card">
        <div class="toolbar">
          <span class="muted">共 {{ total }} 条公告</span>
          <div class="spacer"></div>
          <el-button :icon="Refresh" @click="load">刷新</el-button>
        </div>

        <el-table v-loading="loading" :data="list" stripe style="width: 100%">
          <el-table-column label="公告标题" min-width="230">
            <template #default="{ row }">
              <div class="notice-title-cell">
                <el-tag v-if="row.isTop === 1" type="danger" effect="light" size="small" round>置顶</el-tag>
                <span class="nt-title">{{ row.title }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="发布对象" width="110" align="center">
            <template #default="{ row }">
              <el-tag :type="targetTag(row.targetRole)" effect="plain" size="small" round>{{ targetLabel(row.targetRole) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="publisherName" label="发布人" width="100" />
          <el-table-column label="发布时间" width="150">
            <template #default="{ row }">{{ fmtTime(row.createTime) }}</template>
          </el-table-column>
          <el-table-column prop="content" label="公告内容" min-width="260" show-overflow-tooltip />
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

      <el-dialog v-model="dialog" :title="form.id ? '编辑公告' : '发布公告'" width="620px" destroy-on-close>
        <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
          <el-form-item label="公告标题" prop="title">
            <el-input v-model="form.title" placeholder="请输入公告标题" maxlength="80" show-word-limit />
          </el-form-item>
          <el-form-item label="发布对象" prop="targetRole">
            <el-radio-group v-model="form.targetRole">
              <el-radio value="ALL">全体用户</el-radio>
              <el-radio value="TEACHER">任课教师</el-radio>
              <el-radio value="STUDENT">学生</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="是否置顶" prop="isTop">
            <el-switch v-model="form.isTop" :active-value="1" :inactive-value="0" />
            <span class="muted" style="margin-left: 10px; font-size: 12.5px">置顶公告将显示在列表最前方</span>
          </el-form-item>
          <el-form-item label="公告内容" prop="content">
            <el-input v-model="form.content" type="textarea" :rows="6" maxlength="1000" show-word-limit placeholder="请输入公告正文内容" />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="dialog = false">取消</el-button>
          <el-button type="primary" :loading="saving" @click="submit">保存</el-button>
        </template>
      </el-dialog>
    </template>

    <!-- 教师 / 学生：公告列表 -->
    <template v-else>
      <div class="page-head">
        <div>
          <h2>通知公告</h2>
          <p class="sub">教务通知、考试安排与成绩发布相关公告，请及时关注</p>
        </div>
      </div>

      <div v-loading="loading" class="notice-list">
        <article v-for="n in list" :key="n.id" class="card notice-card" :class="{ pinned: n.isTop === 1 }">
          <div class="nc-head">
            <div class="nc-title-wrap">
              <el-tag v-if="n.isTop === 1" type="danger" effect="light" size="small" round>置顶</el-tag>
              <el-tag :type="targetTag(n.targetRole)" effect="plain" size="small" round>{{ targetLabel(n.targetRole) }}</el-tag>
              <h3>{{ n.title }}</h3>
            </div>
            <span class="nc-date"><el-icon><Clock /></el-icon>{{ fmtTime(n.createTime) }}</span>
          </div>
          <p class="nc-content">{{ n.content }}</p>
          <div class="nc-foot">发布人：{{ n.publisherName || '教务处' }}</div>
        </article>
        <el-empty v-if="!loading && !list.length" description="暂无公告" :image-size="90" />
      </div>

      <div class="pager" v-if="total > query.size">
        <el-pagination
          v-model:current-page="query.page"
          :page-size="query.size"
          :total="total"
          layout="total, prev, pager, next"
          background
          @current-change="load"
        />
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Edit, Delete, Refresh, Clock } from '@element-plus/icons-vue'
import { pageNotices, createNotice, updateNotice, deleteNotice } from '../../api'
import { fmtTime } from '../../utils/format'
import { useUserStore } from '../../stores/user'

const userStore = useUserStore()
const isAdmin = computed(() => userStore.role === 'ADMIN')

const list = ref([])
const total = ref(0)
const loading = ref(false)
const query = reactive({ page: 1, size: 10 })

const dialog = ref(false)
const saving = ref(false)
const formRef = ref(null)
const emptyForm = () => ({ id: null, title: '', targetRole: 'ALL', isTop: 0, content: '' })
const form = reactive(emptyForm())

const rules = {
  title: [{ required: true, message: '请输入公告标题', trigger: 'blur' }],
  targetRole: [{ required: true, message: '请选择发布对象', trigger: 'change' }],
  content: [{ required: true, message: '请输入公告内容', trigger: 'blur' }]
}

function targetLabel(role) {
  return { ALL: '全体用户', TEACHER: '任课教师', STUDENT: '学生', ADMIN: '管理员' }[role] || '全体用户'
}
function targetTag(role) {
  return { ALL: 'primary', TEACHER: 'success', STUDENT: 'warning', ADMIN: 'danger' }[role] || 'primary'
}

async function load() {
  loading.value = true
  try {
    const res = await pageNotices({ page: query.page, size: query.size })
    list.value = res.data.records
    total.value = Number(res.data.total)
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
    title: row.title,
    targetRole: row.targetRole || 'ALL',
    isTop: row.isTop || 0,
    content: row.content
  })
  dialog.value = true
}

async function submit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    if (form.id) {
      await updateNotice(form.id, { ...form })
      ElMessage.success('公告已更新')
    } else {
      await createNotice({ ...form })
      ElMessage.success('公告发布成功')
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
  ElMessageBox.confirm(`确定删除公告“${row.title}”吗？`, '删除确认', {
    type: 'warning',
    confirmButtonText: '删除',
    cancelButtonText: '取消'
  })
    .then(async () => {
      await deleteNotice(row.id)
      ElMessage.success('公告已删除')
      load()
    })
    .catch(() => {})
}

onMounted(() => {
  query.size = isAdmin.value ? 10 : 5
  load()
})
</script>

<style scoped>
.notice-title-cell {
  display: flex;
  align-items: center;
  gap: 6px;
  min-width: 0;
}
.nt-title {
  font-weight: 600;
  color: var(--c-ink);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.notice-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  min-height: 160px;
}
.notice-card {
  padding: 16px 20px;
  transition: box-shadow 0.2s ease, transform 0.2s ease;
}
.notice-card:hover {
  box-shadow: 0 10px 26px rgba(23, 43, 77, 0.08);
}
.notice-card.pinned {
  border-left: 3px solid #ef4444;
}
.nc-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
}
.nc-title-wrap {
  display: flex;
  align-items: center;
  gap: 7px;
  flex-wrap: wrap;
  min-width: 0;
}
.nc-title-wrap h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 700;
  color: var(--c-ink);
}
.nc-date {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  font-size: 12.5px;
  color: var(--c-muted);
  white-space: nowrap;
}
.nc-content {
  margin: 10px 0 12px;
  font-size: 14px;
  line-height: 1.85;
  color: #465269;
  white-space: pre-wrap;
}
.nc-foot {
  font-size: 12.5px;
  color: #9aa4b8;
}
</style>