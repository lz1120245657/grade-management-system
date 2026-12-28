<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>个人中心</h2>
        <p class="sub">查看个人基本信息、更新联系方式并修改登录密码</p>
      </div>
    </div>

    <div class="grid-1-2">
      <!-- 个人信息卡片 -->
      <div class="card profile-card">
        <div class="pc-avatar">{{ (user.realName || '用').slice(0, 1) }}</div>
        <div class="pc-name">{{ user.realName || '—' }}</div>
        <el-tag :type="roleTag" effect="light" round>{{ roleLabel }}</el-tag>
        <div class="pc-account">登录账号：{{ user.username }}</div>

        <div class="pc-divider"></div>
        <div class="pc-rows">
          <div class="pc-row" v-if="user.role === 'STUDENT'"><span>学号</span><b>{{ user.studentNo || '—' }}</b></div>
          <div class="pc-row" v-if="user.role === 'STUDENT'"><span>班级</span><b>{{ user.className || '—' }}</b></div>
          <div class="pc-row" v-if="user.role === 'STUDENT'"><span>专业</span><b>{{ user.majorName || '—' }}</b></div>
          <div class="pc-row" v-if="user.role === 'STUDENT'"><span>学院</span><b>{{ user.deptName || '—' }}</b></div>
          <div class="pc-row" v-if="user.role === 'TEACHER'"><span>工号</span><b>{{ user.teacherNo || '—' }}</b></div>
          <div class="pc-row" v-if="user.role === 'TEACHER'"><span>职称</span><b>{{ user.title || '—' }}</b></div>
          <div class="pc-row"><span>手机号</span><b>{{ user.phone || '未填写' }}</b></div>
          <div class="pc-row"><span>邮箱</span><b>{{ user.email || '未填写' }}</b></div>
          <div class="pc-row"><span>最近登录</span><b>{{ fmtTime(user.lastLoginTime) }}</b></div>
        </div>
      </div>

      <!-- 表单卡片 -->
      <div class="forms-col">
        <div class="card">
          <div class="card-title"><span class="t">基本资料</span></div>
          <el-form ref="profileRef" :model="profileForm" :rules="profileRules" label-width="88px" style="max-width: 520px">
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="profileForm.phone" placeholder="请输入 11 位手机号" maxlength="11" :prefix-icon="Iphone" />
            </el-form-item>
            <el-form-item label="电子邮箱" prop="email">
              <el-input v-model="profileForm.email" placeholder="请输入常用邮箱" maxlength="60" :prefix-icon="Message" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="savingProfile" @click="saveProfile">保存资料</el-button>
              <el-button @click="resetProfile">还原</el-button>
            </el-form-item>
          </el-form>
        </div>

        <div class="card">
          <div class="card-title"><span class="t">修改登录密码</span></div>
          <el-form ref="pwdRef" :model="pwdForm" :rules="pwdRules" label-width="88px" style="max-width: 520px">
            <el-form-item label="原密码" prop="oldPassword">
              <el-input v-model="pwdForm.oldPassword" type="password" show-password placeholder="请输入当前登录密码" :prefix-icon="Lock" />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="pwdForm.newPassword" type="password" show-password placeholder="6-20 位新密码" :prefix-icon="Lock" />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirm">
              <el-input v-model="pwdForm.confirm" type="password" show-password placeholder="请再次输入新密码" :prefix-icon="Lock" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="savingPwd" @click="savePwd">修改密码</el-button>
              <el-button @click="resetPwdForm">清空</el-button>
            </el-form-item>
          </el-form>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Iphone, Message, Lock } from '@element-plus/icons-vue'
import { useUserStore } from '../stores/user'
import { updateProfile, changePassword, getMe } from '../api'
import { ROLE_LABEL, fmtTime } from '../utils/format'

const userStore = useUserStore()
const user = computed(() => userStore.user || {})

const roleLabel = computed(() => ROLE_LABEL[user.value.role] || '用户')
const roleTag = computed(() => (user.value.role === 'ADMIN' ? 'danger' : user.value.role === 'TEACHER' ? 'primary' : 'success'))

/* ---------- 基本资料 ---------- */
const profileRef = ref(null)
const savingProfile = ref(false)
const profileForm = reactive({ phone: '', email: '' })

const profileRules = {
  phone: [{ pattern: /^$|^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }]
}

function resetProfile() {
  profileForm.phone = user.value.phone || ''
  profileForm.email = user.value.email || ''
}

async function saveProfile() {
  const valid = await profileRef.value.validate().catch(() => false)
  if (!valid) return
  savingProfile.value = true
  try {
    await updateProfile({ phone: profileForm.phone.trim(), email: profileForm.email.trim() })
    await userStore.refreshMe()
    ElMessage.success('个人资料已更新')
  } catch (e) {
    // 忽略
  } finally {
    savingProfile.value = false
  }
}

/* ---------- 修改密码 ---------- */
const pwdRef = ref(null)
const savingPwd = ref(false)
const pwdForm = reactive({ oldPassword: '', newPassword: '', confirm: '' })

const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '新密码长度应为 6-20 位', trigger: 'blur' }
  ],
  confirm: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== pwdForm.newPassword) callback(new Error('两次输入的新密码不一致'))
        else callback()
      },
      trigger: 'blur'
    }
  ]
}

function resetPwdForm() {
  pwdForm.oldPassword = ''
  pwdForm.newPassword = ''
  pwdForm.confirm = ''
}

async function savePwd() {
  const valid = await pwdRef.value.validate().catch(() => false)
  if (!valid) return
  savingPwd.value = true
  try {
    await changePassword({ oldPassword: pwdForm.oldPassword, newPassword: pwdForm.newPassword })
    ElMessage.success('密码修改成功，下次登录请使用新密码')
    resetPwdForm()
  } catch (e) {
    // 忽略
  } finally {
    savingPwd.value = false
  }
}

onMounted(async () => {
  resetProfile()
  try {
    await getMe().then((res) => {
      userStore.user = res.data
      localStorage.setItem('grade_user', JSON.stringify(res.data))
      resetProfile()
    })
  } catch (e) {
    // 忽略
  }
})
</script>

<style scoped>
.profile-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  padding: 30px 22px 24px;
  height: fit-content;
}
.pc-avatar {
  width: 76px;
  height: 76px;
  border-radius: 22px;
  background: linear-gradient(135deg, #5b86ff, #3d6df2);
  color: #fff;
  font-size: 32px;
  font-weight: 800;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 12px 26px rgba(61, 109, 242, 0.32);
  margin-bottom: 14px;
}
.pc-name {
  font-size: 21px;
  font-weight: 800;
  color: var(--c-ink);
  margin-bottom: 8px;
}
.pc-account {
  margin-top: 8px;
  font-size: 13px;
  color: var(--c-muted);
}
.pc-divider {
  width: 100%;
  height: 1px;
  background: #edf1f8;
  margin: 18px 0 12px;
}
.pc-rows {
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 2px;
}
.pc-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  padding: 8px 6px;
  font-size: 13.5px;
  border-radius: 8px;
}
.pc-row:hover {
  background: #f7f9fd;
}
.pc-row span {
  color: var(--c-muted);
  flex-shrink: 0;
}
.pc-row b {
  color: var(--c-ink);
  font-weight: 600;
  text-align: right;
  word-break: break-all;
}
.forms-col {
  display: flex;
  flex-direction: column;
  gap: 14px;
  min-width: 0;
}
</style>