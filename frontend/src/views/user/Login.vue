<template>
  <div class="auth-page">
    <div class="auth-card">
      <div class="auth-head">
        <div class="auth-icon">🐾</div>
        <div class="auth-title">欢迎回来</div>
        <div class="auth-sub">WELCOME BACK</div>
      </div>

      <form @submit.prevent="handleLogin">
        <div class="form-row">
          <input v-model="form.username" class="field-input" placeholder="请输入用户名" autocomplete="username" />
        </div>
        <div class="form-row">
          <input v-model="form.password" type="password" class="field-input" placeholder="请输入密码" autocomplete="current-password" />
        </div>
        <button class="btn-primary" :disabled="loading" type="submit">
          {{ loading ? '登录中...' : '登录' }}
        </button>
      </form>

      <div class="auth-foot">
        还没有账号？<router-link to="/register" class="link-gold">立即注册</router-link>
      </div>
      <div class="auth-foot">
        <router-link to="/admin/login" class="link-dim">管理员登录</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const loading = ref(false)

const form = ref({ username: '', password: '' })

async function handleLogin() {
  if (!form.value.username || !form.value.password) {
    ElMessage.warning('请填写用户名和密码')
    return
  }
  loading.value = true
  try {
    await userStore.login(form.value)
    ElMessage.success('登录成功')
    const redirect = route.query.redirect || '/'
    router.push(redirect)
  } catch (e) {
    // 错误已由响应拦截器提示
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-page {
  min-height: 100vh;
  background: linear-gradient(180deg, #fff7e0 0%, #f7f9fa 60%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
}
.auth-card {
  width: 100%;
  max-width: 400px;
  background: #ffffff;
  border-radius: 24px;
  padding: 32px 24px;
  box-shadow: 0 12px 40px rgba(35, 48, 71, 0.08);
}
.auth-head { text-align: center; margin-bottom: 24px; }
.auth-icon { font-size: 40px; }
.auth-title { font-size: 22px; font-weight: 700; color: #233047; margin-top: 6px; }
.auth-sub { font-size: 11px; color: #888888; letter-spacing: 2px; margin-top: 6px; }
.form-row { margin-bottom: 14px; }
.btn-primary { margin-top: 6px; }
.auth-foot {
  text-align: center;
  font-size: 13px;
  color: #666666;
  margin-top: 16px;
}
.link-gold { color: #d4a028; font-weight: 600; }
.link-dim { color: #888888; font-size: 12px; }
</style>
