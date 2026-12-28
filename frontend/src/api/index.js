import request from './request'

/* ---------------- 认证 ---------------- */
export const login = (data) => request.post('/auth/login', data)
export const register = (data) => request.post('/auth/register', data)
export const getMe = () => request.get('/auth/me')
export const changePassword = (data) => request.put('/auth/password', data)
export const updateProfile = (data) => request.put('/auth/profile', data)
export const getAuthClasses = () => request.get('/auth/classes')

/* ---------------- 用户管理 ---------------- */
export const pageUsers = (params) => request.get('/users', { params })
export const updateUserStatus = (id, status) => request.put(`/users/${id}/status`, null, { params: { status } })
export const resetUserPassword = (id) => request.post(`/users/${id}/reset-password`)

/* ---------------- 学院 ---------------- */
export const listDepartments = (params) => request.get('/departments', { params })
export const createDepartment = (data) => request.post('/departments', data)
export const updateDepartment = (id, data) => request.put(`/departments/${id}`, data)
export const deleteDepartment = (id) => request.delete(`/departments/${id}`)

/* ---------------- 专业 ---------------- */
export const pageMajors = (params) => request.get('/majors', { params })
export const majorOptions = (params) => request.get('/majors/options', { params })
export const createMajor = (data) => request.post('/majors', data)
export const updateMajor = (id, data) => request.put(`/majors/${id}`, data)
export const deleteMajor = (id) => request.delete(`/majors/${id}`)

/* ---------------- 班级 ---------------- */
export const pageClasses = (params) => request.get('/classes', { params })
export const classOptions = (params) => request.get('/classes/options', { params })
export const createClass = (data) => request.post('/classes', data)
export const updateClass = (id, data) => request.put(`/classes/${id}`, data)
export const deleteClass = (id) => request.delete(`/classes/${id}`)

/* ---------------- 学生 ---------------- */
export const pageStudents = (params) => request.get('/students', { params })
export const createStudent = (data) => request.post('/students', data)
export const updateStudent = (id, data) => request.put(`/students/${id}`, data)
export const deleteStudent = (id) => request.delete(`/students/${id}`)
export const resetStudentPassword = (id) => request.post(`/students/${id}/reset-password`)

/* ---------------- 教师 ---------------- */
export const pageTeachers = (params) => request.get('/teachers', { params })
export const teacherOptions = () => request.get('/teachers/options')
export const createTeacher = (data) => request.post('/teachers', data)
export const updateTeacher = (id, data) => request.put(`/teachers/${id}`, data)
export const deleteTeacher = (id) => request.delete(`/teachers/${id}`)
export const resetTeacherPassword = (id) => request.post(`/teachers/${id}/reset-password`)

/* ---------------- 课程 ---------------- */
export const pageCourses = (params) => request.get('/courses', { params })
export const courseOptions = () => request.get('/courses/options')
export const createCourse = (data) => request.post('/courses', data)
export const updateCourse = (id, data) => request.put(`/courses/${id}`, data)
export const deleteCourse = (id) => request.delete(`/courses/${id}`)

/* ---------------- 学期 ---------------- */
export const listSemesters = () => request.get('/semesters')
export const createSemester = (data) => request.post('/semesters', data)
export const updateSemester = (id, data) => request.put(`/semesters/${id}`, data)
export const deleteSemester = (id) => request.delete(`/semesters/${id}`)
export const setCurrentSemester = (id) => request.put(`/semesters/${id}/current`)

/* ---------------- 教学班（开课） ---------------- */
export const pageOfferings = (params) => request.get('/offerings', { params })
export const myOfferings = (params) => request.get('/offerings/my', { params })
export const getOffering = (id) => request.get(`/offerings/${id}`)
export const getOfferingStudents = (id) => request.get(`/offerings/${id}/students`)
export const createOffering = (data) => request.post('/offerings', data)
export const updateOffering = (id, data) => request.put(`/offerings/${id}`, data)
export const deleteOffering = (id) => request.delete(`/offerings/${id}`)

/* ---------------- 选课名单 ---------------- */
export const addEnrollment = (data) => request.post('/enrollments', data)
export const batchEnrollClass = (data) => request.post('/enrollments/batch-class', data)
export const removeEnrollment = (id) => request.delete(`/enrollments/${id}`)

/* ---------------- 成绩 ---------------- */
export const saveGrade = (data) => request.post('/grades/save', data)
export const batchSaveGrades = (data) => request.post('/grades/batch-save', data)
export const submitOffering = (offeringId) => request.post(`/grades/submit/${offeringId}`)
export const reviewGrades = (data) => request.post('/grades/review', data)
export const withdrawOffering = (offeringId, reason) => request.post(`/grades/withdraw/${offeringId}`, null, { params: { reason } })
export const queryGrades = (params) => request.get('/grades/query', { params })
export const myGrades = (params) => request.get('/grades/my', { params })
export const getTranscript = (params) => request.get('/grades/transcript', { params })

/* ---------------- 统计分析 ---------------- */
export const adminDashboard = (params) => request.get('/stats/admin/dashboard', { params })
export const teacherDashboard = (params) => request.get('/stats/teacher/dashboard', { params })
export const offeringStats = (id) => request.get(`/stats/offering/${id}`)
export const studentOverview = () => request.get('/stats/student/overview')

/* ---------------- 公告 ---------------- */
export const pageNotices = (params) => request.get('/notices', { params })
export const createNotice = (data) => request.post('/notices', data)
export const updateNotice = (id, data) => request.put(`/notices/${id}`, data)
export const deleteNotice = (id) => request.delete(`/notices/${id}`)

/* ---------------- 操作日志 ---------------- */
export const pageLogs = (params) => request.get('/logs', { params })