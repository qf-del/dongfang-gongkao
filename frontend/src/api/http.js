import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

// 统一 axios 实例：自动带上 JWT，统一处理 401/403 与业务错误码
const http = axios.create({
  baseURL: import.meta.env.VITE_API_BASE || '/api',
  timeout: 20000
})

http.interceptors.request.use((config) => {
  const token = localStorage.getItem('gk_token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

http.interceptors.response.use(
  (response) => {
    // 文件下载（Excel）直接返回原始数据
    if (response.config.responseType === 'blob') {
      return response
    }
    const body = response.data
    if (body && typeof body === 'object' && 'code' in body) {
      if (body.code === 0) {
        return body
      }
      ElMessage.error(body.message || '请求失败')
      if (body.code === 401) {
        localStorage.removeItem('gk_token')
        localStorage.removeItem('gk_user')
        router.push('/login')
      }
      return Promise.reject(new Error(body.message || '请求失败'))
    }
    return body
  },
  (error) => {
    ElMessage.error(error.response?.data?.message || '网络异常，请检查后端服务是否启动')
    return Promise.reject(error)
  }
)

export default http
