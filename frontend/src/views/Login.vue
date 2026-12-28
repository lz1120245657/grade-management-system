<template>
  <div class="login-page">
    <!-- 左侧品牌区 -->
    <section class="brand-panel">
      <div class="orb orb-1"></div>
      <div class="orb orb-2"></div>
      <div class="orb orb-3"></div>
      <div class="brand-top">
        <div class="brand-logo">
          <el-icon :size="26"><School /></el-icon>
        </div>
        <div>
          <div class="brand-name">大学成绩管理系统</div>
          <div class="brand-en">University Grade Management System</div>
        </div>
      </div>

      <div class="brand-main">
        <div class="eyebrow">教务教学一体化平台</div>
        <h1>让每一次成绩评定<br />都清晰、规范、可追溯</h1>
        <p class="lead">
          面向高校教务管理、任课教师与在校学生的全流程成绩管理平台，覆盖基础教务数据、教学班运行、成绩录入审核、发布查询与统计分析。
        </p>
        <ul class="feature-list">
          <li>
            <span class="fic"><el-icon><UserFilled /></el-icon></span>
            <div>
              <b>三类角色，分权协同</b>
              <em>教务管理员、任课教师、学生各司其职，接口级权限校验保障数据安全</em>
            </div>
          </li>
          <li>
            <span class="fic"><el-icon><CircleCheck /></el-icon></span>
            <div>
              <b>录入、审核、发布闭环</b>
              <em>“教师提交—教务审核—成绩发布”三级流转，驳回意见全程留痕，支持撤回重审</em>
            </div>
          </li>
          <li>
            <span class="fic"><el-icon><DataAnalysis /></el-icon></span>
            <div>
              <b>多维统计与学情洞察</b>
              <em>学院、专业、班级、课程四级分析，成绩分布、及格率与 GPA 排名实时呈现</em>
            </div>
          </li>
        </ul>
      </div>

      <div class="brand-foot">江西理工大学 · 工业软件学院　|　《Java Web 应用》课程设计</div>
    </section>

    <!-- 右侧登录区 -->
    <section class="form-panel">
      <div class="form-wrap">
        <div class="form-head">
          <h2>欢迎登录</h2>
          <p>请使用学号、工号或管理员账号进入系统</p>
        </div>

        <el-form ref="formRef" :model="form" :rules="rules" size="large" @keyup.enter="submit">
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="账号（学号 / 工号 / 管理员账号）" :prefix-icon="User" clearable />
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="form.password" type="password" show-password placeholder="密码" :prefix-icon="Lock" />
          </el-form-item>
          <div class="form-row">
            <el-checkbox v-model="remember">记住账号</el-checkbox>
            <span class="tip">初始密码为 123456，请及时修改</span>
          </div>
          <el-button type="primary" class="submit-btn" :loading="loading" @click="submit">登 录</el-button>
        </el-form>

        <div class="divider"><span>演示账号 · 点击快速填充</span></div>
        <div class="demo-grid">
          <button v-for="d in demos" :key="d.username" type="button" class="demo-item" @click="fillDemo(d)">
            <span class="demo-role" :class="d.tone">{{ d.role }}</span>
            <span class="demo-acc">{{ d.username }} / {{ d.password }}</span>
            <span class="demo-desc">{{ d.desc }}</span>
          </button>
        </div>

        <div class="form-foot">
          还没有账号？<router-link to="/register">学生自主注册</router-link>
        </div>
      </div>
      <div class="form-copy">© 2026 大学成绩管理系统 v1.0.0</div>
    </section>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, School, UserFilled, CircleCheck, DataAnalysis } from '@element-plus/icons-vue'
import { useUserStore } from '../stores/user'
import { homePathByRole } from '../utils/format'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const formRef = ref(null)
const loading = ref(false)
const remember = ref(true)
const form = reactive({
  username: localStorage.getItem('grade_last_username') || '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入登录账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const demos = [
  { role: '管理员', username: 'admin', password: 'admin123', desc: '教务数据看板 · 审核发布', tone: 'blue' },
  { role: '任课教师', username: 't2002', password: '123456', desc: '王芳 · 3 个教学班', tone: 'teal' },
  { role: '学生', username: '20240309', password: '123456', desc: '杜嘉豪 · 软工2401', tone: 'violet' }
]

function fillDemo(d) {
  form.username = d.username
  form.password = d.password
  ElMessage.success(`已填入${d.role}演示账号，点击登录即可进入`)
}

async function submit() {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    const user = await userStore.login({ username: form.username.trim(), password: form.password })
    if (remember.value) localStorage.setItem('grade_last_username', form.username.trim())
    else localStorage.removeItem('grade_last_username')
    ElMessage.success(`欢迎回来，${user.realName || user.username}`)
    const redirect = typeof route.query.redirect === 'string' && route.query.redirect.startsWith('/') ? route.query.redirect : ''
    router.push(redirect || homePathByRole(user.role))
  } catch (e) {
    // 错误提示由请求拦截器统一处理
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  if (form.username && !form.password) {
    // 已记住账号，自动聚焦密码框
    setTimeout(() => {
      const el = document.querySelector('input[type="password"]')
      el && el.focus()
    }, 100)
  }
})
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  background: #fff;
}

/* ---------- 品牌区 ---------- */
.brand-panel {
  position: relative;
  width: 48%;
  max-width: 760px;
  padding: 44px 56px 36px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  color: #fff;
  overflow: hidden;
  background: linear-gradient(152deg, #0d1836 0%, #14275a 46%, #2747bb 100%);
}

.orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(2px);
  pointer-events: none;
}
.orb-1 {
  width: 420px;
  height: 420px;
  right: -150px;
  top: -120px;
  background: radial-gradient(circle at 30% 30%, rgba(107, 144, 247, 0.55), rgba(61, 109, 242, 0.05) 70%);
}
.orb-2 {
  width: 320px;
  height: 320px;
  left: -110px;
  bottom: -90px;
  background: radial-gradient(circle at 60% 40%, rgba(30, 196, 178, 0.38), rgba(30, 196, 178, 0) 70%);
}
.orb-3 {
  width: 180px;
  height: 180px;
  right: 16%;
  bottom: 20%;
  border: 1px solid rgba(255, 255, 255, 0.14);
  background: rgba(255, 255, 255, 0.04);
}

.brand-top {
  position: relative;
  display: flex;
  align-items: center;
  gap: 14px;
  z-index: 1;
}
.brand-logo {
  width: 50px;
  height: 50px;
  border-radius: 14px;
  background: linear-gradient(135deg, #5b86ff, #3d6df2);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 10px 24px rgba(9, 23, 66, 0.45);
}
.brand-name {
  font-size: 20px;
  font-weight: 700;
  letter-spacing: 1px;
}
.brand-en {
  font-size: 11px;
  letter-spacing: 1.4px;
  color: rgba(255, 255, 255, 0.55);
  margin-top: 2px;
  text-transform: uppercase;
}

.brand-main {
  position: relative;
  z-index: 1;
  padding: 20px 0;
}
.eyebrow {
  display: inline-block;
  padding: 6px 14px;
  border-radius: 999px;
  font-size: 12.5px;
  letter-spacing: 1px;
  color: #bcd0ff;
  background: rgba(255, 255, 255, 0.09);
  border: 1px solid rgba(255, 255, 255, 0.16);
  margin-bottom: 22px;
}
.brand-main h1 {
  font-size: 38px;
  line-height: 1.32;
  margin: 0 0 18px;
  font-weight: 800;
  letter-spacing: 1px;
}
.lead {
  font-size: 14.5px;
  line-height: 1.9;
  color: rgba(226, 234, 255, 0.78);
  margin: 0 0 30px;
  max-width: 470px;
}
.feature-list {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: 18px;
}
.feature-list li {
  display: flex;
  gap: 14px;
  align-items: flex-start;
}
.feature-list .fic {
  width: 40px;
  height: 40px;
  border-radius: 11px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 19px;
  color: #cfe0ff;
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.14);
}
.feature-list b {
  display: block;
  font-size: 15px;
  font-weight: 600;
  margin-bottom: 4px;
}
.feature-list em {
  font-style: normal;
  font-size: 12.8px;
  line-height: 1.7;
  color: rgba(214, 225, 255, 0.68);
}
.brand-foot {
  position: relative;
  z-index: 1;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
  letter-spacing: 0.4px;
}

/* ---------- 表单区 ---------- */
.form-panel {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 32px 24px;
  position: relative;
  background: radial-gradient(circle at 85% 10%, #f0f4ff 0%, #fff 42%);
}
.form-wrap {
  width: 100%;
  max-width: 432px;
}
.form-head {
  margin-bottom: 26px;
}
.form-head h2 {
  margin: 0 0 8px;
  font-size: 28px;
  font-weight: 800;
  color: var(--c-ink);
  letter-spacing: 0.5px;
}
.form-head p {
  margin: 0;
  color: var(--c-muted);
  font-size: 14px;
}
.form-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: -4px 0 18px;
}
.form-row .tip {
  font-size: 12.5px;
  color: #9aa4b8;
}
.submit-btn {
  width: 100%;
  height: 46px;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 4px;
  border-radius: 10px;
  background: linear-gradient(90deg, #3d6df2, #5583ff);
  border: none;
  box-shadow: 0 10px 22px rgba(61, 109, 242, 0.28);
}
.submit-btn:hover {
  background: linear-gradient(90deg, #3562e6, #4a78f5);
}

.divider {
  display: flex;
  align-items: center;
  gap: 12px;
  margin: 26px 0 14px;
  color: #9aa4b8;
  font-size: 12.5px;
}
.divider::before,
.divider::after {
  content: '';
  flex: 1;
  height: 1px;
  background: #e9edf5;
}

.demo-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 10px;
}
.demo-item {
  text-align: left;
  border: 1px solid #e7ebf3;
  background: #fafbfe;
  border-radius: 11px;
  padding: 10px 11px;
  cursor: pointer;
  display: flex;
  flex-direction: column;
  gap: 4px;
  transition: all 0.18s ease;
  font-family: inherit;
}
.demo-item:hover {
  border-color: #b7c9ff;
  background: #f3f7ff;
  transform: translateY(-2px);
  box-shadow: 0 8px 18px rgba(61, 109, 242, 0.12);
}
.demo-role {
  align-self: flex-start;
  font-size: 11.5px;
  font-weight: 600;
  padding: 1px 8px;
  border-radius: 999px;
}
.demo-role.blue {
  background: #eaf0ff;
  color: #3d6df2;
}
.demo-role.teal {
  background: #e3f8f5;
  color: #0ea596;
}
.demo-role.violet {
  background: #f0ebff;
  color: #6d4ce8;
}
.demo-acc {
  font-size: 12.5px;
  font-weight: 600;
  color: var(--c-ink);
  font-variant-numeric: tabular-nums;
  white-space: nowrap;
}
.demo-desc {
  font-size: 11px;
  color: #8b96ab;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.form-foot {
  margin-top: 22px;
  text-align: center;
  font-size: 13.5px;
  color: var(--c-muted);
}
.form-foot a {
  font-weight: 600;
  margin-left: 2px;
}
.form-copy {
  position: absolute;
  bottom: 18px;
  font-size: 12px;
  color: #a3adc0;
}

/* ---------- 响应式 ---------- */
@media (max-width: 1024px) {
  .brand-panel {
    width: 44%;
    padding: 36px 36px 28px;
  }
  .brand-main h1 {
    font-size: 30px;
  }
}

@media (max-width: 860px) {
  .login-page {
    flex-direction: column;
  }
  .brand-panel {
    width: 100%;
    max-width: none;
    padding: 26px 24px 22px;
    gap: 18px;
  }
  .brand-main {
    padding: 6px 0 0;
  }
  .brand-main h1 {
    font-size: 24px;
    margin-bottom: 10px;
  }
  .lead,
  .feature-list,
  .brand-foot {
    display: none;
  }
  .eyebrow {
    margin-bottom: 12px;
  }
  .form-panel {
    padding: 28px 20px 40px;
    justify-content: flex-start;
  }
  .form-copy {
    position: static;
    margin-top: 28px;
  }
}

@media (max-width: 480px) {
  .demo-grid {
    grid-template-columns: 1fr;
  }
  .demo-item {
    flex-direction: row;
    align-items: center;
    gap: 8px;
    flex-wrap: wrap;
  }
  .form-head h2 {
    font-size: 24px;
  }
}
</style>