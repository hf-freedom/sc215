import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    redirect: '/rooms'
  },
  {
    path: '/rooms',
    name: 'Rooms',
    component: () => import('../views/Rooms.vue')
  },
  {
    path: '/room-types',
    name: 'RoomTypes',
    component: () => import('../views/RoomTypes.vue')
  },
  {
    path: '/bookings',
    name: 'Bookings',
    component: () => import('../views/Bookings.vue')
  },
  {
    path: '/cleaning',
    name: 'Cleaning',
    component: () => import('../views/Cleaning.vue')
  },
  {
    path: '/statistics',
    name: 'Statistics',
    component: () => import('../views/Statistics.vue')
  },
  {
    path: '/price-rules',
    name: 'PriceRules',
    component: () => import('../views/PriceRules.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
