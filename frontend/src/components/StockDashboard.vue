<template>
  <div class="dashboard-container">
    <header class="dashboard-header">
      <div class="header-actions">
        <h2>Dasbor Stok Barang</h2>
      </div>

      <div class="user-info">
        <div class="avatar-circle">
          <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"></path><circle cx="12" cy="7" r="4"></circle></svg>
        </div>
        <div class="welcome-text">
          <span class="greeting">Selamat Datang,</span>
          <span class="admin-name">Admin 👋</span>
        </div>
      </div>
    </header>

    <main class="dashboard-main">


      <section class="stock-table-section">
        <div class="table-header-container">
          <h2>Daftar Produk</h2>
          <button class="btn-primary-action" @click="showAddModal = true">
            <span class="icon">+</span> Tambah Produk Baru
          </button>
        </div>
        <table class="stock-table">
          <thead>
            <tr>
              <th>Foto</th>
              <th @click="sortBy('name')" class="sortable">Nama Produk <span v-if="sortKey === 'name'">{{ sortOrder === 1 ? '▲' : '▼' }}</span></th>
              <th @click="sortBy('tipe_produk')" class="sortable">Tipe Produk <span v-if="sortKey === 'tipe_produk'">{{ sortOrder === 1 ? '▲' : '▼' }}</span></th>
              <th>Stok Awal</th>
              <th>Terjual</th>
              <th @click="sortBy('quantity')" class="sortable">Sisa Stok <span v-if="sortKey === 'quantity'">{{ sortOrder === 1 ? '▲' : '▼' }}</span></th>
              <th @click="sortBy('sellingPrice')" class="sortable">Harga <span v-if="sortKey === 'sellingPrice'">{{ sortOrder === 1 ? '▲' : '▼' }}</span></th>
              <th @click="sortBy('keterangan')" class="sortable">Keterangan <span v-if="sortKey === 'keterangan'">{{ sortOrder === 1 ? '▲' : '▼' }}</span></th>
              <th>Aksi</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="product in sortedProducts" :key="product.id">
              <td>
                <img v-if="product.fotoProduk" :src="product.fotoProduk" alt="Foto Produk" class="product-thumb" />
                <div v-else class="no-image">No Image</div>
              </td>
              <td>{{ product.namaProduk }}</td>
              <td>{{ product.tipeProduk }}</td>
              <td>{{ getInitialStock(product) }}</td>
              <td><span style="color: #ef4444; font-weight: 500;">{{ getSoldQuantity(product.id) }}</span></td>
              <td><strong>{{ product.jumlahStok }}</strong></td>
              <td>{{ formatCurrency(product.hargaProduk) }}</td>
              <td>{{ product.keterangan }}</td>
              <td>
                <button class="btn-action edit" @click="editProduct(product)">Edit</button>
                <button class="btn-action delete" @click="confirmDelete(product.id, product.namaProduk)">Hapus</button>
              </td>
            </tr>
          </tbody>
        </table>
      </section>
    </main>

    <!-- Modal Edit Produk -->
    <div v-if="showEditModal" class="modal-overlay">
      <div class="modal-content">
        <div class="modal-header">
          <h3>Edit Produk</h3>
          <button @click="showEditModal = false" class="btn-close">&times;</button>
        </div>
        <form @submit.prevent="saveEdit">
          <div class="form-group">
            <label>Nama Produk</label>
            <input type="text" v-model="editForm.name" required />
          </div>
          <div class="form-group">
            <label>Tipe Produk</label>
            <input type="text" v-model="editForm.tipe_produk" />
          </div>
          <div class="form-group">
            <label>Keterangan</label>
            <textarea v-model="editForm.keterangan" rows="3" required></textarea>
          </div>
          <div class="form-group">
            <label>Stok Awal</label>
            <input type="number" v-model="editForm.quantity" :min="editForm.terjual" required />
            <small style="color: #64748b; font-size: 0.8rem;">(Telah terjual: {{ editForm.terjual }} unit. Stok awal tidak boleh lebih kecil dari yang sudah terjual)</small>
          </div>
          <div class="form-group">
            <label>Harga (Rp)</label>
            <input type="number" v-model="editForm.sellingPrice" min="0" required />
          </div>
          <div class="form-group">
            <label>Foto Produk Baru (Opsional)</label>
            <input type="file" @change="handleEditImageUpload" accept="image/*" />
          </div>
          <div class="modal-footer">
            <button type="button" @click="showEditModal = false" class="btn-cancel">Batal</button>
            <button type="submit" class="btn-save">Simpan Perubahan</button>
          </div>
        </form>
      </div>
    </div>

    <!-- Modal Tambah Produk Baru -->
    <div v-if="showAddModal" class="modal-overlay" @click.self="showAddModal = false">
      <div class="modal-content">
        <div class="modal-header">
          <h3>Tambah Produk Baru</h3>
          <button @click="showAddModal = false" class="btn-close">&times;</button>
        </div>
        <div class="modal-body">
          <ProductForm @success="showAddModal = false" />
        </div>
        <div class="modal-footer">
          <button @click="showAddModal = false" class="btn-cancel">Batal / Tutup</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { globalStore } from '../store.js'
import ProductForm from './ProductForm.vue'

// State untuk Sorting
const sortKey = ref('')
const sortOrder = ref(1)

const sortBy = (key) => {
  if (sortKey.value === key) {
    sortOrder.value *= -1 // Toggle Ascending/Descending
  } else {
    sortKey.value = key
    sortOrder.value = 1
  }
}

const sortedProducts = computed(() => {
  if (!sortKey.value) return globalStore.products
  return [...globalStore.products].sort((a, b) => {
    let valA = a[sortKey.value]
    let valB = b[sortKey.value]
    
    // String comparison
    if (typeof valA === 'string') valA = valA.toLowerCase()
    if (typeof valB === 'string') valB = valB.toLowerCase()

    if (valA < valB) return -1 * sortOrder.value
    if (valA > valB) return 1 * sortOrder.value
    return 0
  })
})

const getSoldQuantity = (productId) => {
  return globalStore.sales.reduce((sum, sale) => {
    const lines = sale.lineItems || [];
    const line = lines.find(l => l.product && l.product.id === productId);
    return sum + (line ? Number(line.quantity) : 0);
  }, 0)
}

const getInitialStock = (product) => {
  return Number(product.jumlahStok) + getSoldQuantity(product.id)
}

// State untuk Modal
const showAddModal = ref(false)
const showEditModal = ref(false)
const editForm = reactive({
  id: '',
  name: '',
  originalName: '',
  tipe_produk: '',
  keterangan: '',
  quantity: 0,
  terjual: 0,
  sellingPrice: 0,
  newImage: null
})

const handleEditImageUpload = (event) => {
  const file = event.target.files[0]
  if (file) {
    editForm.newImage = file
  } else {
    editForm.newImage = null
  }
}

const formatCurrency = (value) => {
  return new Intl.NumberFormat('id-ID', { style: 'currency', currency: 'IDR', minimumFractionDigits: 0 }).format(value)
}

const editProduct = (product) => {
  // Salin data produk ke form edit
  editForm.id = product.id
  editForm.name = product.namaProduk
  editForm.originalName = product.namaProduk
  editForm.tipe_produk = product.tipeProduk || ''
  editForm.keterangan = product.keterangan || ''
  editForm.terjual = getSoldQuantity(product.id)
  editForm.quantity = getInitialStock(product) // Menampilkan Stok Awal di form
  editForm.sellingPrice = product.hargaProduk
  editForm.newImage = null // Reset gambar baru setiap edit
  
  // Tampilkan modal
  showEditModal.value = true
}

const saveEdit = async () => {
  // Hitung ulang Sisa Stok: Stok Awal Baru - Terjual
  const newSisa = editForm.quantity - editForm.terjual

  let success = false
  if (editForm.newImage) {
    const formData = new FormData()
    formData.append('nama_produk', editForm.name)
    formData.append('tipe_produk', editForm.tipe_produk)
    formData.append('keterangan', editForm.keterangan)
    formData.append('jumlah_stok', newSisa)
    formData.append('harga_produk', editForm.sellingPrice)
    formData.append('foto_produk', editForm.newImage)
    success = await globalStore.updateProductWithImage(editForm.id, formData)
  } else {
    success = await globalStore.updateProduct({
      id: editForm.id,
      namaProduk: editForm.name,
      tipeProduk: editForm.tipe_produk,
      keterangan: editForm.keterangan,
      jumlahStok: newSisa, // Simpan sisa stok ke global store
      hargaProduk: editForm.sellingPrice
    })
  }
  
  if (success) {
    showEditModal.value = false
    alert('Perubahan berhasil disimpan ke database.')
  } else {
    alert('Gagal menyimpan perubahan.')
  }
}

const confirmDelete = async (id, name) => {
  if (confirm(`Apakah Anda yakin ingin menghapus produk "${name}"? Data penjualan terkait mungkin akan terpengaruh.`)) {
    const success = await globalStore.deleteProduct(id)
    if (success) {
      alert('Produk berhasil dihapus.')
    } else {
      alert('Gagal menghapus produk. Mungkin produk ini sudah pernah terjual.')
    }
  }
}

const logout = () => {
  console.log("Keluar...")
}

onMounted(async () => {
  await globalStore.fetchProducts()
  await globalStore.fetchSales()
})
</script>

<style scoped>
/* Reset and Base Styles - No External CDN */
.dashboard-container {
  --primary-color: #6366f1;
  --bg-color: transparent;
  --text-color: #1e293b;
  --card-bg: #ffffff;
  --border-color: #e2e8f0;
}

.dashboard-container {
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Helvetica, Arial, sans-serif;
  background-color: var(--bg-color);
  color: var(--text-color);
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.dashboard-header {
  padding: 1.5rem 2rem;
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2rem;
}

.header-actions h2 {
  font-size: 2rem;
  font-weight: 700;
  margin: 0;
  background: linear-gradient(135deg, #4f46e5 0%, #ec4899 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.btn-primary-action { 
  background: linear-gradient(135deg, #4f46e5 0%, #ec4899 100%);
  color: white; 
  border: none; 
  padding: 0.8rem 1.5rem; 
  border-radius: 9999px; /* Pill shape */
  font-weight: 600; 
  font-size: 1rem; 
  cursor: pointer; 
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  display: flex; 
  align-items: center; 
  gap: 0.5rem; 
  box-shadow: 0 4px 15px rgba(99, 102, 241, 0.4);
}
.btn-primary-action .icon { font-size: 1.2rem; font-weight: 700; }
.btn-primary-action:hover { 
  transform: translateY(-2px) scale(1.02); 
  box-shadow: 0 10px 25px rgba(236, 72, 153, 0.5); 
}

.user-info {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  background: rgba(255, 255, 255, 0.6);
  padding: 0.5rem 1.25rem 0.5rem 0.5rem;
  border-radius: 9999px;
  border: 1px solid rgba(255, 255, 255, 0.8);
  box-shadow: 0 4px 15px rgba(0,0,0,0.03);
  backdrop-filter: blur(10px);
}
.avatar-circle {
  width: 40px;
  height: 40px;
  background: linear-gradient(135deg, #3b82f6 0%, #8b5cf6 100%);
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 5px rgba(59,130,246,0.3);
}
.welcome-text {
  display: flex;
  flex-direction: column;
}
.greeting {
  font-size: 0.8rem;
  color: #64748b;
  font-weight: 500;
}
.admin-name {
  font-size: 0.95rem;
  font-weight: 700;
  color: #1e293b;
}

.dashboard-main {
  padding: 0 2rem 2rem 2rem;
  flex: 1;
}



.stock-table-section {
  background-color: var(--card-bg);
  padding: 2rem;
  border-radius: 20px;
  box-shadow: 0 10px 30px -5px rgba(0,0,0,0.05);
  border: 1px solid rgba(255,255,255,0.7);
  backdrop-filter: blur(10px);
}

.stock-table-section h2 {
  margin: 0;
}

.table-header-container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
}

.stock-table {
  width: 100%;
  border-collapse: separate;
  border-spacing: 0;
}

.stock-table th, .stock-table td {
  padding: 1.25rem 1rem;
  text-align: left;
  border-bottom: 1px solid var(--border-color);
}

.stock-table tbody tr {
  transition: background-color 0.2s;
}

.stock-table tbody tr:hover {
  background-color: #f8fafc;
}

.stock-table th {
  background-color: rgba(241, 245, 249, 0.6);
  font-weight: 600;
  color: #475569;
  font-size: 0.9rem;
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.stock-table th:first-child { border-top-left-radius: 12px; }
.stock-table th:last-child { border-top-right-radius: 12px; }

.stock-table th.sortable {
  cursor: pointer;
  user-select: none;
  transition: background-color 0.2s;
}
.stock-table th.sortable:hover {
  background-color: #e2e8f0;
}

.product-thumb {
  width: 50px;
  height: 50px;
  object-fit: cover;
  border-radius: 4px;
  border: 1px solid #e2e8f0;
}
.no-image {
  width: 50px;
  height: 50px;
  background-color: #f1f5f9;
  color: #94a3b8;
  font-size: 0.6rem;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
  text-align: center;
}

.btn-action {
  padding: 0.5rem 1rem;
  border: none;
  border-radius: 9999px;
  cursor: pointer;
  margin-right: 0.5rem;
  font-size: 0.85rem;
  font-weight: 600;
  transition: all 0.2s;
}

.btn-action.edit {
  background-color: rgba(99, 102, 241, 0.1);
  color: #6366f1;
}

.btn-action.edit:hover {
  background-color: #6366f1;
  color: white;
  box-shadow: 0 4px 10px rgba(99, 102, 241, 0.3);
}

.btn-action.view {
  background-color: #f1f5f9;
  color: #475569;
}

.btn-action.view:hover {
  background-color: #e2e8f0;
}

.btn-action.delete {
  background-color: rgba(239, 68, 68, 0.1);
  color: #ef4444;
}

.btn-action.delete:hover {
  background-color: #ef4444;
  color: white;
  box-shadow: 0 4px 10px rgba(239, 68, 68, 0.3);
}

/* Modal Styles */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  background-color: rgba(15, 23, 42, 0.6);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
  backdrop-filter: blur(4px);
}

.modal-content {
  background-color: var(--card-bg);
  width: 100%;
  max-width: 550px;
  max-height: 90vh;
  overflow-y: auto;
  border-radius: 20px;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25);
  animation: modalFadeIn 0.3s cubic-bezier(0.16, 1, 0.3, 1);
  border: 1px solid rgba(255,255,255,0.1);
}

@keyframes modalFadeIn {
  from { opacity: 0; transform: translateY(-20px); }
  to { opacity: 1; transform: translateY(0); }
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1.25rem 1.5rem;
  border-bottom: 1px solid var(--border-color);
  background-color: #f8fafc;
}

.modal-header h3 {
  margin: 0;
  font-size: 1.25rem;
  color: var(--text-color);
}

.btn-close {
  background: none;
  border: none;
  font-size: 1.5rem;
  cursor: pointer;
  color: #64748b;
  line-height: 1;
}

.btn-close:hover {
  color: #ef4444;
}

.modal-content form {
  padding: 1.5rem;
}

.modal-content .form-group {
  margin-bottom: 1.25rem;
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.modal-content label {
  font-weight: 600;
  color: #334155;
  font-size: 0.9rem;
}

.modal-content input, .modal-content textarea {
  padding: 0.75rem;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  font-size: 1rem;
  outline: none;
  transition: border-color 0.2s;
  font-family: inherit;
  resize: vertical;
}

.modal-content input:focus, .modal-content textarea:focus {
  border-color: #818cf8;
  box-shadow: 0 0 0 4px rgba(129, 140, 248, 0.2);
}

.modal-content input:disabled {
  background-color: #f1f5f9;
  cursor: not-allowed;
  color: #64748b;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 1rem;
  margin-top: 2rem;
  padding-top: 1.25rem;
  border-top: 1px solid var(--border-color);
}

.btn-cancel {
  padding: 0.75rem 1.5rem;
  background-color: transparent;
  color: #64748b;
  border: 1px solid #cbd5e1;
  border-radius: 9999px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-cancel:hover {
  background-color: #f1f5f9;
  color: #0f172a;
}

.btn-save {
  padding: 0.75rem 1.5rem;
  background: linear-gradient(135deg, #4f46e5 0%, #ec4899 100%);
  color: white;
  border: none;
  border-radius: 9999px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 4px 15px rgba(99, 102, 241, 0.3);
}

.btn-save:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(236, 72, 153, 0.4);
}
</style>
