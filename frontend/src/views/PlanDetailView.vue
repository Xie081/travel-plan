<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { usePlanStore } from '../stores/plans'
import { plansAPI } from '../api'

import ItineraryTab from '../components/ItineraryTab.vue'
import MapTab from '../components/MapTab.vue'
import BudgetTab from '../components/BudgetTab.vue'
import CollaboratorsTab from '../components/CollaboratorsTab.vue'

const route = useRoute()
const router = useRouter()
const planStore = usePlanStore()

const activeTab = ref('itinerary')
const loading = ref(true)
const budgetData = ref<any>(null)

const tabs = [
  { key: 'itinerary', label: '🗓️ 行程' },
  { key: 'map', label: '🗺️ 地图' },
  { key: 'budget', label: '💰 预算' },
  { key: 'collaborators', label: '👥 协同' },
]

onMounted(async () => {
  try {
    const id = Number(route.params.id)
    await planStore.fetchPlan(id)
  } catch (e) {
    router.push('/app')
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <div class="plan-detail" v-if="!loading && planStore.currentPlan">
    <div class="plan-header">
      <div class="plan-header-info">
        <h1>{{ planStore.currentPlan.title || planStore.currentPlan.destination }}</h1>
        <div class="plan-meta">
          <span>📍 {{ planStore.currentPlan.destination }}</span>
          <span>📅 {{ planStore.currentPlan.days }} 天</span>
          <span v-if="planStore.currentPlan.budget">💰 ¥{{ planStore.currentPlan.budget }}</span>
          <span>👤 {{ planStore.currentPlan.ownerName }}</span>
        </div>
        <p v-if="planStore.currentPlan.rawInput" class="plan-raw-input">
          原始需求：{{ planStore.currentPlan.rawInput }}
        </p>
      </div>
      <button class="btn btn-secondary btn-sm" @click="router.push('/app')">← 返回列表</button>
    </div>

    <div class="tabs">
      <button
        v-for="tab in tabs"
        :key="tab.key"
        :class="['tab', { active: activeTab === tab.key }]"
        @click="activeTab = tab.key"
      >
        {{ tab.label }}
      </button>
    </div>

    <div class="tab-content">
      <ItineraryTab v-if="activeTab === 'itinerary'" />
      <MapTab v-if="activeTab === 'map'" />
      <BudgetTab v-if="activeTab === 'budget'" />
      <CollaboratorsTab v-if="activeTab === 'collaborators'" />
    </div>
  </div>

  <div v-else-if="loading" class="loading-state">
    <div class="loading-spinner-lg"></div>
    <p>加载中...</p>
  </div>
</template>

<style scoped>
.plan-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 20px;
}

.plan-header-info h1 {
  font-size: 24px;
  font-weight: 700;
  margin-bottom: 8px;
}

.plan-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  font-size: 14px;
  color: var(--gray-500);
  margin-bottom: 8px;
}

.plan-raw-input {
  font-size: 14px;
  color: var(--gray-400);
  font-style: italic;
  background: var(--gray-50);
  padding: 8px 12px;
  border-radius: var(--radius);
}

.tab-content {
  min-height: 400px;
}

.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px;
  color: var(--gray-500);
}

.loading-spinner-lg {
  display: inline-block;
  width: 40px;
  height: 40px;
  border: 3px solid var(--gray-200);
  border-top-color: var(--primary);
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
  margin-bottom: 16px;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}
</style>
