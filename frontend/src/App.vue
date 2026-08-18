<template>
  <div class="app-layout">
    <!-- Sembunyikan Sidebar navigasi jika user sedang berada di halaman Login -->
    <nav class="sidebar" v-if="!isLoginPage">
      <div class="brand">
        <h2>SyncroBase</h2>
      </div>
      <ul class="nav-links">
        <li><router-link to="/dashboard">Dasbor Inventaris</router-link></li>
        <li><router-link to="/reports">Pusat Penjualan</router-link></li>
        <li><router-link to="/settings">Pengaturan Sistem</router-link></li>
        <!-- Tombol Log Out -->
        <li><a href="#" @click.prevent="logout" class="logout-link">Keluar (Log Out)</a></li>
      </ul>
    </nav>
    <main :class="['main-content', { 'login-mode': isLoginPage }]">
      <router-view></router-view>
    </main>
  </div>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { globalStore } from './store.js'

const route = useRoute()
const router = useRouter()

// Memeriksa apakah rute saat ini adalah halaman login
const isLoginPage = computed(() => {
  return route.path === '/login'
})

// Mensimulasikan pengecekan Role JWT dari sessionStorage
const isAdmin = computed(() => {
  const role = sessionStorage.getItem('userRole')
  return role === 'ROLE_SUPER_ADMIN'
})

// Fungsi Log Out Manual
const logout = () => {
  sessionStorage.removeItem('jwtToken')
  sessionStorage.removeItem('userRole')
  router.push('/login')
}

onMounted(() => {
  // Pre-fetch data if user is already logged in (has token)
  if (sessionStorage.getItem('jwtToken')) {
    globalStore.fetchProducts()
    globalStore.fetchSales()
  }
})
</script>

<style>
/* Global Modern Styling */
:root {
  --primary: #6366f1;
  --primary-glow: rgba(99, 102, 241, 0.4);
  --secondary: #ec4899;
  --bg-gradient: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
  --sidebar-bg: #0f172a;
  --sidebar-hover: #1e293b;
  --text-dark: #1e293b;
  --text-light: #f8fafc;
  --text-muted: #94a3b8;
  --font-main: 'Outfit', -apple-system, BlinkMacSystemFont, sans-serif;
}

body {
  margin: 0;
  padding: 0;
  font-family: var(--font-main);
  background: var(--bg-gradient);
  color: var(--text-dark);
  -webkit-font-smoothing: antialiased;
}

.app-layout {
  display: flex;
  min-height: 100vh;
}

/* Sidebar Modernization */
.sidebar {
  width: 260px;
  background-color: var(--sidebar-bg);
  color: var(--text-light);
  display: flex;
  flex-direction: column;
  box-shadow: 4px 0 15px rgba(0, 0, 0, 0.1);
  z-index: 10;
}

.brand {
  padding: 2rem 1.5rem;
  background-color: rgba(0,0,0,0.2);
  border-bottom: 1px solid rgba(255,255,255,0.05);
}

.brand h2 {
  margin: 0;
  background: linear-gradient(to right, #818cf8, #c084fc);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  font-size: 1.6rem;
  font-weight: 800;
  letter-spacing: -0.5px;
}

.nav-links {
  list-style: none;
  padding: 1rem 0;
  margin: 0;
  flex: 1;
}

.nav-links li {
  margin: 0.25rem 1rem;
}

.nav-links a {
  display: flex;
  align-items: center;
  padding: 0.85rem 1.25rem;
  color: var(--text-muted);
  text-decoration: none;
  border-radius: 12px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.nav-links a:hover {
  background-color: var(--sidebar-hover);
  color: white;
  transform: translateX(4px);
}

.nav-links a.router-link-active {
  background: linear-gradient(135deg, rgba(99,102,241,0.1) 0%, rgba(236,72,153,0.1) 100%);
  color: white;
  border-left: 4px solid var(--primary);
  box-shadow: inset 0 0 20px rgba(99,102,241,0.05);
}

.logout-link {
  margin-top: auto;
  color: #ef4444 !important;
}

.logout-link:hover {
  background-color: rgba(239, 68, 68, 0.1) !important;
  color: #f87171 !important;
  transform: translateX(4px);
}

/* Main Content Area */
.main-content {
  flex: 1;
  padding: 2rem 3rem;
  overflow-y: auto;
  height: 100vh;
  box-sizing: border-box;
}

.main-content.login-mode {
  padding: 0;
}

/* Custom Scrollbar */
::-webkit-scrollbar {
  width: 8px;
  height: 8px;
}
::-webkit-scrollbar-track {
  background: transparent; 
}
::-webkit-scrollbar-thumb {
  background: #cbd5e1; 
  border-radius: 4px;
}
::-webkit-scrollbar-thumb:hover {
  background: #94a3b8; 
}
</style>
