import axios from 'axios'

// Vercel 部署：通过 VITE_API_URL 环境变量指定后端地址
// 本地开发：回退到 '/api' 由 Vite proxy 代理到后端
const BASE_URL = import.meta.env.VITE_API_URL || '/api'

const api = axios.create({
  baseURL: BASE_URL,
  headers: { 'Content-Type': 'application/json' },
})

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

api.interceptors.response.use(
  (res) => res,
  (err) => {
    if (err.response?.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('username')
      localStorage.removeItem('userId')
      window.location.href = '/login'
    }
    return Promise.reject(err)
  }
)

export default api

// Auth
export const authAPI = {
  register: (data: { username: string; password: string; email?: string }) =>
    api.post('/auth/register', data),
  login: (data: { username: string; password: string }) =>
    api.post('/auth/login', data),
}

// Plans
export const plansAPI = {
  list: () => api.get('/plans'),
  get: (id: number) => api.get(`/plans/${id}`),
  generate: (userInput: string) => api.post('/plans/generate', { userInput }),
  update: (id: number, data: any) => api.put(`/plans/${id}`, data),
  delete: (id: number) => api.delete(`/plans/${id}`),
  addItem: (planId: number, dayId: number, data: any) =>
    api.post(`/plans/${planId}/days/${dayId}/items`, data),
  updateItem: (planId: number, dayId: number, itemId: number, data: any) =>
    api.put(`/plans/${planId}/days/${dayId}/items/${itemId}`, data),
  deleteItem: (planId: number, dayId: number, itemId: number) =>
    api.delete(`/plans/${planId}/days/${dayId}/items/${itemId}`),
  getBudget: (id: number) => api.get(`/plans/${id}/budget`),
}

// Collaborators
export const collabAPI = {
  list: (planId: number) => api.get(`/plans/${planId}/collaborators`),
  invite: (planId: number, username: string, role?: string) =>
    api.post(`/plans/${planId}/collaborators`, { username, role }),
  remove: (planId: number, userId: number) =>
    api.delete(`/plans/${planId}/collaborators/${userId}`),
}
