<script setup lang="ts">
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const auth = useAuthStore()

function handleLogout() {
  auth.logout()
  router.push('/')
}
</script>

<template>
  <div class="app-layout">
    <header class="app-header">
      <div class="app-header-inner">
        <router-link to="/app" class="app-logo">✈️ 智旅规划</router-link>
        <div class="app-nav">
          <router-link to="/app" class="nav-link">我的行程</router-link>
          <router-link to="/app/plans/new" class="nav-link">新建规划</router-link>
        </div>
        <div class="app-user">
          <span class="username">{{ auth.username }}</span>
          <button class="btn btn-secondary btn-sm" @click="handleLogout">退出</button>
        </div>
      </div>
    </header>
    <main class="app-main container">
      <router-view />
    </main>
  </div>
</template>

<style scoped>
.app-layout {
  min-height: 100vh;
  background: var(--gray-50);
}

.app-header {
  background: white;
  border-bottom: 1px solid var(--gray-200);
  position: sticky;
  top: 0;
  z-index: 100;
}

.app-header-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  height: 60px;
  display: flex;
  align-items: center;
  gap: 32px;
}

.app-logo {
  font-size: 20px;
  font-weight: 700;
  color: var(--primary);
  text-decoration: none;
}

.app-nav {
  display: flex;
  gap: 20px;
  flex: 1;
}

.nav-link {
  color: var(--gray-600);
  font-size: 15px;
  font-weight: 500;
  text-decoration: none;
  padding: 4px 0;
}

.nav-link:hover {
  color: var(--primary);
  text-decoration: none;
}

.nav-link.router-link-active {
  color: var(--primary);
}

.app-user {
  display: flex;
  align-items: center;
  gap: 12px;
}

.username {
  font-size: 14px;
  color: var(--gray-600);
}

.app-main {
  padding: 24px 20px;
}
</style>
