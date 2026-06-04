<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { usePlanStore } from '../stores/plans'
import { plansAPI } from '../api'

const planStore = usePlanStore()
const plan = computed(() => planStore.currentPlan!)
const budget = ref<any>(null)
const loading = ref(true)

onMounted(async () => {
  if (plan.value) {
    try {
      const res = await plansAPI.getBudget(plan.value.id)
      budget.value = res.data
    } catch (e) {
      console.error('Failed to load budget', e)
    } finally {
      loading.value = false
    }
  }
})

function progressPercent(estimated: number, actual: number) {
  if (!estimated || !actual) return 0
  return Math.min(100, Math.round((actual / estimated) * 100))
}
</script>

<template>
  <div class="budget-tab" v-if="budget && !loading">
    <!-- Summary -->
    <div class="budget-summary">
      <div class="summary-card card">
        <div class="summary-label">预估总花费</div>
        <div class="summary-value">¥{{ budget.totalEstimated?.toFixed(0) || 0 }}</div>
      </div>
      <div class="summary-card card">
        <div class="summary-label">实际总花费</div>
        <div class="summary-value actual">¥{{ budget.totalActual?.toFixed(0) || 0 }}</div>
      </div>
      <div class="summary-card card">
        <div class="summary-label">预算限额</div>
        <div class="summary-value limit">¥{{ plan?.budget?.toFixed(0) || 0 }}</div>
      </div>
    </div>

    <!-- By day -->
    <div class="card" style="margin-top: 20px;">
      <h3>每日费用明细</h3>

      <div v-for="(dayBudget, dayNum) in budget.byDay" :key="dayNum" class="day-budget-row">
        <div class="day-budget-header">
          <span class="badge badge-info">第{{ dayNum }}天</span>
          <span class="day-theme">{{ dayBudget.theme }}</span>
          <span class="day-total">¥{{ dayBudget.estimated?.toFixed(0) || 0 }}</span>
        </div>
        <div class="progress-bar">
          <div
            class="progress-fill estimated"
            :style="{ width: dayBudget.estimated ? '100%' : '0%' }"
          ></div>
        </div>
        <div v-if="dayBudget.actual" class="progress-bar actual-bar">
          <div
            class="progress-fill actual"
            :style="{ width: progressPercent(dayBudget.estimated, dayBudget.actual) + '%' }"
          ></div>
          <span class="progress-label">实付 ¥{{ dayBudget.actual?.toFixed(0) || 0 }}</span>
        </div>
      </div>
    </div>

    <!-- By category -->
    <div class="card" style="margin-top: 20px;">
      <h3>按时段分类</h3>
      <div class="category-grid">
        <div v-for="cat in budget.byCategory" :key="cat.category" class="category-item">
          <div class="category-name">{{ cat.category }}</div>
          <div class="category-amounts">
            <span>预估: ¥{{ cat.estimated?.toFixed(0) || 0 }}</span>
            <span v-if="cat.actual" class="actual">实际: ¥{{ cat.actual?.toFixed(0) || 0 }}</span>
          </div>
        </div>
      </div>
    </div>
  </div>

  <div v-else-if="loading" class="loading-state">
    <div class="loading-spinner"></div>
    <p>加载预算数据...</p>
  </div>
</template>

<style scoped>
.budget-summary {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

.summary-card {
  text-align: center;
  padding: 24px;
}

.summary-label {
  font-size: 14px;
  color: var(--gray-500);
  margin-bottom: 8px;
}

.summary-value {
  font-size: 28px;
  font-weight: 700;
  color: var(--gray-800);
}

.summary-value.actual {
  color: var(--success);
}

.summary-value.limit {
  color: var(--warning);
}

h3 {
  font-size: 16px;
  margin-bottom: 20px;
}

.day-budget-row {
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--gray-100);
}

.day-budget-row:last-child {
  border-bottom: none;
  margin-bottom: 0;
  padding-bottom: 0;
}

.day-budget-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.day-theme {
  flex: 1;
  font-size: 14px;
  color: var(--gray-600);
}

.day-total {
  font-weight: 600;
  font-size: 14px;
  color: var(--gray-700);
}

.progress-bar {
  height: 8px;
  background: var(--gray-100);
  border-radius: 4px;
  overflow: hidden;
  margin-bottom: 4px;
  position: relative;
}

.progress-fill.estimated {
  background: var(--primary);
  height: 100%;
  border-radius: 4px;
  transition: width 0.5s;
}

.actual-bar {
  height: 6px;
  background: var(--gray-100);
}

.progress-fill.actual {
  background: var(--success);
  height: 100%;
  border-radius: 4px;
  transition: width 0.5s;
}

.progress-label {
  font-size: 12px;
  color: var(--gray-400);
  position: absolute;
  right: 0;
  top: -16px;
}

.category-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 12px;
}

.category-item {
  padding: 16px;
  background: var(--gray-50);
  border-radius: var(--radius);
}

.category-name {
  font-weight: 600;
  font-size: 14px;
  margin-bottom: 8px;
  color: var(--gray-700);
}

.category-amounts {
  display: flex;
  flex-direction: column;
  gap: 4px;
  font-size: 13px;
  color: var(--gray-500);
}

.category-amounts .actual {
  color: var(--success);
}

.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  padding: 60px;
  color: var(--gray-500);
}
</style>
