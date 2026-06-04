<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { usePlanStore } from '../stores/plans'

const router = useRouter()
const planStore = usePlanStore()
const userInput = ref('')
const loading = ref(false)
const error = ref('')

const examples = [
  '我想去成都玩四天，预算 4000，喜欢美食和历史文化',
  '大理三天，预算 3000，喜欢安静不喜欢爬山',
  '带父母去北京五天，预算 8000，节奏不要太快',
  '上海迪士尼亲子游三天，预算 5000',
]

function fillExample(text: string) {
  userInput.value = text
}

async function handleGenerate() {
  if (!userInput.value.trim()) return
  error.value = ''
  loading.value = true
  try {
    const plan = await planStore.generatePlan(userInput.value.trim())
    router.push(`/app/plans/${plan.id}`)
  } catch (e: any) {
    error.value = e.response?.data?.message || 'AI 生成失败，请稍后重试'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="generator">
    <div class="generator-card card">
      <h1>🧠 AI 智能生成行程</h1>
      <p class="generator-desc">
        用自然语言描述你的旅行需求，AI 将自动生成完整的结构化行程。
      </p>

      <div class="examples">
        <span class="example-label">试试输入：</span>
        <button
          v-for="(ex, i) in examples"
          :key="i"
          class="example-chip"
          @click="fillExample(ex)"
        >
          {{ ex }}
        </button>
      </div>

      <div v-if="error" class="error-message">{{ error }}</div>

      <div class="form-group">
        <label>你的旅行需求</label>
        <textarea
          v-model="userInput"
          class="form-input"
          placeholder="例如：想去成都玩四天，预算 4000，喜欢美食和历史文化..."
          rows="5"
        ></textarea>
      </div>

      <button
        class="btn btn-primary generate-btn"
        :disabled="loading || !userInput.trim()"
        @click="handleGenerate"
      >
        <span v-if="loading" class="loading-spinner"></span>
        <template v-else>🤖 AI 生成行程</template>
        <template v-if="loading"> AI 思考中...</template>
      </button>
    </div>

    <!-- Loading overlay when generating -->
    <div v-if="loading" class="loading-overlay">
      <div class="loading-content card">
        <div class="loading-spinner-lg"></div>
        <h3>AI 正在生成你的专属行程...</h3>
        <p>正在分析需求、规划路线、估算费用</p>
      </div>
    </div>
  </div>
</template>

<style scoped>
.generator {
  max-width: 720px;
  margin: 0 auto;
  position: relative;
}

.generator-card {
  padding: 40px;
}

.generator-card h1 {
  font-size: 24px;
  margin-bottom: 8px;
}

.generator-desc {
  color: var(--gray-500);
  margin-bottom: 24px;
}

.examples {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
  margin-bottom: 24px;
  padding: 16px;
  background: var(--gray-50);
  border-radius: var(--radius);
}

.example-label {
  font-size: 13px;
  color: var(--gray-500);
  white-space: nowrap;
}

.example-chip {
  padding: 6px 12px;
  background: white;
  border: 1px solid var(--gray-200);
  border-radius: 20px;
  font-size: 13px;
  color: var(--gray-600);
  cursor: pointer;
  transition: all 0.2s;
}

.example-chip:hover {
  border-color: var(--primary);
  color: var(--primary);
  background: var(--primary-light);
}

.error-message {
  background: #fef2f2;
  color: var(--danger);
  padding: 10px 14px;
  border-radius: var(--radius);
  font-size: 14px;
  margin-bottom: 16px;
}

.generate-btn {
  padding: 14px 28px;
  font-size: 16px;
  width: 100%;
  justify-content: center;
}

.loading-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.loading-content {
  text-align: center;
  padding: 48px;
}

.loading-spinner-lg {
  display: inline-block;
  width: 48px;
  height: 48px;
  border: 3px solid var(--gray-200);
  border-top-color: var(--primary);
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
  margin-bottom: 20px;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.loading-content h3 {
  font-size: 18px;
  margin-bottom: 8px;
}

.loading-content p {
  color: var(--gray-500);
  font-size: 14px;
}
</style>
