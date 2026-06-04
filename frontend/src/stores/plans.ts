import { defineStore } from 'pinia'
import { plansAPI, collabAPI } from '../api'
import { ref } from 'vue'

export interface PlanItem {
  id: number
  timeSlot: string
  activity: string
  locationName: string
  latitude: number
  longitude: number
  notes: string
  estimatedCost: number
  actualCost: number
}

export interface PlanDay {
  id: number
  dayNumber: number
  theme: string
  notes: string
  items: PlanItem[]
}

export interface Collaborator {
  userId: number
  username: string
  role: string
}

export interface PlanDetail {
  id: number
  title: string
  destination: string
  days: number
  budget: number
  rawInput: string
  status: string
  ownerName: string
  schedule: PlanDay[]
  collaborators: Collaborator[]
}

export const usePlanStore = defineStore('plans', () => {
  const plans = ref<any[]>([])
  const currentPlan = ref<PlanDetail | null>(null)

  async function fetchPlans() {
    const res = await plansAPI.list()
    plans.value = res.data
  }

  async function fetchPlan(id: number) {
    const res = await plansAPI.get(id)
    currentPlan.value = res.data
  }

  async function generatePlan(userInput: string) {
    const res = await plansAPI.generate(userInput)
    currentPlan.value = res.data
    return res.data
  }

  async function addItem(planId: number, dayId: number, data: any) {
    await plansAPI.addItem(planId, dayId, data)
    await fetchPlan(planId)
  }

  async function updateItem(planId: number, dayId: number, itemId: number, data: any) {
    await plansAPI.updateItem(planId, dayId, itemId, data)
    await fetchPlan(planId)
  }

  async function deleteItem(planId: number, dayId: number, itemId: number) {
    await plansAPI.deleteItem(planId, dayId, itemId)
    await fetchPlan(planId)
  }

  async function inviteCollaborator(planId: number, username: string) {
    await collabAPI.invite(planId, username)
    await fetchPlan(planId)
  }

  async function removeCollaborator(planId: number, userId: number) {
    await collabAPI.remove(planId, userId)
    await fetchPlan(planId)
  }

  return {
    plans,
    currentPlan,
    fetchPlans,
    fetchPlan,
    generatePlan,
    addItem,
    updateItem,
    deleteItem,
    inviteCollaborator,
    removeCollaborator,
  }
})
