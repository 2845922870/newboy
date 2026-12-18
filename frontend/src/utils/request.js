import axios from 'axios'
import { ElMessage } from 'element-plus'
import { storage } from './storage'
import router from '@/router'

const service = axios.create({
  baseURL: '/api',
  timeout: 15000
})

/* 请求拦截：添加 token */
service.interceptors.request.use(
  (config) => {
    // 管理端接口携带管理员 token，否则携带用户 token
    const isAdminApi = config.url && config.url.startsWith('/admin')
    const token = isAdminApi ? storage.getAdminToken() : storage.getToken()
    if (token) {
      config.headers['Authorization'] = 'Bearer ' + token
    }
    return config
  },
  (error) => Promise.reject(error)
)

/* 响应拦截：统一处理错误码 */
service.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code === 200 || res.code === 0) {
      return res
    }
    ElMessage.error(res.message || '请求失败')
    // 401 未授权：清理登录态并跳转登录
    if (res.code === 401) {
      handleUnauthorized()
    }
    return Promise.reject(new Error(res.message || 'Error'))
  },
  (error) => {
    const status = error.response && error.response.status
    if (status === 401) {
      handleUnauthorized()
    } else if (status === 403) {
      ElMessage.error('无权限访问')
    } else {
      ElMessage.error(error.response?.data?.message || error.message || '网络错误')
    }
    return Promise.reject(error)
  }
)

function handleUnauthorized() {
  const path = router.currentRoute.value.path
  if (path.startsWith('/admin')) {
    storage.removeAdminToken()
    storage.removeAdminUser()
    ElMessage.error('登录已过期，请重新登录')
    router.push('/admin/login')
  } else {
    storage.removeToken()
    storage.removeUser()
    ElMessage.error('登录已过期，请重新登录')
    router.push('/login')
  }
}

export default service
