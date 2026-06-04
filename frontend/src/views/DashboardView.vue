<script setup lang="ts">
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { usePlanStore } from '../stores/plans'

const router = useRouter()
const planStore = usePlanStore()

onMounted(() => {
  planStore.fetchPlans()
})

function formatDate(dateStr: string) {
  return new Date(dateStr).toLocaleDateString('zh-CN', {
    year: 'numeric', month: 'short', day: 'numeric'
  })
}
</script>

<template>
  <div class="dashboard">
    <div class="dashboard-header">
      <h1>我的行程计划</h1>
      <router-link to="/app/plans/new" class="btn btn-primary">+ 新建规划</router-link>
    </div>

    <div v-if="planStore.plans.length === 0" class="empty-state">
      <div style="font-size: 48px; margin-bottom: 16px;">🗺️</div>
      <h3>还没有行程计划</h3>
      <p>点击上方按钮，用 AI 快速生成你的第一个旅行计划</p>
      <router-link to="/app/plans/new" class="btn btn-primary" style="margin-top: 20px;">
        开始规划
      </router-link>
    </div>

    <div v-else class="plan-grid">
      <div
        v-for="plan in planStore.plans"
        :key="plan.id"
        class="plan-card card"
        @click="router.push(`/app/plans/${plan.id}`)"
      >
        <div class="plan-card-header">
          <h3>{{ plan.title || plan.destination }}</h3>
          <span :class="['badge', plan.status === 'COMPLETED' ? 'badge-success' : 'badge-warning']">
            {{ plan.status === 'COMPLETED' ? '已完成' : '草稿' }}
          </span>
        </div>
        <div class="plan-card-body">
          <div class="plan-info">
            <span>📍 {{ plan.destination }}</span>
            <span>📅 {{ plan.days }} 天</span>
            <span v-if="plan.budget">💰 ¥{{ plan.budget }}</span>
          </div>
          <div class="plan-date">{{ formatDate(plan.createdAt) }}</div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.dashboard-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
}

.dashboard-header h1 {
  font-size: 24px;
  font-weight: 700;
}

.plan-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 16px;
}

.plan-card {
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
}

.plan-card:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}

.plan-card-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 12px;
}

.plan-card-header h3 {
  font-size: 16px;
  font-weight: 600;
  flex: 1;
  margin-right: 12px;
}

.plan-card-body .plan-info {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  font-size: 14px;
  color: var(--gray-500);
  margin-bottom: 8px;
}

.plan-date {
  font-size: 13px;
  color: var(--gray-400);
}
</style>
