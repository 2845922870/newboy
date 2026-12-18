<template>
  <div class="user-layout">
    <!-- 顶部导航 -->
    <header class="top-bar">
      <div class="logo" @click="router.push('/')">
        <span class="logo-icon">🐾</span>
        <span class="logo-text">宠物殡葬</span>
      </div>
      <div class="top-actions">
        <el-icon v-if="!userStore.isLogin" @click="router.push('/login')"><User /></el-icon>
        <el-icon v-else @click="router.push('/profile')"><UserFilled /></el-icon>
      </div>
    </header>

    <!-- 主内容区 -->
    <main class="main-content">
      <router-view v-slot="{ Component }">
        <transition name="fade" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </main>

    <!-- 底部 tab 导航 -->
    <nav class="tab-bar">
      <div
        v-for="tab in tabs"
        :key="tab.path"
        class="tab-item"
        :class="{ active: isActive(tab) }"
        @click="router.push(tab.path)"
      >
        <el-icon :size="22"><component :is="tab.icon" /></el-icon>
        <span class="tab-label">{{ tab.label }}</span>
      </div>
    </nav>
  </div>
</template>

<script setup>
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'
import { HomeFilled, Goods, List, User, UserFilled } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const tabs = [
  { path: '/', label: '首页', icon: HomeFilled },
  { path: '/services', label: '服务', icon: Goods },
  { path: '/orders', label: '订单', icon: List },
  { path: '/profile', label: '我的', icon: User }
]

function isActive(tab) {
  if (tab.path === '/') return route.path === '/'
  return route.path.startsWith(tab.path)
}
</script>

<style scoped>
.user-layout {
  max-width: 480px;
  margin: 0 auto;
  min-height: 100vh;
  background: #f7f9fa;
  position: relative;
  padding-bottom: 70px;
  box-shadow: 0 0 20px rgba(0, 0, 0, 0.03);
}

.top-bar {
  position: sticky;
  top: 0;
  z-index: 100;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 16px;
  background: #ffffff;
  border-bottom: 1px solid #f0f0f0;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.logo-icon {
  font-size: 22px;
}

.logo-text {
  font-size: 18px;
  font-weight: 700;
  color: #233047;
}

.top-actions .el-icon {
  font-size: 22px;
  color: #233047;
  cursor: pointer;
}

.main-content {
  min-height: calc(100vh - 110px);
}

.tab-bar {
  position: fixed;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 100%;
  max-width: 480px;
  display: flex;
  background: #ffffff;
  border-top: 1px solid #f0f0f0;
  padding: 8px 0;
  z-index: 100;
}

.tab-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
  cursor: pointer;
  color: #888888;
  transition: color 0.2s;
}

.tab-item.active {
  color: #d4a028;
}

.tab-label {
  font-size: 11px;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
