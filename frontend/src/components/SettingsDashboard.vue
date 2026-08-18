<template>
  <div class="settings-container">
    <div class="header-actions">
      <h2>Pengaturan Sistem</h2>
    </div>
    
    <!-- Kartu Pengaturan Akun -->
    <div class="card mb-2">
      <div class="card-content">
        <div class="icon-wrapper gradient-blue">
          <!-- Icon user -->
          <svg xmlns="http://www.w3.org/2000/svg" width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"></path>
            <circle cx="12" cy="7" r="4"></circle>
          </svg>
        </div>
        <div class="text-wrapper">
          <h3>Pengaturan Akun Admin</h3>
          <p>Ubah nama pengguna (username) dan kata sandi (password) untuk login ke sistem.</p>
        </div>
      </div>
      
      <div class="card-body form-section">
        <form @submit.prevent="updateAccount">
          <div class="form-group">
            <label>Username Baru</label>
            <input type="text" v-model="accountForm.username" placeholder="Masukkan username baru..." required />
          </div>
          <div class="form-group">
            <label>Password Baru</label>
            <input type="password" v-model="accountForm.password" placeholder="Kosongkan jika tidak ingin mengubah sandi..." />
          </div>
          <div class="form-group">
            <label>Konfirmasi Password Baru</label>
            <input type="password" v-model="accountForm.confirmPassword" placeholder="Ketik ulang password baru..." />
          </div>
          
          <div class="card-actions">
            <button type="submit" class="btn-primary" :disabled="isUpdatingAccount">
              {{ isUpdatingAccount ? 'Menyimpan...' : 'Simpan Perubahan Akun' }}
            </button>
          </div>
          <p v-if="accountMessage" :class="['message', accountMessageType]">{{ accountMessage }}</p>
        </form>
      </div>
    </div>

    <!-- Kartu Cadangan Sistem -->
    <div class="card">
      <div class="card-content">
        <div class="icon-wrapper gradient-purple">
          <!-- Icon backup -->
          <svg xmlns="http://www.w3.org/2000/svg" width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"></path>
            <polyline points="7 10 12 15 17 10"></polyline>
            <line x1="12" y1="15" x2="12" y2="3"></line>
          </svg>
        </div>
        <div class="text-wrapper">
          <h3>Cadangan Sistem 1-Klik</h3>
          <p>Ekspor seluruh database PostgreSQL dan semua unggahan gambar lokal menjadi satu file zip offline langsung ke komputer lokal Anda.</p>
        </div>
      </div>
      <div class="card-actions">
        <button @click="downloadBackup" class="btn-backup" :disabled="isDownloading">
          {{ isDownloading ? 'Memproses Data Sistem...' : 'Unduh Cadangan Sistem (.zip)' }}
        </button>
      </div>
      <p v-if="errorMsg" class="error-msg">{{ errorMsg }}</p>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import apiClient from '../axios'

// ----- Logika Backup -----
const isDownloading = ref(false)
const errorMsg = ref('')

const downloadBackup = async () => {
  errorMsg.value = ''
  isDownloading.value = true

  try {
    const response = await fetch('/api/system/backup/download', {
      method: 'GET'
    })

    if (!response.ok) {
      throw new Error('Gagal membuat cadangan sistem di server. Silakan periksa log backend.')
    }

    const blob = await response.blob()
    const downloadUrl = window.URL.createObjectURL(blob)
    
    const link = document.createElement('a')
    link.href = downloadUrl
    
    const contentDisposition = response.headers.get('Content-Disposition')
    let filename = `POS_Backup.zip`
    if (contentDisposition && contentDisposition.includes('filename="')) {
       filename = contentDisposition.split('filename="')[1].split('"')[0]
    }
    
    link.download = filename
    document.body.appendChild(link)
    link.click()
    
    document.body.removeChild(link)
    window.URL.revokeObjectURL(downloadUrl)

  } catch (error) {
    errorMsg.value = error.message
  } finally {
    isDownloading.value = false
  }
}

// ----- Logika Akun -----
const accountForm = reactive({
  username: '',
  password: '',
  confirmPassword: ''
})

const isUpdatingAccount = ref(false)
const accountMessage = ref('')
const accountMessageType = ref('')

const updateAccount = async () => {
  accountMessage.value = ''
  
  if (accountForm.password !== accountForm.confirmPassword) {
    accountMessage.value = 'Password dan Konfirmasi Password tidak cocok!'
    accountMessageType.value = 'error'
    return
  }
  
  isUpdatingAccount.value = true
  
  try {
    const payload = {}
    if (accountForm.username.trim() !== '') {
      payload.username = accountForm.username
    }
    if (accountForm.password.trim() !== '') {
      payload.password = accountForm.password
    }
    
    // PERINGATAN KERAS: Pengamanan Kredensial - Pastikan koneksi aman (HTTPS) di produksi saat mengirim data ini
    await apiClient.post('/auth/update-account', payload)
    
    accountMessage.value = 'Data akun berhasil diperbarui! Silakan gunakan kredensial baru pada saat login berikutnya.'
    accountMessageType.value = 'success'
    
    // Reset form sandi agar aman, username tetap tertulis
    accountForm.password = ''
    accountForm.confirmPassword = ''
  } catch (error) {
    accountMessage.value = 'Gagal menyimpan data akun. Coba lagi.'
    accountMessageType.value = 'error'
  } finally {
    isUpdatingAccount.value = false
  }
}
</script>

<style scoped>
/* Modern Glassmorphism & Gradient Layout */
.settings-container { 
  max-width: 900px; 
  margin: 2rem auto; 
  padding: 3rem; 
  font-family: inherit;
  background: rgba(255, 255, 255, 0.7); 
  border-radius: 20px; 
  box-shadow: 0 10px 30px -5px rgba(0,0,0,0.05); 
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255,255,255,0.8);
}

.header-actions h2 {
  font-size: 2rem;
  font-weight: 700;
  margin-top: 0;
  margin-bottom: 2rem;
  background: linear-gradient(135deg, #4f46e5 0%, #ec4899 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  border-bottom: 2px solid #f1f5f9; 
  padding-bottom: 1rem; 
}

.mb-2 { margin-bottom: 2rem; }

.card { 
  background: rgba(255, 255, 255, 0.9); 
  border-radius: 16px; 
  border: 1px solid #f1f5f9; 
  box-shadow: 0 4px 15px rgba(0,0,0,0.03); 
  overflow: hidden; 
  padding: 2rem; 
  transition: transform 0.2s, box-shadow 0.2s;
}

.card:hover {
  transform: translateY(-2px);
  box-shadow: 0 10px 25px rgba(0,0,0,0.06);
}

.card-content { display: flex; align-items: flex-start; gap: 1.5rem; margin-bottom: 1.5rem; }

.icon-wrapper { 
  color: white; 
  padding: 1.25rem; 
  border-radius: 12px; 
  display: flex; 
  align-items: center; 
  justify-content: center;
  box-shadow: 0 4px 10px rgba(0,0,0,0.1);
}
.gradient-purple { background: linear-gradient(135deg, #a855f7 0%, #ec4899 100%); }
.gradient-blue { background: linear-gradient(135deg, #3b82f6 0%, #8b5cf6 100%); }

.text-wrapper h3 { margin: 0 0 0.5rem 0; color: #1e293b; font-size: 1.25rem; font-weight: 600;}
.text-wrapper p { margin: 0; color: #64748b; line-height: 1.6; }

.form-section {
  padding-top: 1.5rem;
  border-top: 1px dashed #e2e8f0;
}

.form-group { margin-bottom: 1.25rem; display: flex; flex-direction: column; }
.form-group label { font-weight: 500; margin-bottom: 0.5rem; color: #475569; font-size: 0.95rem; }
.form-group input { 
  padding: 0.85rem; border: 1px solid #cbd5e1; border-radius: 8px; font-size: 1rem; transition: all 0.2s; font-family: inherit;
}
.form-group input:focus { outline: none; border-color: #6366f1; box-shadow: 0 0 0 4px rgba(99, 102, 241, 0.2); }

.card-actions { border-top: 1px solid #f1f5f9; padding-top: 1.5rem; display: flex; justify-content: flex-end; }

.btn-primary { 
  background: linear-gradient(135deg, #3b82f6 0%, #8b5cf6 100%); 
  color: white; border: none; padding: 0.85rem 2rem; border-radius: 9999px; font-weight: 600; font-size: 1rem; cursor: pointer; transition: all 0.3s;
  box-shadow: 0 4px 10px rgba(59, 130, 246, 0.3);
}
.btn-primary:hover:not(:disabled) { transform: translateY(-2px); box-shadow: 0 8px 15px rgba(59, 130, 246, 0.4); }

.btn-backup { 
  background: linear-gradient(135deg, #a855f7 0%, #ec4899 100%); 
  color: white; border: none; padding: 0.85rem 2rem; border-radius: 9999px; font-weight: 600; font-size: 1rem; cursor: pointer; transition: all 0.3s; 
  box-shadow: 0 4px 10px rgba(168, 85, 247, 0.3);
}
.btn-backup:hover:not(:disabled) { transform: translateY(-2px); box-shadow: 0 8px 15px rgba(168, 85, 247, 0.4); }

.btn-primary:disabled, .btn-backup:disabled { background: #cbd5e1; box-shadow: none; cursor: not-allowed; transform: none; }

.message { margin-top: 1rem; padding: 1rem; border-radius: 8px; text-align: center; font-weight: 500; }
.success { background-color: #f0fdf4; color: #166534; border: 1px dashed #86efac;}
.error-msg, .error { color: #ef4444; margin-top: 1rem; text-align: right; font-weight: 500; }
</style>
