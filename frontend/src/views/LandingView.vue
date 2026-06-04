<script setup lang="ts">
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const auth = useAuthStore()
</script>

<template>
  <div class="landing">
    <header class="landing-header">
      <div class="container">
        <div class="logo">✈️ 智旅规划</div>
        <nav>
          <template v-if="auth.isLoggedIn">
            <router-link to="/app" class="btn btn-primary">我的行程</router-link>
          </template>
          <template v-else>
            <router-link to="/login" class="btn btn-secondary">登录</router-link>
            <router-link to="/register" class="btn btn-primary">注册</router-link>
          </template>
        </nav>
      </div>
    </header>

    <section class="hero">
      <div class="container">
        <h1>AI 智能旅游规划专家</h1>
        <p class="hero-subtitle">
          只需输入你的旅行想法，AI 自动生成完整行程单<br />
          支持地图可视化、预算追踪和多人协同编辑
        </p>
        <router-link v-if="auth.isLoggedIn" to="/app/plans/new" class="btn btn-primary btn-lg">
          🚀 开始规划旅程
        </router-link>
        <router-link v-else to="/register" class="btn btn-primary btn-lg">
          🚀 免费开始使用
        </router-link>
      </div>
    </section>

    <section class="features container">
      <div class="feature-card card">
        <div class="feature-icon">🤖</div>
        <h3>AI 智能生成</h3>
        <p>输入模糊需求，AI 自动生成结构化行程，含景点、时间、费用、经纬度</p>
      </div>
      <div class="feature-card card">
        <div class="feature-icon">🗺️</div>
        <h3>地图可视化</h3>
        <p>所有景点标注在 Leaflet 地图上，按天切换查看，点击弹窗获取详情</p>
      </div>
      <div class="feature-card card">
        <div class="feature-icon">💰</div>
        <h3>预算追踪</h3>
        <p>预估 vs 实际花费对比，按天/按时段汇总，帮你掌控每一笔开销</p>
      </div>
      <div class="feature-card card">
        <div class="feature-icon">👥</div>
        <h3>协同编辑</h3>
        <p>邀请好友一起规划，支持多人同时编辑行程，让旅行准备更高效</p>
      </div>
    </section>

    <footer class="landing-footer">
      <p>AI 智能旅游规划专家 &copy; 2026</p>
    </footer>
  </div>
</template>

<style scoped>
.landing {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.landing-header {
  padding: 16px 0;
  border-bottom: 1px solid var(--gray-200);
  background: white;
}

.landing-header .container {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.logo {
  font-size: 22px;
  font-weight: 700;
  color: var(--primary);
}

.landing-header nav {
  display: flex;
  gap: 12px;
}

.hero {
  text-align: center;
  padding: 100px 20px 80px;
  background: linear-gradient(135deg, var(--primary-light) 0%, #e0e7ff 100%);
}

.hero h1 {
  font-size: 42px;
  font-weight: 800;
  color: var(--gray-900);
  margin-bottom: 16px;
}

.hero-subtitle {
  font-size: 18px;
  color: var(--gray-600);
  margin-bottom: 32px;
  line-height: 1.8;
}

.btn-lg {
  padding: 14px 32px;
  font-size: 16px;
}

.features {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 24px;
  padding: 80px 20px;
}

.feature-card {
  text-align: center;
  padding: 32px 20px;
}

.feature-icon {
  font-size: 40px;
  margin-bottom: 16px;
}

.feature-card h3 {
  margin-bottom: 12px;
  font-size: 18px;
}

.feature-card p {
  color: var(--gray-500);
  font-size: 14px;
  line-height: 1.7;
}

.landing-footer {
  margin-top: auto;
  text-align: center;
  padding: 24px;
  color: var(--gray-400);
  font-size: 14px;
  border-top: 1px solid var(--gray-200);
}
</style>
