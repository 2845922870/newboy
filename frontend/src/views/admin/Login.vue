<template>
  <div class="admin-login">
    <div class="login-box">
      <div class="brand">
        <div class="logo">🐾</div>
        <h1 class="title">宠物殡葬后台</h1>
        <p class="subtitle">ADMIN MANAGEMENT SYSTEM</p>
      </div>
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        class="login-form"
        label-position="top"
        @keyup.enter="handleLogin"
      >
        <el-form-item prop="username" label="管理员账号">
          <el-input v-model="form.username" placeholder="请输入账号" size="large" :prefix-icon="User" />
        </el-form-item>
        <el-form-item prop="password" label="密码">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            size="large"
            show-password
            :prefix-icon="Lock"
          />
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            class="login-btn"
            size="large"
            :loading="loading"
            @click="handleLogin"
          >
            登 录
          </el-button>
        </el-form-item>
      </el-form>
      <div class="footer-link">
        <router-link to="/" class="back-link">← 返回用户端</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { useAdminStore } from '@/store/user'

const router = useRouter()
const adminStore = useAdminStore()

const formRef = ref(null)
const loading = ref(false)
const form = reactive({
  username: '',
  password: ''
})
const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function handleLogin() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }
  loading.value = true
  try {
    await adminStore.login({ username: form.username, password: form.password })
    ElMessage.success('登录成功')
    router.push('/admin/dashboard')
  } catch (e) {
    // 错误信息已由请求拦截器统一提示
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.admin-login {
  min-height: 100vh;
  background: #233047;
  display: flex;
  align-items: center;
  justify-content: center;
}

.login-box {
  width: 380px;
  max-width: 92vw;
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 16px;
  padding: 36px 32px 28px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.35);
}

.brand {
  text-align: center;
  margin-bottom: 24px;
}

.logo {
  font-size: 40px;
  line-height: 1;
}

.title {
  margin-top: 8px;
  font-size: 22px;
  font-weight: 700;
  color: #ffffff;
  letter-spacing: 1px;
}

.subtitle {
  margin-top: 6px;
  font-size: 11px;
  color: #8a93a6;
  letter-spacing: 2px;
}

.login-form :deep(.el-form-item__label) {
  color: #c0c4cc;
  font-size: 13px;
}

.login-form :deep(.el-input__wrapper) {
  background: rgba(255, 255, 255, 0.06);
  box-shadow: 0 0 0 1px rgba(255, 255, 255, 0.12) inset;
}

.login-form :deep(.el-input__inner) {
  color: #ffffff;
}

.login-form :deep(.el-input__inner::placeholder) {
  color: #6b7388;
}

.login-form :deep(.el-input__prefix) {
  color: #8a93a6;
}

.login-btn {
  width: 100%;
  background: #d4a028;
  border-color: #d4a028;
  color: #ffffff;
  font-weight: 600;
  letter-spacing: 4px;
  border-radius: 8px;
}

.login-btn:hover,
.login-btn:focus {
  background: #c2922a;
  border-color: #c2922a;
  color: #ffffff;
}

.footer-link {
  margin-top: 18px;
  text-align: center;
}

.back-link {
  font-size: 13px;
  color: #8a93a6;
  transition: color 0.2s;
}

.back-link:hover {
  color: #d4a028;
}
</style>
