<template>
  <div class="login-container">
    <div class="login-card">
      <div class="login-header">
        <div class="icon-wrapper gradient-blue">
          <!-- Icon Lock / Security -->
          <svg xmlns="http://www.w3.org/2000/svg" width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <rect x="3" y="11" width="18" height="11" rx="2" ry="2"></rect>
            <path d="M7 11V7a5 5 0 0 1 10 0v4"></path>
          </svg>
        </div>
        <h2>SyncroBase</h2>
        <p>Silakan masuk ke akun inventaris Anda</p>
      </div>
      
      <form @submit.prevent="handleLogin">
        <div class="form-group">
          <label>Username</label>
          <input type="text" v-model="form.username" required placeholder="Masukkan username admin" />
        </div>
        
        <div class="form-group">
          <label>Password</label>
          <input type="password" v-model="form.password" required placeholder="Masukkan sandi rahasia" />
        </div>

        <button type="submit" class="btn-login" :disabled="isLoading">
          {{ isLoading ? 'Memverifikasi...' : 'Masuk Sekarang' }}
        </button>
      </form>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
// Menggunakan instance Axios kustom kita yang sudah diperkuat Interceptor
import apiClient from '../axios' 

const router = useRouter()
const route = useRoute()

const form = reactive({
  username: '',
  password: ''
})

const isLoading = ref(false)

const handleLogin = async () => {
  isLoading.value = true
  try {
    // Panggil Endpoint Spring Boot Security Auth
    const response = await apiClient.post('/auth/login', {
      username: form.username,
      password: form.password
    })

    // 1. Amankan Token ke Penyimpanan Lokal
    const token = response.data.token
    const role = response.data.role 
    sessionStorage.setItem('jwtToken', token)
    sessionStorage.setItem('userRole', role)

    // 2. KRITIS: Logika Redirect Pasca-Login (Token Expiration UX Recovery)
    // Cek apakah di URL terdapat riwayat pemaksaan redirect akibat Token Expired sebelumnya
    const redirectPath = route.query.redirect

    if (redirectPath) {
      // Kasus A: User terputus saat mengisi form stok, kembalikan ke tempat kerjanya tadi!
      router.push(redirectPath)
    } else {
      // Kasus B: Login normal (dari halaman depan), arahkan ke Dasbor Utama
      router.push('/dashboard')
    }

  } catch (error) {
    console.error("Autentikasi Gagal", error)
    alert("Kredensial tidak valid. Silakan periksa kembali Username dan Password Anda.")
  } finally {
    isLoading.value = false
  }
}
</script>

<style scoped>
.login-container { 
  display: flex; 
  justify-content: center; 
  align-items: center; 
  min-height: 100vh; 
  font-family: inherit;
  background: linear-gradient(135deg, #1e293b 0%, #0f172a 100%); 
  position: relative;
  overflow: hidden;
}

/* Aksen cahaya dekoratif di latar belakang */
.login-container::before {
  content: "";
  position: absolute;
  width: 500px;
  height: 500px;
  background: radial-gradient(circle, rgba(99,102,241,0.15) 0%, rgba(0,0,0,0) 70%);
  top: -100px;
  left: -100px;
  border-radius: 50%;
}
.login-container::after {
  content: "";
  position: absolute;
  width: 400px;
  height: 400px;
  background: radial-gradient(circle, rgba(236,72,153,0.15) 0%, rgba(0,0,0,0) 70%);
  bottom: -50px;
  right: -50px;
  border-radius: 50%;
}

.login-card { 
  background: rgba(255, 255, 255, 0.95); 
  padding: 3rem 2.5rem; 
  border-radius: 20px; 
  box-shadow: 0 25px 50px -12px rgba(0,0,0,0.5); 
  width: 100%; 
  max-width: 420px; 
  position: relative;
  z-index: 10;
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255,255,255,0.2);
}

.login-header {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 2rem;
}

.icon-wrapper { 
  color: white; 
  padding: 1rem; 
  border-radius: 16px; 
  display: flex; 
  align-items: center; 
  justify-content: center;
  box-shadow: 0 10px 20px rgba(59,130,246,0.3);
  margin-bottom: 1.5rem;
}
.gradient-blue { background: linear-gradient(135deg, #3b82f6 0%, #8b5cf6 100%); }

h2 { margin: 0 0 0.5rem; color: #1e293b; text-align: center; font-size: 1.75rem; font-weight: 700; }
p { margin: 0; color: #64748b; text-align: center; font-size: 0.95rem; }

.form-group { display: flex; flex-direction: column; gap: 0.5rem; margin-bottom: 1.5rem; }
label { font-weight: 600; color: #475569; font-size: 0.9rem; }
input { padding: 0.85rem; border: 1px solid #cbd5e1; border-radius: 8px; font-size: 1rem; outline: none; transition: all 0.2s; font-family: inherit;}
input:focus { border-color: #6366f1; box-shadow: 0 0 0 4px rgba(99, 102, 241, 0.2); }

.btn-login { 
  width: 100%; 
  padding: 0.85rem; 
  background: linear-gradient(135deg, #4f46e5 0%, #ec4899 100%); 
  color: white; 
  border: none; 
  border-radius: 9999px; 
  font-size: 1rem; 
  font-weight: 600; 
  cursor: pointer; 
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1); 
  box-shadow: 0 4px 15px rgba(99, 102, 241, 0.3);
  margin-top: 1rem;
}
.btn-login:hover:not(:disabled) { transform: translateY(-2px); box-shadow: 0 8px 20px rgba(236, 72, 153, 0.4); }
.btn-login:disabled { background: #cbd5e1; box-shadow: none; cursor: not-allowed; transform: none; }
</style>
