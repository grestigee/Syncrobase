<template>
  <div class="form-container">
    <h2>Tambah Produk Baru</h2>
    <form @submit.prevent="submitForm" class="product-form">
      <div class="form-group">
        <label for="nama_produk">Nama Produk</label>
        <input type="text" id="nama_produk" v-model="form.nama_produk" required />
      </div>

      <div class="form-group">
        <label for="tipe_produk">Tipe Produk</label>
        <input type="text" id="tipe_produk" v-model="form.tipe_produk" />
      </div>

      <div class="form-group">
        <label for="harga_produk">Harga (Rp)</label>
        <input type="number" id="harga_produk" v-model="form.harga_produk" min="0" required />
        <small class="helper-text" v-if="form.harga_produk">{{ formatCurrency(form.harga_produk) }}</small>
      </div>

      <div class="form-group">
        <label for="keterangan">Keterangan</label>
        <textarea id="keterangan" v-model="form.keterangan" rows="4"></textarea>
      </div>

      <div class="form-group">
        <label for="jumlah_stok">Jumlah Stok Awal</label>
        <input type="number" id="jumlah_stok" v-model="form.jumlah_stok" required />
      </div>

      <div class="form-group">
        <label for="foto_produk">Foto Produk (Akan dikompresi otomatis)</label>
        <input type="file" id="foto_produk" @change="handleFileUpload" accept="image/*" />
        
        <!-- Indikator Status Kompresi -->
        <p v-if="isCompressing" class="status-text compression-status">
          <span class="spinner"></span> Sedang mengkompresi gambar...
        </p>

        <!-- Preview Gambar Hasil Kompresi -->
        <div v-if="previewUrl" class="image-preview">
          <p class="preview-title">Pratinjau Hasil Kompresi:</p>
          <img :src="previewUrl" alt="Pratinjau Produk" />
        </div>
      </div>

      <button type="submit" class="btn-submit" :disabled="isSubmitting || isCompressing">
        {{ isSubmitting ? 'Mengunggah Data...' : 'Simpan Produk' }}
      </button>

      <p v-if="message" :class="['message', messageType]">{{ message }}</p>
    </form>
  </div>
</template>

<script setup>
import { ref, reactive, onBeforeUnmount, defineEmits } from 'vue'
import Compressor from 'compressorjs'
import axios from 'axios'
import { globalStore } from '../store.js'

const emit = defineEmits(['success', 'cancel'])

const form = reactive({
  nama_produk: '',
  tipe_produk: '',
  harga_produk: '',
  keterangan: '',
  jumlah_stok: 0
})

const formatCurrency = (value) => {
  if (!value) return ''
  return new Intl.NumberFormat('id-ID', { style: 'currency', currency: 'IDR', minimumFractionDigits: 0 }).format(value)
}

const fileInput = ref(null)
const previewUrl = ref(null)
const isCompressing = ref(false)
const isSubmitting = ref(false)
const message = ref('')
const messageType = ref('')

// 1. FUNGSI KOMPRESI (Client-Side)
const handleFileUpload = (event) => {
  const file = event.target.files[0]
  if (!file) return

  // Bersihkan memori dan state pratinjau sebelumnya (mencegah memory leak)
  if (previewUrl.value) {
    URL.revokeObjectURL(previewUrl.value)
    previewUrl.value = null
  }
  
  isCompressing.value = true
  message.value = ''

  // Eksekusi Compressor.js
  new Compressor(file, {
    // MENEKAN UKURAN #1: Kualitas 0.8 sangat optimal. Secara visual hampir identik dengan 
    // foto aslinya, tetapi ukuran file bisa menyusut tajam hingga 70%-90%.
    quality: 0.8,
    
    // MENEKAN UKURAN #2: Membatasi dimensi maksimum.
    // Resolusi kamera HP masa kini sangat raksasa (contoh: 4000x3000 piksel yang bisa memakan 8MB).
    // Opsi ini akan me-resize gambar agar lebar (atau tinggi) maksimalnya mentok di 1280px.
    maxWidth: 1280,
    maxHeight: 1280,
    
    // MENEKAN UKURAN #3: Konversi cerdas format berat.
    // Jika file aslinya berformat PNG dan ukurannya raksasa (lebih besar dari 1MB / 1.000.000 bytes),
    // library ini otomatis mengkonversinya menjadi JPEG yang arsitekturnya jauh lebih ringan.
    convertSize: 1000000,
    
    success(result) {
      // Menyimpan file/blob hasil kompresi ke dalam state Vue
      fileInput.value = result
      // Membuat URL Blob sementara (di-cache peramban) agar Admin bisa melihat foto sebelum diunggah
      previewUrl.value = URL.createObjectURL(result)
      isCompressing.value = false
    },
    error(err) {
      console.error(err.message)
      message.value = 'Gagal mengkompresi gambar. Format tidak didukung atau file rusak.'
      messageType.value = 'error'
      isCompressing.value = false
    },
  })
}

// Praktik Terbaik Vue: Membersihkan memori Blob Object saat admin pindah ke halaman lain
onBeforeUnmount(() => {
  if (previewUrl.value) {
    URL.revokeObjectURL(previewUrl.value)
  }
})

// 2. FUNGSI PENGIRIMAN API (Axios & FormData)
const submitForm = async () => {
  isSubmitting.value = true
  message.value = ''
  
  // Menggunakan standar objek FormData untuk memuat data teks + file biner sekaligus
  const formData = new FormData()
  formData.append('nama_produk', form.nama_produk)
  formData.append('tipe_produk', form.tipe_produk)
  formData.append('harga_produk', form.harga_produk)
  formData.append('keterangan', form.keterangan)
  formData.append('jumlah_stok', form.jumlah_stok)
  
  if (fileInput.value) {
    // Memasukkan blob/file hasil kompresi ke dalam payload API backend Spring Boot
    formData.append('foto_produk', fileInput.value)
  }

  try {
    try {
      await axios.post('/api/products', formData, {
        headers: {
          'Content-Type': 'multipart/form-data'
        }
      })
      await globalStore.fetchProducts()
    } catch (e) {
      console.error('Gagal menyimpan produk ke database', e)
      throw new Error('Gagal terhubung ke server')
    }

    message.value = 'Produk berhasil disimpan!'
    messageType.value = 'success'
    
    // Reset seluruh isian form dan hapus pratinjau gambar setelah sukses
    Object.assign(form, {
      nama_produk: '', tipe_produk: '', harga_produk: '', keterangan: '', jumlah_stok: 0
    })
    document.getElementById('foto_produk').value = ''
    fileInput.value = null
    
    // Memberitahu komponen induk (StockDashboard) untuk menutup modal
    setTimeout(() => {
      emit('success')
    }, 1000)

  } catch (error) {
    message.value = 'Terjadi kesalahan sistem.'
    messageType.value = 'error'
  } finally {
    isSubmitting.value = false
  }
}
</script>

<style scoped>
.form-container {
  width: 100%;
  font-family: inherit;
  padding: 1.5rem;
  box-sizing: border-box;
}
h2 { margin-top: 0; color: #1e293b; margin-bottom: 1.5rem; display: none; }
.form-group { margin-bottom: 1.25rem; display: flex; flex-direction: column; }
label { font-weight: 500; margin-bottom: 0.5rem; color: #475569; font-size: 0.95rem; }
input[type="text"], input[type="number"], textarea, input[type="file"] {
  padding: 0.85rem; border: 1px solid #cbd5e1; border-radius: 8px; font-size: 1rem; transition: all 0.2s; font-family: inherit;
}
input:focus, textarea:focus { outline: none; border-color: #6366f1; box-shadow: 0 0 0 4px rgba(99, 102, 241, 0.2); }
.helper-text { margin-top: 0.5rem; font-size: 0.85rem; color: #10b981; font-weight: 600; }

/* --- CSS Khusus Pratinjau & Indikator Kompresi --- */
.status-text { margin-top: 0.5rem; font-size: 0.9rem; font-weight: 500; }
.compression-status { color: #d97706; display: flex; align-items: center; gap: 0.5rem; }

/* Lingkaran Loading (Spinner) */
.spinner { display: inline-block; width: 14px; height: 14px; border: 2px solid rgba(217,119,6,0.3); border-radius: 50%; border-top-color: #d97706; animation: spin 1s ease-in-out infinite; }
@keyframes spin { to { transform: rotate(360deg); } }

/* Kotak Pratinjau Gambar */
.image-preview { margin-top: 1rem; padding: 1rem; border: 1px dashed #cbd5e1; border-radius: 6px; background-color: #f8fafc; text-align: center; }
.preview-title { margin: 0 0 0.75rem 0; font-size: 0.85rem; color: #64748b; font-weight: 600; }
.image-preview img { max-width: 100%; max-height: 250px; border-radius: 6px; box-shadow: 0 2px 4px rgba(0,0,0,0.1); object-fit: contain; }
/* ------------------------------------------------- */

.btn-submit {
  width: 100%; padding: 0.85rem; background: linear-gradient(135deg, #4f46e5 0%, #ec4899 100%); color: white; border: none;
  border-radius: 9999px; font-size: 1rem; font-weight: 600; cursor: pointer; transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1); margin-top: 1.5rem;
  box-shadow: 0 4px 15px rgba(99, 102, 241, 0.3);
}
.btn-submit:hover:not(:disabled) { transform: translateY(-2px); box-shadow: 0 8px 20px rgba(236, 72, 153, 0.4); }
.btn-submit:disabled { background: #cbd5e1; box-shadow: none; cursor: not-allowed; transform: none; }

.message { margin-top: 1rem; padding: 1rem; border-radius: 6px; text-align: center; font-weight: 500; }
.success { background-color: #dcfce7; color: #166534; border: 1px solid #bbf7d0; }
.error { background-color: #fee2e2; color: #991b1b; border: 1px solid #fecaca; }
</style>
