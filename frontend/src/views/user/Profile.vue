<template>
  <div class="user-container">
    <!-- 顶部头部栏：金黄色背景 -->
    <div class="profile-head">
      <div class="profile-head-inner">
        <div v-if="!userStore.isLogin" class="profile-login" @click="goLogin">
          <div class="avatar empty">
            <el-icon :size="32"><User /></el-icon>
          </div>
          <div class="login-text">
            <div class="hi">Hi，您未登录</div>
            <div class="login-tip">点击登录 / 注册</div>
          </div>
          <el-icon class="arr"><ArrowRight /></el-icon>
        </div>
        <div v-else class="profile-login">
          <div class="avatar">
            <img v-if="userStore.userInfo?.avatar" :src="userStore.userInfo.avatar" />
            <span v-else>{{ (userStore.userInfo?.name || userStore.userInfo?.username || 'U')[0] }}</span>
          </div>
          <div class="login-text">
            <div class="hi">{{ userStore.userInfo?.name || userStore.userInfo?.username }}</div>
            <div class="login-tip">{{ userStore.userInfo?.phone || '欢迎您' }}</div>
          </div>
          <el-icon class="arr" @click="goEdit"><ArrowRight /></el-icon>
        </div>
      </div>
    </div>

    <!-- 菜单列表 -->
    <div class="menu-list">
      <div v-for="m in menus" :key="m.path" class="menu-item" @click="goMenu(m)">
        <div class="menu-icon" :style="{ background: m.bg }">
          <el-icon><component :is="m.icon" /></el-icon>
        </div>
        <div class="menu-text">{{ m.label }}</div>
        <el-icon class="menu-arr"><ArrowRight /></el-icon>
      </div>
    </div>

    <!-- 退出登录 -->
    <div v-if="userStore.isLogin" class="logout-area">
      <button class="btn-ghost" @click="handleLogout">退出登录</button>
    </div>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessageBox, ElMessage } from 'element-plus'
import {
  User, ArrowRight, House, List, Document, Phone, Document as DocIcon
} from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

const menus = [
  { label: '我的订单', path: '/orders', icon: List, bg: '#d6eaff' },
  { label: '我的宠物', path: '/pets', icon: User, bg: '#d6f0e0' },
  { label: '服务流程', path: '/guide', icon: Document, bg: '#ffe0ec' },
  { label: '纪念馆', path: '/memorials', icon: House, bg: '#fff4d6' },
  { label: '联系我们', path: '/contact', icon: Phone, bg: '#d6eaff' }
]

function goLogin() { router.push('/login') }
function goEdit() { /* 资料编辑预留：直接跳转个人资料编辑 */
  router.push('/profile')
}

function goMenu(m) {
  if (!userStore.isLogin) {
    router.push({ path: '/login', query: { redirect: m.path } })
    return
  }
  if (m.path) router.push(m.path)
}

async function handleLogout() {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', { type: 'warning' })
  } catch (e) { return }
  await userStore.logout()
  ElMessage.success('已退出登录')
  router.push('/')
}

onMounted(() => {
  if (userStore.isLogin && !userStore.userInfo) {
    userStore.fetchUserInfo().catch(() => {})
  }
})
</script>

<style scoped>
.profile-head {
  background: #d4a028;
  padding: 28px 16px 36px;
  border-radius: 0 0 24px 24px;
}
.profile-head-inner { color: #ffffff; }
.profile-login {
  display: flex;
  align-items: center;
  gap: 14px;
  cursor: pointer;
}
.avatar {
  width: 58px;
  height: 58px;
  border-radius: 50%;
  background: rgba(255,255,255,0.25);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #ffffff;
  font-size: 22px;
  font-weight: 600;
  overflow: hidden;
  flex-shrink: 0;
}
.avatar img { width: 100%; height: 100%; object-fit: cover; }
.login-text { flex: 1; }
.hi { font-size: 18px; font-weight: 700; }
.login-tip { font-size: 12px; opacity: 0.9; margin-top: 4px; }
.arr { font-size: 18px; }

.menu-list {
  margin: -22px 12px 0;
  background: #ffffff;
  border-radius: 20px;
  padding: 6px 0;
  box-shadow: 0 4px 16px rgba(0,0,0,0.06);
  position: relative;
  z-index: 2;
}
.menu-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 16px;
  cursor: pointer;
  border-bottom: 1px solid #f5f5f5;
}
.menu-item:last-child { border-bottom: none; }
.menu-icon {
  width: 36px;
  height: 36px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #233047;
  font-size: 18px;
}
.menu-text { flex: 1; font-size: 14px; color: #222222; }
.menu-arr { color: #cccccc; font-size: 14px; }

.logout-area { padding: 24px 24px 0; }
</style>
