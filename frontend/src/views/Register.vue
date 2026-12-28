<template>
  <div class="reg-page">
    <div class="bg-shape s1"></div>
    <div class="bg-shape s2"></div>

    <div class="reg-card">
      <div class="reg-top">
        <div class="reg-logo"><el-icon :size="22"><School /></el-icon></div>
        <div>
          <div class="reg-title">学生自主注册</div>
          <div class="reg-sub">大学成绩管理系统 · 新生账号开通</div>
        </div>
      </div>

      <el-alert type="info" :closable="false" show-icon class="reg-tip">
        注册对象为在校学生，请使用本人真实学号与姓名；注册后可使用学号与密码登录查看成绩。
      </el-alert>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" size="large" @keyup.enter="submit">
        <div class="two-col">
          <el-form-item label="学号" prop="studentNo">
            <el-input v-model="form.studentNo" placeholder="8-12 位数字，如 20240309" maxlength="12" :prefix-icon="Postcard" />
          </el-form-item>
          <el-form-item label="姓名" prop="name">
            <el-input v-model="form.name" placeholder="请输入真实姓名" maxlength="20" :prefix-icon="User" />
          </el-form-item>
        </div>
        <el-form-item label="所属班级" prop="classId">
          <el-select v-model="form.classId" placeholder="请选择所在班级" filterable style="width: 100%">
            <el-option-group v-for="g in classGroups" :key="g.dept" :label="g.dept">
              <el-option v-for="c in g.items" :key="c.id" :label="`${c.className}（${c.majorName}）`" :value="c.id" />
            </el-option-group>
          </el-select>
        </el-form-item>
        <el-form-item label="手机号（选填）" prop="phone">
          <el-input v-model="form.phone" placeholder="用于接收教务通知" maxlength="11" :prefix-icon="Iphone" />
        </el-form-item>
        <div class="two-col">
          <el-form-item label="登录密码" prop="password">
            <el-input v-model="form.password" type="password" show-password placeholder="6-20 位" :prefix-icon="Lock" />
          </el-form-item>
          <el-form-item label="确认密码" prop="confirm">
            <el-input v-model="form.confirm" type="password" show-password placeholder="请再次输入密码" :prefix-icon="Lock" />
          </el-form-item>
        </div>
        <el-button type="primary" class="reg-btn" :loading="loading" @click="submit">立即注册</el-button>
      </el-form>

      <div class="reg-foot">已有账号？<router-link to="/login">返回登录</router-link></div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { School, Postcard, User, Iphone, Lock } from '@element-plus/icons-vue'
import { getAuthClasses, register } from '../api'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)
const classes = ref([])

const form = reactive({
  studentNo: '',
  name: '',
  classId: null,
  phone: '',
  password: '',
  confirm: ''
})

const rules = {
  studentNo: [
    { required: true, message: '请输入学号', trigger: 'blur' },
    { pattern: /^\d{8,12}$/, message: '学号应为 8-12 位数字', trigger: 'blur' }
  ],
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  classId: [{ required: true, message: '请选择所属班级', trigger: 'change' }],
  phone: [{ pattern: /^$|^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入登录密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度应为 6-20 位', trigger: 'blur' }
  ],
  confirm: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== form.password) callback(new Error('两次输入的密码不一致'))
        else callback()
      },
      trigger: 'blur'
    }
  ]
}

const classGroups = computed(() => {
  const map = {}
  classes.value.forEach((c) => {
    const key = c.deptName || '其他学院'
    if (!map[key]) map[key] = []
    map[key].push(c)
  })
  return Object.keys(map).map((dept) => ({ dept, items: map[dept] }))
})

async function loadClasses() {
  try {
    const res = await getAuthClasses()
    classes.value = res.data || []
  } catch (e) {
    // 忽略
  }
}

async function submit() {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    await register({
      studentNo: form.studentNo.trim(),
      name: form.name.trim(),
      classId: form.classId,
      phone: form.phone.trim(),
      password: form.password
    })
    ElMessage.success('注册成功，请使用学号和密码登录')
    router.push({ path: '/login', query: { registered: form.studentNo.trim() } })
  } catch (e) {
    // 错误提示由请求拦截器统一处理
  } finally {
    loading.value = false
  }
}

onMounted(loadClasses)
</script>

<style scoped>
.reg-page {
  min-height: 100vh;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 36px 16px;
  overflow: hidden;
  background: linear-gradient(150deg, #0d1836 0%, #16295c 48%, #2747bb 100%);
}
.bg-shape {
  position: absolute;
  border-radius: 50%;
  pointer-events: none;
}
.bg-shape.s1 {
  width: 520px;
  height: 520px;
  top: -180px;
  right: -120px;
  background: radial-gradient(circle at 35% 35%, rgba(107, 144, 247, 0.5), rgba(61, 109, 242, 0) 68%);
}
.bg-shape.s2 {
  width: 420px;
  height: 420px;
  bottom: -160px;
  left: -120px;
  background: radial-gradient(circle at 60% 40%, rgba(30, 196, 178, 0.35), rgba(30, 196, 178, 0) 68%);
}
.reg-card {
  position: relative;
  z-index: 1;
  width: 100%;
  max-width: 620px;
  background: #fff;
  border-radius: 20px;
  padding: 30px 34px 26px;
  box-shadow: 0 30px 70px rgba(5, 15, 45, 0.4);
}
.reg-top {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}
.reg-logo {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  background: linear-gradient(135deg, #5b86ff, #3d6df2);
  box-shadow: 0 8px 18px rgba(61, 109, 242, 0.3);
}
.reg-title {
  font-size: 21px;
  font-weight: 800;
  color: var(--c-ink);
  letter-spacing: 0.5px;
}
.reg-sub {
  font-size: 12.5px;
  color: var(--c-muted);
  margin-top: 2px;
}
.reg-tip {
  margin-bottom: 16px;
}
.two-col {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
}
.reg-btn {
  width: 100%;
  height: 44px;
  font-size: 15.5px;
  font-weight: 600;
  letter-spacing: 3px;
  border-radius: 10px;
  margin-top: 4px;
  background: linear-gradient(90deg, #3d6df2, #5583ff);
  border: none;
  box-shadow: 0 10px 20px rgba(61, 109, 242, 0.25);
}
.reg-foot {
  margin-top: 16px;
  text-align: center;
  font-size: 13.5px;
  color: var(--c-muted);
}
.reg-foot a {
  font-weight: 600;
  margin-left: 2px;
}
:deep(.el-form-item) {
  margin-bottom: 16px;
}
:deep(.el-form-item__label) {
  font-weight: 500;
  color: #48546b;
  margin-bottom: 4px !important;
}

@media (max-width: 560px) {
  .reg-card {
    padding: 24px 18px 20px;
    border-radius: 16px;
  }
  .two-col {
    grid-template-columns: 1fr;
    gap: 0;
  }
}
</style>