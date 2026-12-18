import request from '@/utils/request'

/* 用户端认证 */
export function login(data) {
  return request({ url: '/auth/login', method: 'post', data })
}
export function register(data) {
  return request({ url: '/auth/register', method: 'post', data })
}
export function logout() {
  return request({ url: '/auth/logout', method: 'post' })
}
export function getUserInfo() {
  return request({ url: '/auth/info', method: 'get' })
}

/* 管理端认证（管理员登录走 /admin/auth，但接口共用同一套 LoginDTO/LoginVO） */
export function adminLogin(data) {
  return request({ url: '/admin/auth/login', method: 'post', data })
}
export function adminLogout() {
  return request({ url: '/admin/auth/logout', method: 'post' })
}
