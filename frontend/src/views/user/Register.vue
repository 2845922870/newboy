<template>
  <div class="auth-page">
    <div class="auth-card">
      <div class="auth-head">
        <div class="auth-icon">🐾</div>
        <div class="auth-title">创建账号</div>
        <div class="auth-sub">CREATE ACCOUNT</div>
      </div>

      <form @submit.prevent="handleRegister">
        <div class="form-row">
          <input v-model="form.username" class="field-input" placeholder="用户名" />
        </div>
        <div class="form-row">
          <input v-model="form.nickname" class="field-input" placeholder="昵称" />
        </div>
        <div class="form-row">
          <input v-model="form.phone" class="field-input" placeholder="手机号" />
        </div>
        <div class="form-row">
          <input v-model="form.password" type="password" class="field-input" placeholder="密码" />
        </div>
        <div class="form-row">
          <input v-model="form.confirmPassword" type="password" class="field-input" placeholder="确认密码" />
        </div>
        <div class="form-row gender-row">
          <label class="gender-label">性别</label>
          <div class="gender-opts">
            <span class="gender-opt" :class="{ on: form.gender === 1 }" @click="form.gender = 1">男</span>
            <span class="gender-opt" :class="{ on: form.gender === 2 }" @click="form.gender = 2">女</span>
            <span class="gender-opt" :class="{ on: form.gender === 0 }" @click="form.gender = 0">保密</span>
          </div>
        </div>
        <button class="btn-primary" :disabled="loading" type="submit">
          {{ loading ? '提交中...' : '注册' }}
        </button>
      </form>

      <div class="auth-foot">
        已有账号？<router-link to="/login" class="link-gold">返回登录</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)

const form = ref({
  username: '',
  nickname: '',
  phone: '',
  password: '',
  confirmPassword: '',
  gender: 0
})

async function handleRegister() {
  if (!form.value.username || !form.value.password) {
    ElMessage.warning('请填写用户名和密码')
    return
  }
  if (form.value.password !== form.value.confirmPassword) {
    ElMessage.warning('两次密码不一致')
    return
  }
  loading.value = true
  try {
    await userStore.register(form.value)
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } catch (e) {
    // 错误已提示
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
.auth-head { text-align: center; margin-bottom: 20px; }
.auth-icon { font-size: 40px; }
.auth-title { font-size: 22px; font-weight: 700; color: #233047; margin-top: 6px; }
.auth-sub { font-size: 11px; color: #888888; letter-spacing: 2px; margin-top: 6px; }
.form-row { margin-bottom: 12px; }
.gender-row { display: flex; align-items: center; }
.gender-label { font-size: 13px; color: #666666; margin-right: 12px; }
.gender-opts { display: flex; gap: 8px; }
.gender-opt {
  padding: 6px 16px;
  border-radius: 18px;
  background: #fafbfc;
  color: #888888;
  font-size: 13px;
  cursor: pointer;
  border: 1px solid #ececec;
}
.gender-opt.on { background: #d4a028; color: #ffffff; border-color: #d4a028; }
.btn-primary { margin-top: 6px; }
.auth-foot { text-align: center; font-size: 13px; color: #666666; margin-top: 16px; }
.link-gold { color: #d4a028; font-weight: 600; }
</style>
