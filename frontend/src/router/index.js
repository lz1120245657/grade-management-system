import { createRouter, createWebHistory } from 'vue-router'
import { TOKEN_KEY, USER_KEY } from '../api/request'
import { homePathByRole } from '../utils/format'

function currentUser() {
  try {
    return JSON.parse(localStorage.getItem(USER_KEY) || 'null')
  } catch (e) {
    return null
  }
}

const routes = [
  { path: '/login', name: 'login', component: () => import('../views/Login.vue'), meta: { public: true, title: '登录' } },
  { path: '/register', name: 'register', component: () => import('../views/Register.vue'), meta: { public: true, title: '学生注册' } },
  {
    path: '/',
    component: () => import('../layout/MainLayout.vue'),
    children: [
      /* ---------- 教务管理员 ---------- */
      { path: 'admin/dashboard', component: () => import('../views/admin/AdminDashboard.vue'), meta: { roles: ['ADMIN'], title: '数据看板' } },
      { path: 'admin/departments', component: () => import('../views/admin/Departments.vue'), meta: { roles: ['ADMIN'], title: '学院管理' } },
      { path: 'admin/majors', component: () => import('../views/admin/Majors.vue'), meta: { roles: ['ADMIN'], title: '专业管理' } },
      { path: 'admin/classes', component: () => import('../views/admin/Classes.vue'), meta: { roles: ['ADMIN'], title: '班级管理' } },
      { path: 'admin/students', component: () => import('../views/admin/Students.vue'), meta: { roles: ['ADMIN'], title: '学生管理' } },
      { path: 'admin/teachers', component: () => import('../views/admin/Teachers.vue'), meta: { roles: ['ADMIN'], title: '教师管理' } },
      { path: 'admin/courses', component: () => import('../views/admin/Courses.vue'), meta: { roles: ['ADMIN'], title: '课程管理' } },
      { path: 'admin/semesters', component: () => import('../views/admin/Semesters.vue'), meta: { roles: ['ADMIN'], title: '学期管理' } },
      { path: 'admin/offerings', component: () => import('../views/admin/Offerings.vue'), meta: { roles: ['ADMIN'], title: '教学班管理' } },
      { path: 'admin/offering/:id', component: () => import('../views/admin/GradeDetail.vue'), meta: { roles: ['ADMIN'], title: '教学班成绩详情' } },
      { path: 'admin/review', component: () => import('../views/admin/GradeReview.vue'), meta: { roles: ['ADMIN'], title: '成绩审核' } },
      { path: 'admin/grades', component: () => import('../views/admin/GradeQuery.vue'), meta: { roles: ['ADMIN'], title: '成绩查询' } },
      { path: 'admin/users', component: () => import('../views/admin/Users.vue'), meta: { roles: ['ADMIN'], title: '用户管理' } },
      { path: 'admin/notices', component: () => import('../views/admin/Notices.vue'), meta: { roles: ['ADMIN'], title: '公告管理' } },
      { path: 'admin/logs', component: () => import('../views/admin/Logs.vue'), meta: { roles: ['ADMIN'], title: '操作日志' } },

      /* ---------- 任课教师 ---------- */
      { path: 'teacher/dashboard', component: () => import('../views/teacher/TeacherDashboard.vue'), meta: { roles: ['TEACHER'], title: '教师工作台' } },
      { path: 'teacher/offerings', component: () => import('../views/teacher/TeacherOfferings.vue'), meta: { roles: ['TEACHER'], title: '我的教学班' } },
      { path: 'teacher/grade/:offeringId', component: () => import('../views/teacher/GradeEntry.vue'), meta: { roles: ['TEACHER'], title: '成绩录入' } },
      { path: 'teacher/notices', component: () => import('../views/admin/Notices.vue'), meta: { roles: ['TEACHER'], title: '通知公告' } },

      /* ---------- 学生 ---------- */
      { path: 'student/overview', component: () => import('../views/student/StudentOverview.vue'), meta: { roles: ['STUDENT'], title: '成绩概览' } },
      { path: 'student/grades', component: () => import('../views/student/StudentGrades.vue'), meta: { roles: ['STUDENT'], title: '我的成绩' } },
      { path: 'student/transcript', component: () => import('../views/student/StudentTranscript.vue'), meta: { roles: ['STUDENT'], title: '电子成绩单' } },
      { path: 'student/notices', component: () => import('../views/admin/Notices.vue'), meta: { roles: ['STUDENT'], title: '通知公告' } },

      /* ---------- 公共 ---------- */
      { path: 'profile', component: () => import('../views/Profile.vue'), meta: { title: '个人中心' } }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior() {
    return { top: 0 }
  }
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} · 大学成绩管理系统` : '大学成绩管理系统'
  const token = localStorage.getItem(TOKEN_KEY)
  const user = currentUser()
  const role = user?.role

  if (to.meta.public) {
    if (token && role) {
      return next(homePathByRole(role))
    }
    return next()
  }
  if (!token || !role) {
    if (to.path === '/login') return next()
    return next({ path: '/login', query: to.fullPath && to.fullPath !== '/' ? { redirect: to.fullPath } : {} })
  }
  if (to.path === '/') {
    return next(homePathByRole(role))
  }
  if (to.meta.roles && !to.meta.roles.includes(role)) {
    return next(homePathByRole(role))
  }
  next()
})

export default router