import { defineStore } from 'pinia'
import { storage } from '@/utils/storage'
import {
  login as userLoginApi,
  register as registerApi,
  logout as userLogoutApi,
  getUserInfo,
  adminLogin,
  adminLogout
} from '@/api/auth'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: storage.getToken(),
    userInfo: storage.getUser()
  }),
  getters: {
    isLogin: (state) => !!state.token
  },
  actions: {
    async login(loginForm) {
      const res = await userLoginApi(loginForm)
      this.token = res.data.token
      this.userInfo = {
        id: res.data.id,
        username: res.data.username,
        name: res.data.name,
        avatar: res.data.avatar,
        role: res.data.role
      }
      storage.setToken(this.token)
      storage.setUser(this.userInfo)
      return res
    },
    async register(registerForm) {
      return await registerApi(registerForm)
    },
    async fetchUserInfo() {
      const res = await getUserInfo()
      this.userInfo = res.data
      storage.setUser(this.userInfo)
      return res
    },
    async logout() {
      try {
        await userLogoutApi()
      } catch (e) {
        // 忽略登出接口错误
      }
      this.token = ''
      this.userInfo = null
      storage.removeToken()
      storage.removeUser()
    }
  }
})

export const useAdminStore = defineStore('admin', {
  state: () => ({
    token: storage.getAdminToken(),
    adminUser: storage.getAdminUser()
  }),
  getters: {
    isLogin: (state) => !!state.token
  },
  actions: {
    async login(loginForm) {
      const res = await adminLogin(loginForm)
      this.token = res.data.token
      this.adminUser = {
        id: res.data.id,
        username: res.data.username,
        name: res.data.name,
        avatar: res.data.avatar,
        role: res.data.role
      }
      storage.setAdminToken(this.token)
      storage.setAdminUser(this.adminUser)
      return res
    },
    async logout() {
      try {
        await adminLogout()
      } catch (e) {
        // 忽略
      }
      this.token = ''
      this.adminUser = null
      storage.removeAdminToken()
      storage.removeAdminUser()
    }
  }
})
