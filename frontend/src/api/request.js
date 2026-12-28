import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

export const TOKEN_KEY = 'grade_token'
export const USER_KEY = 'grade_user'

const service = axios.create({
  baseURL: import.meta.env.VITE_API_BASE || '/api',
  timeout: 20000
})

service.interceptors.request.use((config) => {
  const token = localStorage.getItem(TOKEN_KEY)
  if (token) {
    config.headers.Authorization = 'Bearer ' + token
  }
  return config
})

service.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res && typeof res === 'object' && 'code' in res) {
      if (res.code === 200) {
        return res
      }
      if (res.code === 401) {
        localStorage.removeItem(TOKEN_KEY)
        localStorage.removeItem(USER_KEY)
        const current = router.currentRoute.value
        if (current.path !== '/login') {
          router.push({ path: '/login', query: { redirect: current.fullPath } })
        }
        ElMessage.error(res.message || '登录状态已失效，请重新登录')
      } else {
        ElMessage.error(res.message || '操作失败，请稍后重试')
      }
      return Promise.reject(new Error(res.message || 'request error'))
    }
    return response
  },
  (error) => {
    const msg = error?.response?.data?.message || (error.code === 'ECONNABORTED' ? '请求超时，请稍后重试' : '网络异常，请稍后重试')
    ElMessage.error(msg)
    return Promise.reject(error)
  }
)

export default service