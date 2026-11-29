import axios from 'axios'
import { ElMessage } from 'element-plus'

const http = axios.create({ baseURL: '/api', timeout: 10000 })

http.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

http.interceptors.response.use(
  (response) => response.data.data,
  (error) => {
    const status = error.response?.status
    const url = error.config?.url || ''
    // 登录、注册接口的 401 属于凭据错误，直接展示后端提示，不清登录态、不跳转
    const isAuthEntry = url.includes('/auth/login') || url.includes('/auth/register')
    if (status === 401 && isAuthEntry) {
      ElMessage.error(error.response?.data?.message || '账号或密码错误')
    } else if (status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      ElMessage.error('登录已过期，请重新登录')
      location.hash = '#/login'
    } else {
      ElMessage.error(error.response?.data?.message || '请求失败')
    }
    return Promise.reject(error)
  },
)

export default http
