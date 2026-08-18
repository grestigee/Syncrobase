import { createRouter, createWebHistory } from 'vue-router'

import Login from '../components/Login.vue'
import StockDashboard from '../components/StockDashboard.vue'
import SalesForm from '../components/SalesForm.vue'
import ProductForm from '../components/ProductForm.vue'
import ReportDashboard from '../components/ReportDashboard.vue'
import SettingsDashboard from '../components/SettingsDashboard.vue'

const routes = [
  { path: '/', redirect: '/dashboard' },
  { path: '/login', component: Login },
  
  // Rute Aplikasi Utama (Membutuhkan Login)
  { path: '/dashboard', component: StockDashboard, meta: { requiresAuth: true } },
  { path: '/reports', component: ReportDashboard, meta: { requiresAuth: true } },
  { path: '/settings', component: SettingsDashboard, meta: { requiresAuth: true } }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// === IMPLEMENTASI NAVIGATION GUARD SECARA AKTIF ===
router.beforeEach((to, from, next) => {
  const token = sessionStorage.getItem('jwtToken')
  const userRole = sessionStorage.getItem('userRole')

  // 1. Jika rute membutuhkan Autentikasi (requiresAuth) namun tidak ada token JWT (belum login)
  if (to.meta.requiresAuth && !token) {
    // Tendang ke halaman login dan sematkan path yang ingin diakses ke query 'redirect'
    next({ path: '/login', query: { redirect: to.fullPath } })
    return
  }

  // 2. Mencegah user yang sudah login untuk membuka form login kembali
  if (to.path === '/login' && token) {
    next('/dashboard')
    return
  }

  // 3. Memeriksa hak otorisasi tingkat Administrator
  if (to.meta.requiresAdmin) {
    if (userRole !== 'ROLE_SUPER_ADMIN') {
      alert('Akses Ditolak: Anda tidak memiliki hak akses tingkat Administrator.')
      next('/dashboard')
    } else {
      next()
    }
  } else {
    // Izinkan akses rute
    next()
  }
})

export default router
