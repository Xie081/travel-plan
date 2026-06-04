<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { usePlanStore } from '../stores/plans'
import L from 'leaflet'

const planStore = usePlanStore()
const plan = computed(() => planStore.currentPlan!)
const mapContainer = ref<HTMLDivElement>()
const selectedDay = ref<number>(0) // 0 = all days

let map: L.Map | null = null
let markers: L.Marker[] = []

const allItems = computed(() => {
  if (!plan.value) return []
  const items: any[] = []
  for (const day of plan.value.schedule) {
    for (const item of day.items) {
      if (item.latitude && item.longitude) {
        items.push({ ...item, dayNumber: day.dayNumber, theme: day.theme })
      }
    }
  }
  return items
})

const displayedItems = computed(() => {
  if (selectedDay.value === 0) return allItems.value
  return allItems.value.filter(i => i.dayNumber === selectedDay.value)
})

const dayNumbers = computed(() => {
  if (!plan.value) return []
  return plan.value.schedule.map(d => d.dayNumber)
})

function initMap() {
  if (!mapContainer.value) return

  map = L.map(mapContainer.value, {
    zoomControl: true,
    attributionControl: false,
  }).setView([35, 110], 4)

  L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
    maxZoom: 19,
  }).addTo(map)

  updateMarkers()
}

function updateMarkers() {
  if (!map) return
  markers.forEach(m => map?.removeLayer(m))
  markers = []

  const bounds: [number, number][] = []

  displayedItems.value.forEach((item) => {
    const icon = L.divIcon({
      html: `<div style="background:#4f46e5;color:white;padding:4px 8px;border-radius:20px;font-size:12px;white-space:nowrap;box-shadow:0 2px 4px rgba(0,0,0,0.3);">${item.timeSlot || '📍'}</div>`,
      className: '',
      iconSize: [0, 0],
      iconAnchor: [0, 0],
    })

    const marker = L.marker([item.latitude, item.longitude], { icon })
      .addTo(map!)
      .bindPopup(`
        <div style="min-width:200px;">
          <strong style="font-size:14px;">${item.activity}</strong>
          <p style="margin:4px 0;color:#666;">📍 ${item.locationName || ''}</p>
          ${item.notes ? `<p style="margin:4px 0;color:#666;">💡 ${item.notes}</p>` : ''}
          <p style="margin:4px 0;">
            <span style="background:#eef2ff;padding:2px 8px;border-radius:12px;font-size:12px;color:#4f46e5;">
              第${item.dayNumber}天 ${item.theme ? '· ' + item.theme : ''}
            </span>
          </p>
          ${item.estimatedCost ? `<p style="margin:4px 0;color:#666;">💰 ¥${item.estimatedCost}</p>` : ''}
        </div>
      `)

    markers.push(marker)
    bounds.push([item.latitude, item.longitude])
  })

  if (bounds.length > 0) {
    map.fitBounds(bounds, { padding: [50, 50] })
  }
}

watch(selectedDay, () => {
  updateMarkers()
})

onMounted(() => {
  setTimeout(initMap, 100)
})

onUnmounted(() => {
  if (map) {
    map.remove()
    map = null
  }
})
</script>

<template>
  <div class="map-tab" v-if="plan">
    <div class="map-controls">
      <div class="day-filter">
        <button
          :class="['btn', 'btn-sm', selectedDay === 0 ? 'btn-primary' : 'btn-secondary']"
          @click="selectedDay = 0"
        >
          全部
        </button>
        <button
          v-for="day in dayNumbers"
          :key="day"
          :class="['btn', 'btn-sm', selectedDay === day ? 'btn-primary' : 'btn-secondary']"
          @click="selectedDay = day"
        >
          第{{ day }}天
        </button>
      </div>
      <span class="marker-count">{{ displayedItems.length }} 个景点</span>
    </div>
    <div ref="mapContainer" class="map-container"></div>
  </div>
</template>

<style scoped>
.map-controls {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.day-filter {
  display: flex;
  gap: 6px;
}

.marker-count {
  font-size: 14px;
  color: var(--gray-500);
}

.map-container {
  height: 500px;
  border-radius: var(--radius);
  overflow: hidden;
  border: 1px solid var(--gray-200);
  z-index: 1;
}
</style>
