<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const auth = useAuthStore()
const username = ref('')
const password = ref('')
const email = ref('')
const loading = ref(false)
const error = ref('')

async function handleSubmit() {
  error.value = ''
  loading.value = true
  try {
    await auth.register({
      username: username.value,
      password: password.value,
      email: email.value || undefined,
    })
    router.push('/app')
  } catch (e: any) {
    error.value = e.response?.data?.message || '注册失败'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="auth-page">
    <div class="auth-card card">
      <div class="auth-header">
        <router-link to="/" class="back-link">← 返回首页</router-link>
        <h1>注册</h1>
        <p>创建你的账号，开始智能规划</p>
      </div>

      <form @submit.prevent="handleSubmit">
        <div v-if="error" class="error-message">{{ error }}</div>

        <div class="form-group">
          <label>用户名</label>
          <input v-model="username" class="form-input" placeholder="3-50个字符" required />
        </div>

        <div class="form-group">
          <label>邮箱（选填）</label>
          <input v-model="email" type="email" class="form-input" placeholder="your@email.com" />
        </div>

        <div class="form-group">
          <label>密码</label>
          <input v-model="password" type="password" class="form-input" placeholder="至少6个字符" required />
        </div>

        <button type="submit" class="btn btn-primary btn-block" :disabled="loading">
          <span v-if="loading" class="loading-spinner"></span>
          {{ loading ? '注册中...' : '注册' }}
        </button>
      </form>

      <p class="auth-footer">
        已有账号？<router-link to="/login">去登录</router-link>
      </p>
    </div>
  </div>
</template>

<style scoped>
.auth-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, var(--primary-light) 0%, #e0e7ff 100%);
  padding: 20px;
}

.auth-card {
  width: 100%;
  max-width: 400px;
  padding: 40px;
}

.auth-header {
  text-align: center;
  margin-bottom: 32px;
}

.back-link {
  display: block;
  font-size: 14px;
  margin-bottom: 16px;
  color: var(--gray-500);
}

.auth-header h1 {
  font-size: 28px;
  margin-bottom: 8px;
}

.auth-header p {
  color: var(--gray-500);
}

.error-message {
  background: #fef2f2;
  color: var(--danger);
  padding: 10px 14px;
  border-radius: var(--radius);
  font-size: 14px;
  margin-bottom: 16px;
}

.btn-block {
  width: 100%;
  justify-content: center;
  padding: 12px;
  margin-top: 8px;
}

.auth-footer {
  text-align: center;
  margin-top: 24px;
  font-size: 14px;
  color: var(--gray-500);
}
</style>
