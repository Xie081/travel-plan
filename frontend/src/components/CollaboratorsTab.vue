<script setup lang="ts">
import { ref } from 'vue'
import { usePlanStore } from '../stores/plans'
import { useAuthStore } from '../stores/auth'

const planStore = usePlanStore()
const authStore = useAuthStore()
const plan = planStore.currentPlan!

const inviteUsername = ref('')
const inviting = ref(false)
const inviteError = ref('')

const isOwner = plan.ownerName === authStore.username

async function handleInvite() {
  if (!inviteUsername.value.trim()) return
  inviteError.value = ''
  inviting.value = true
  try {
    await planStore.inviteCollaborator(plan.id, inviteUsername.value.trim())
    inviteUsername.value = ''
  } catch (e: any) {
    inviteError.value = e.response?.data?.message || '邀请失败'
  } finally {
    inviting.value = false
  }
}

async function handleRemove(userId: number) {
  if (!confirm('确认移除此协作者？')) return
  await planStore.removeCollaborator(plan.id, userId)
}

function roleLabel(role: string) {
  return role === 'EDITOR' ? '编辑者' : '查看者'
}
</script>

<template>
  <div class="collab-tab">
    <div class="card">
      <div class="collab-header">
        <h3>协作者列表</h3>
        <span class="collab-count">{{ plan.collaborators.length }} 人</span>
      </div>

      <div class="collab-list">
        <div class="collab-item owner">
          <div class="collab-avatar">{{ plan.ownerName.charAt(0).toUpperCase() }}</div>
          <div class="collab-info">
            <span class="collab-name">{{ plan.ownerName }}</span>
            <span class="collab-role badge badge-info">创建者</span>
          </div>
        </div>

        <div v-for="collab in plan.collaborators" :key="collab.userId" class="collab-item">
          <div class="collab-avatar">{{ collab.username.charAt(0).toUpperCase() }}</div>
          <div class="collab-info">
            <span class="collab-name">{{ collab.username }}</span>
            <span class="collab-role badge" :class="collab.role === 'EDITOR' ? 'badge-success' : 'badge-warning'">
              {{ roleLabel(collab.role) }}
            </span>
          </div>
          <button
            v-if="isOwner"
            class="btn btn-danger btn-sm"
            @click="handleRemove(collab.userId)"
          >
            移除
          </button>
        </div>
      </div>

      <div v-if="plan.collaborators.length === 0 && !isOwner" class="empty-state">
        <p>暂无其他协作者</p>
      </div>
    </div>

    <div v-if="isOwner" class="card invite-card">
      <h3>邀请协作者</h3>
      <p class="invite-desc">输入用户名邀请对方加入此行程计划</p>

      <div v-if="inviteError" class="error-message">{{ inviteError }}</div>

      <div class="invite-form">
        <input
          v-model="inviteUsername"
          class="form-input"
          placeholder="输入用户名"
          @keyup.enter="handleInvite"
        />
        <button class="btn btn-primary" :disabled="inviting || !inviteUsername.trim()" @click="handleInvite">
          <span v-if="inviting" class="loading-spinner"></span>
          {{ inviting ? '邀请中...' : '邀请' }}
        </button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.collab-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}

.collab-header h3 {
  font-size: 16px;
}

.collab-count {
  font-size: 14px;
  color: var(--gray-400);
}

.collab-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.collab-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  background: var(--gray-50);
  border-radius: var(--radius);
  transition: background 0.2s;
}

.collab-item:hover {
  background: var(--gray-100);
}

.collab-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: var(--primary);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  font-size: 16px;
}

.collab-item.owner .collab-avatar {
  background: var(--warning);
}

.collab-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.collab-name {
  font-weight: 500;
  font-size: 15px;
}

.collab-role {
  align-self: flex-start;
}

.invite-card {
  margin-top: 20px;
}

.invite-card h3 {
  font-size: 16px;
  margin-bottom: 4px;
}

.invite-desc {
  font-size: 14px;
  color: var(--gray-500);
  margin-bottom: 16px;
}

.invite-form {
  display: flex;
  gap: 12px;
}

.invite-form .form-input {
  flex: 1;
}

.error-message {
  background: #fef2f2;
  color: var(--danger);
  padding: 10px 14px;
  border-radius: var(--radius);
  font-size: 14px;
  margin-bottom: 12px;
}
</style>
