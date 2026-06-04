<script setup lang="ts">
import { ref, computed } from 'vue'
import { usePlanStore } from '../stores/plans'

const planStore = usePlanStore()
const plan = computed(() => planStore.currentPlan!)

// New item form state
const showAddForm = ref(false)
const addDayId = ref<number | null>(null)
const newItem = ref({
  timeSlot: '',
  activity: '',
  locationName: '',
  notes: '',
  estimatedCost: 0,
})

// Edit state
const editingItemId = ref<number | null>(null)
const editForm = ref({
  timeSlot: '',
  activity: '',
  locationName: '',
  notes: '',
  estimatedCost: 0,
  actualCost: 0,
})

function openAddForm(dayId: number) {
  addDayId.value = dayId
  newItem.value = { timeSlot: '', activity: '', locationName: '', notes: '', estimatedCost: 0 }
  showAddForm.value = true
}

async function submitAdd() {
  if (!plan.value) return
  await planStore.addItem(plan.value.id, addDayId.value!, {
    timeSlot: newItem.value.timeSlot,
    activity: newItem.value.activity,
    locationName: newItem.value.locationName || undefined,
    notes: newItem.value.notes || undefined,
    estimatedCost: newItem.value.estimatedCost || undefined,
  })
  showAddForm.value = false
}

function startEdit(item: any) {
  editingItemId.value = item.id
  editForm.value = {
    timeSlot: item.timeSlot || '',
    activity: item.activity,
    locationName: item.locationName || '',
    notes: item.notes || '',
    estimatedCost: item.estimatedCost || 0,
    actualCost: item.actualCost || 0,
  }
}

async function submitEdit(dayId: number, itemId: number) {
  if (!plan.value) return
  await planStore.updateItem(plan.value.id, dayId, itemId, {
    timeSlot: editForm.value.timeSlot || undefined,
    activity: editForm.value.activity || undefined,
    locationName: editForm.value.locationName || undefined,
    notes: editForm.value.notes || undefined,
    estimatedCost: editForm.value.estimatedCost || undefined,
    actualCost: editForm.value.actualCost || undefined,
  })
  editingItemId.value = null
}

async function removeItem(dayId: number, itemId: number) {
  if (!plan.value || !confirm('确认删除此活动？')) return
  await planStore.deleteItem(plan.value.id, dayId, itemId)
}

function cancelEdit() {
  editingItemId.value = null
}
</script>

<template>
  <div class="itinerary" v-if="plan">
    <div v-for="day in plan.schedule" :key="day.id" class="day-section card">
      <div class="day-header">
        <div class="day-title">
          <span class="badge badge-info">第 {{ day.dayNumber }} 天</span>
          <h3 v-if="day.theme">{{ day.theme }}</h3>
        </div>
        <button class="btn btn-secondary btn-sm" @click="openAddForm(day.id)">+ 添加活动</button>
      </div>

      <!-- Items -->
      <div v-for="item in day.items" :key="item.id" class="item-card">
        <template v-if="editingItemId === item.id">
          <div class="edit-form">
            <div class="form-row">
              <div class="form-group">
                <label>时段</label>
                <select v-model="editForm.timeSlot" class="form-input">
                  <option value="">选择时段</option>
                  <option value="上午">上午</option>
                  <option value="下午">下午</option>
                  <option value="晚上">晚上</option>
                </select>
              </div>
              <div class="form-group">
                <label>活动名称</label>
                <input v-model="editForm.activity" class="form-input" />
              </div>
            </div>
            <div class="form-row">
              <div class="form-group">
                <label>地点</label>
                <input v-model="editForm.locationName" class="form-input" />
              </div>
              <div class="form-group">
                <label>预估费用 (¥)</label>
                <input v-model.number="editForm.estimatedCost" type="number" class="form-input" />
              </div>
              <div class="form-group">
                <label>实际花费 (¥)</label>
                <input v-model.number="editForm.actualCost" type="number" class="form-input" />
              </div>
            </div>
            <div class="form-group">
              <label>备注</label>
              <input v-model="editForm.notes" class="form-input" />
            </div>
            <div class="edit-actions">
              <button class="btn btn-primary btn-sm" @click="submitEdit(day.id, item.id)">保存</button>
              <button class="btn btn-secondary btn-sm" @click="cancelEdit">取消</button>
            </div>
          </div>
        </template>

        <template v-else>
          <div class="item-content" @dblclick="startEdit(item)">
            <div class="item-header">
              <span class="item-time" v-if="item.timeSlot">{{ item.timeSlot }}</span>
              <span class="item-activity">{{ item.activity }}</span>
              <span v-if="item.estimatedCost" class="item-cost">¥{{ item.estimatedCost }}</span>
              <span v-if="item.actualCost" class="item-cost actual">实付¥{{ item.actualCost }}</span>
            </div>
            <div class="item-details" v-if="item.locationName || item.notes">
              <span v-if="item.locationName" class="item-location">📍 {{ item.locationName }}</span>
              <span v-if="item.notes" class="item-notes">💡 {{ item.notes }}</span>
            </div>
          </div>
          <div class="item-actions">
            <button class="btn btn-secondary btn-sm" @click="startEdit(item)">编辑</button>
            <button class="btn btn-danger btn-sm" @click="removeItem(day.id, item.id)">删除</button>
          </div>
        </template>
      </div>

      <div v-if="day.items.length === 0" class="empty-items">
        暂无活动，点击上方按钮添加
      </div>

      <!-- Add form inline -->
      <div v-if="showAddForm && addDayId === day.id" class="add-form">
        <div class="form-row">
          <div class="form-group">
            <label>时段</label>
            <select v-model="newItem.timeSlot" class="form-input">
              <option value="">选择时段</option>
              <option value="上午">上午</option>
              <option value="下午">下午</option>
              <option value="晚上">晚上</option>
            </select>
          </div>
          <div class="form-group">
            <label>活动名称 *</label>
            <input v-model="newItem.activity" class="form-input" placeholder="如：参观博物馆" />
          </div>
        </div>
        <div class="form-row">
          <div class="form-group">
            <label>地点</label>
            <input v-model="newItem.locationName" class="form-input" placeholder="地点名称" />
          </div>
          <div class="form-group">
            <label>预估费用 (¥)</label>
            <input v-model.number="newItem.estimatedCost" type="number" class="form-input" />
          </div>
        </div>
        <div class="form-group">
          <label>备注</label>
          <input v-model="newItem.notes" class="form-input" placeholder="建议提示" />
        </div>
        <div class="edit-actions">
          <button class="btn btn-primary btn-sm" @click="submitAdd" :disabled="!newItem.activity">添加</button>
          <button class="btn btn-secondary btn-sm" @click="showAddForm = false">取消</button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.day-section {
  margin-bottom: 20px;
  padding: 20px;
}

.day-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.day-title {
  display: flex;
  align-items: center;
  gap: 12px;
}

.day-title h3 {
  font-size: 16px;
  font-weight: 600;
}

.item-card {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 12px 16px;
  margin-bottom: 8px;
  background: var(--gray-50);
  border-radius: var(--radius);
  border-left: 3px solid var(--primary);
  transition: background 0.2s;
}

.item-card:hover {
  background: var(--gray-100);
}

.item-content {
  flex: 1;
  cursor: pointer;
}

.item-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 4px;
}

.item-time {
  font-size: 12px;
  color: white;
  background: var(--primary);
  padding: 2px 8px;
  border-radius: 12px;
  white-space: nowrap;
}

.item-activity {
  font-weight: 500;
  font-size: 15px;
  flex: 1;
}

.item-cost {
  font-size: 13px;
  color: var(--gray-500);
  white-space: nowrap;
}

.item-cost.actual {
  color: var(--success);
  font-weight: 500;
}

.item-details {
  display: flex;
  gap: 16px;
  font-size: 13px;
  color: var(--gray-400);
  margin-left: 4px;
}

.item-actions {
  display: flex;
  gap: 4px;
  opacity: 0;
  transition: opacity 0.2s;
}

.item-card:hover .item-actions {
  opacity: 1;
}

.empty-items {
  text-align: center;
  padding: 20px;
  color: var(--gray-400);
  font-size: 14px;
}

.edit-form,
.add-form {
  padding: 16px;
  background: white;
  border: 1px solid var(--gray-200);
  border-radius: var(--radius);
  margin: 8px 0;
}

.form-row {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 12px;
}

.edit-actions {
  display: flex;
  gap: 8px;
  margin-top: 12px;
}
</style>
