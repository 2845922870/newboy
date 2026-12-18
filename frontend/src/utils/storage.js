/**
 * 本地存储工具
 */
const TOKEN_KEY = 'pf_token'
const USER_KEY = 'pf_user'
const ADMIN_TOKEN_KEY = 'pf_admin_token'
const ADMIN_USER_KEY = 'pf_admin_user'

export const storage = {
  /* 用户端 */
  getToken() {
    return localStorage.getItem(TOKEN_KEY) || ''
  },
  setToken(token) {
    localStorage.setItem(TOKEN_KEY, token)
  },
  removeToken() {
    localStorage.removeItem(TOKEN_KEY)
  },
  getUser() {
    const raw = localStorage.getItem(USER_KEY)
    return raw ? JSON.parse(raw) : null
  },
  setUser(user) {
    localStorage.setItem(USER_KEY, JSON.stringify(user))
  },
  removeUser() {
    localStorage.removeItem(USER_KEY)
  },

  /* 管理端 */
  getAdminToken() {
    return localStorage.getItem(ADMIN_TOKEN_KEY) || ''
  },
  setAdminToken(token) {
    localStorage.setItem(ADMIN_TOKEN_KEY, token)
  },
  removeAdminToken() {
    localStorage.removeItem(ADMIN_TOKEN_KEY)
  },
  getAdminUser() {
    const raw = localStorage.getItem(ADMIN_USER_KEY)
    return raw ? JSON.parse(raw) : null
  },
  setAdminUser(user) {
    localStorage.setItem(ADMIN_USER_KEY, JSON.stringify(user))
  },
  removeAdminUser() {
    localStorage.removeItem(ADMIN_USER_KEY)
  },

  clearAll() {
    this.removeToken()
    this.removeUser()
    this.removeAdminToken()
    this.removeAdminUser()
  }
}
