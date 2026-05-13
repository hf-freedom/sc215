import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000
})

export const roomApi = {
  getAll: () => api.get('/rooms'),
  getById: (id) => api.get(`/rooms/${id}`),
  create: (data) => api.post('/rooms', data),
  update: (id, data) => api.put(`/rooms/${id}`, data),
  updateStatus: (id, status) => api.put(`/rooms/${id}/status?status=${status}`),
  delete: (id) => api.delete(`/rooms/${id}`)
}

export const roomTypeApi = {
  getAll: () => api.get('/room-types'),
  getById: (id) => api.get(`/room-types/${id}`),
  create: (data) => api.post('/room-types', data),
  update: (id, data) => api.put(`/room-types/${id}`, data),
  delete: (id) => api.delete(`/room-types/${id}`)
}

export const bookingApi = {
  getAll: () => api.get('/bookings'),
  getById: (id) => api.get(`/bookings/${id}`),
  lock: (data) => api.post('/bookings/lock', data),
  pay: (id, amount) => api.post(`/bookings/${id}/pay`, { amount }),
  checkIn: (id) => api.post(`/bookings/${id}/checkin`),
  checkOut: (id) => api.post(`/bookings/${id}/checkout`),
  cancel: (id, reason) => api.post(`/bookings/${id}/cancel`, { reason })
}

export const userApi = {
  getAll: () => api.get('/users'),
  getById: (id) => api.get(`/users/${id}`),
  create: (data) => api.post('/users', data),
  update: (id, data) => api.put(`/users/${id}`, data),
  delete: (id) => api.delete(`/users/${id}`)
}

export const cleaningApi = {
  getRooms: () => api.get('/cleaning/rooms'),
  markCleaned: (id) => api.post(`/cleaning/rooms/${id}/clean`)
}

export const statisticsApi = {
  get: () => api.get('/statistics')
}

export const priceRuleApi = {
  get: () => api.get('/price-rules'),
  update: (data) => api.put('/price-rules', data),
  reset: () => api.post('/price-rules/reset')
}

export default api
