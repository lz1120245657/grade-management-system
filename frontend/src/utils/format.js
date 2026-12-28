export function fmtTime(v) {
  if (!v) return '—'
  const s = String(v).replace('T', ' ')
  return s.length >= 16 ? s.slice(0, 16) : s
}

export function fmtDate(v) {
  if (!v) return '—'
  return String(v).slice(0, 10)
}

export function fmtNum(v, digits = 2) {
  if (v === null || v === undefined || v === '') return '—'
  const n = Number(v)
  return Number.isNaN(n) ? v : n.toFixed(digits)
}

export function fmtScore(v) {
  if (v === null || v === undefined || v === '') return '—'
  const n = Number(v)
  return Number.isNaN(n) ? v : (Math.round(n * 10) / 10).toString()
}

export const ROLE_LABEL = {
  ADMIN: '教务管理员',
  TEACHER: '任课教师',
  STUDENT: '学生'
}

export const GRADE_STATUS = {
  DRAFT: { label: '草稿', type: 'info' },
  SUBMITTED: { label: '待审核', type: 'warning' },
  PUBLISHED: { label: '已发布', type: 'success' },
  REJECTED: { label: '已驳回', type: 'danger' }
}

export const GRADE_STATUS_OPTIONS = [
  { value: 'DRAFT', label: '草稿' },
  { value: 'SUBMITTED', label: '待审核' },
  { value: 'PUBLISHED', label: '已发布' },
  { value: 'REJECTED', label: '已驳回' }
]

export const COURSE_TYPES = ['必修', '选修', '限选', '实践']
export const TITLES = ['教授', '副教授', '讲师', '助教']
export const STUDENT_STATUS = ['在读', '休学', '毕业']

export function gradeLevelType(level) {
  switch (level) {
    case '优秀':
      return 'success'
    case '良好':
      return 'primary'
    case '中等':
      return 'warning'
    case '及格':
      return 'info'
    case '不及格':
      return 'danger'
    default:
      return 'info'
  }
}

export function scoreClass(score) {
  if (score === null || score === undefined || score === '') return ''
  const n = Number(score)
  if (Number.isNaN(n)) return ''
  if (n < 60) return 'score-fail'
  if (n >= 90) return 'score-excellent'
  return ''
}

export const DIST_LABELS = ['不及格', '及格', '中等', '良好', '优秀']
export const DIST_KEYS = ['failCount', 'passCount', 'averageCount', 'goodCount', 'excellentCount']
export const DIST_COLORS = ['#ef4444', '#f59e0b', '#3d6df2', '#22b573', '#7c5cf5']

export function distToArray(dist) {
  const d = dist || {}
  return DIST_KEYS.map((k, i) => ({ name: DIST_LABELS[i], value: d[k] || 0, itemStyle: { color: DIST_COLORS[i] } }))
}

export function homePathByRole(role) {
  if (role === 'ADMIN') return '/admin/dashboard'
  if (role === 'TEACHER') return '/teacher/dashboard'
  if (role === 'STUDENT') return '/student/overview'
  return '/login'
}