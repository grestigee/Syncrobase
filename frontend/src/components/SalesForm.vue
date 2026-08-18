<template>
  <div class="form-container">
    <h2>Proses Penjualan</h2>
    <form @submit.prevent="submitSale" class="sales-form">
      
      <div class="form-group autocomplete-container">
        <label for="productSearch">Nama Produk</label>
        <input 
          type="text" 
          id="productSearch" 
          v-model="searchQuery" 
          @input="handleSearch"
          @focus="showDropdown = true"
          @blur="hideDropdownDelayed"
          placeholder="Ketik nama produk (misal: laptop...)" 
          autocomplete="off"
          required 
        />
        <ul v-if="showDropdown && filteredProducts.length > 0" class="autocomplete-results">
          <li 
            v-for="product in filteredProducts" 
            :key="product.id" 
            @click="selectProduct(product)"
          >
            <strong>{{ product.namaProduk }}</strong> <span class="stock-badge">Stok: {{ product.jumlahStok }}</span>
          </li>
        </ul>
        <div v-if="showDropdown && filteredProducts.length === 0 && searchQuery.length > 0" class="autocomplete-results">
          <li class="no-result">Produk tidak ditemukan</li>
        </div>
      </div>

      <div class="form-group">
        <label for="quantity">Jumlah Terjual</label>
        <input type="number" id="quantity" v-model="form.quantity" required min="1" :max="selectedMaxQuantity" />
      </div>

      <div class="form-group">
        <label for="foto_bukti_penjualan">Bukti Penjualan (Struk/Kondisi)</label>
        <input type="file" id="foto_bukti_penjualan" @change="handleFileUpload" accept="image/*" />
      </div>

      <div class="form-group">
        <label for="transactionDate">Tanggal Transaksi</label>
        <input type="date" id="transactionDate" v-model="form.transactionDate" required />
      </div>

      <div class="form-group" v-if="form.productId">
        <label>Total Estimasi Pendapatan</label>
        <div class="total-price-display">{{ formatCurrency(liveTotalPrice) }}</div>
      </div>

      <button type="submit" class="btn-submit" :disabled="isSubmitting || !form.productId">
        {{ isSubmitting ? 'Memproses...' : 'Selesaikan Penjualan' }}
      </button>

      <p v-if="message" :class="['message', messageType]">{{ message }}</p>
    </form>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { globalStore } from '../store.js'

const form = reactive({
  productId: '',
  quantity: 1,
  transactionDate: new Date(new Date().getTime() - new Date().getTimezoneOffset() * 60000).toISOString().slice(0, 10)
})

const fileInput = ref(null)
const isSubmitting = ref(false)
const message = ref('')
const messageType = ref('')

// --- Autocomplete Logic ---
const searchQuery = ref('')
const showDropdown = ref(false)
const selectedMaxQuantity = ref(9999)

// Data Katalog Produk tersinkronisasi dari Store Global
const availableProducts = computed(() => globalStore.products)

const filteredProducts = computed(() => {
  if (searchQuery.value === '') return availableProducts.value
  return availableProducts.value.filter(product => 
    product.namaProduk.toLowerCase().includes(searchQuery.value.toLowerCase())
  )
})

const handleSearch = () => {
  showDropdown.value = true
  form.productId = '' // Reset ID jika user mengetik ulang
  selectedMaxQuantity.value = 9999
}

const selectProduct = (product) => {
  searchQuery.value = product.namaProduk
  form.productId = product.id
  selectedMaxQuantity.value = product.jumlahStok
  showDropdown.value = false
}

const hideDropdownDelayed = () => {
  // Delay agar event @click di list-item sempat tereksekusi sebelum dropdown hilang
  setTimeout(() => {
    showDropdown.value = false
  }, 200)
}

const liveTotalPrice = computed(() => {
  if (!form.productId) return 0
  const product = globalStore.products.find(p => p.id === form.productId)
  if (!product) return 0
  return product.hargaProduk * form.quantity
})

const formatCurrency = (value) => {
  return new Intl.NumberFormat('id-ID', { style: 'currency', currency: 'IDR', minimumFractionDigits: 0 }).format(value)
}
// --------------------------

const handleFileUpload = (event) => {
  fileInput.value = event.target.files[0]
}

const submitSale = async () => {
  if (!form.productId) {
    message.value = 'Silakan pilih produk dari daftar yang tersedia.'
    messageType.value = 'error'
    return
  }

  isSubmitting.value = true
  message.value = ''
  
  const formData = new FormData()
  formData.append('productId', form.productId)
  formData.append('quantity', form.quantity)
  formData.append('transactionDate', new Date(form.transactionDate).toISOString())
  
  if (fileInput.value) {
    formData.append('foto_bukti_penjualan', fileInput.value)
  }

  try {
    const success = await globalStore.addSale(formData)
    if (!success) {
      throw new Error('Gagal memproses penjualan ke server.')
    }

    message.value = 'Penjualan berhasil diproses! Stok telah dikurangi.'
    messageType.value = 'success'
    
    // Reset seluruh isian form dan hapus pratinjau gambar setelah sukses
    Object.assign(form, { 
      productId: '', 
      quantity: 1, 
      transactionDate: new Date(new Date().getTime() - new Date().getTimezoneOffset() * 60000).toISOString().slice(0, 10) 
    })
    searchQuery.value = ''
    document.getElementById('foto_bukti_penjualan').value = ''
    fileInput.value = null
  } catch (error) {
    message.value = error.message
    messageType.value = 'error'
  } finally {
    isSubmitting.value = false
  }
}
</script>

<style scoped>
/* Premium offline-first styling */
.form-container {
  width: 100%;
  background-color: transparent;
  font-family: inherit;
  padding: 1.5rem;
  box-sizing: border-box;
}

h2 { margin-top: 0; color: #1e293b; margin-bottom: 1.5rem; display: none; }
.form-group { margin-bottom: 1.25rem; display: flex; flex-direction: column; position: relative;}
label { font-weight: 500; margin-bottom: 0.5rem; color: #475569; font-size: 0.95rem; }
input[type="text"], input[type="number"], input[type="file"], input[type="datetime-local"] {
  padding: 0.85rem; border: 1px solid #cbd5e1; border-radius: 8px; font-size: 1rem; transition: all 0.2s;
  width: 100%; box-sizing: border-box; font-family: inherit;
}
input:focus { outline: none; border-color: #6366f1; box-shadow: 0 0 0 4px rgba(99, 102, 241, 0.2); }

/* Autocomplete CSS */
.autocomplete-container { position: relative; }
.autocomplete-results {
  position: absolute;
  top: 100%;
  left: 0;
  right: 0;
  background: white;
  border: 1px solid #cbd5e1;
  border-top: none;
  border-bottom-left-radius: 8px;
  border-bottom-right-radius: 8px;
  max-height: 200px;
  overflow-y: auto;
  margin: 0;
  padding: 0;
  list-style: none;
  box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.1);
  z-index: 10;
}
.autocomplete-results li {
  padding: 0.75rem 1rem;
  cursor: pointer;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid #f1f5f9;
}
.autocomplete-results li:last-child { border-bottom: none; }
.autocomplete-results li:hover { background-color: #f8fafc; }
.stock-badge {
  font-size: 0.8rem;
  background-color: #e2e8f0;
  color: #475569;
  padding: 0.2rem 0.5rem;
  border-radius: 4px;
}
.no-result {
  color: #94a3b8;
  font-style: italic;
  justify-content: center !important;
}
.total-price-display {
  padding: 1rem;
  background-color: rgba(16, 185, 129, 0.1);
  border: 1px dashed #10b981;
  border-radius: 8px;
  color: #047857;
  font-weight: 700;
  font-size: 1.25rem;
  text-align: center;
  margin-top: 1rem;
}
/* ----------------- */

.btn-submit {
  width: 100%; padding: 0.85rem; background: linear-gradient(135deg, #10b981 0%, #059669 100%); color: white; border: none;
  border-radius: 9999px; font-size: 1rem; font-weight: 600; cursor: pointer; transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1); margin-top: 1.5rem;
  box-shadow: 0 4px 15px rgba(16, 185, 129, 0.3);
}
.btn-submit:hover:not(:disabled) { transform: translateY(-2px); box-shadow: 0 8px 20px rgba(5, 150, 105, 0.4); }
.btn-submit:disabled { background: #cbd5e1; box-shadow: none; cursor: not-allowed; transform: none; }
.message { margin-top: 1rem; padding: 1rem; border-radius: 4px; text-align: center; }
.success { background-color: #dcfce7; color: #166534; }
.error { background-color: #fee2e2; color: #991b1b; }
</style>
