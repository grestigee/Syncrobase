<template>
  <div class="report-container">
    <h2>Pusat Penjualan</h2>
    
    <!-- Bagian Tindakan Utama -->
    <div class="top-actions">
      <button class="btn-primary-action" @click="showSalesModal = true">🛒 Catat Penjualan Baru</button>
    </div>

    <!-- Modal Catat Penjualan -->
    <Teleport to="body">
      <div v-if="showSalesModal" class="modal-overlay" @click.self="showSalesModal = false">
        <div class="modal-content">
          <div class="modal-header">
            <h3>Catat Penjualan Baru</h3>
            <button @click="showSalesModal = false" class="btn-close-modal-icon">&times;</button>
          </div>
          <SalesForm @success="showSalesModal = false" />
        </div>
      </div>
    </Teleport>

    <!-- Bagian Riwayat / Laporan -->
    <div class="report-section">
      <h3>Unduh Laporan Penjualan</h3>
      <div class="date-filters">
        <div class="form-group">
          <label for="startDate">Tanggal Mulai (Transaksi)</label>
          <input type="date" id="startDate" v-model="startDate" />
        </div>
        <div class="form-group">
          <label for="endDate">Tanggal Akhir (Transaksi)</label>
          <input type="date" id="endDate" v-model="endDate" />
        </div>
      </div>
      <p class="filter-note">* Laporan ditarik berdasarkan <strong>Tanggal Transaksi</strong>, bukan Tanggal Input sistem.</p>
    
      <div class="actions">
        <button @click="downloadReport('excel')" class="btn excel-btn" :disabled="isDownloading">
          {{ isDownloading ? 'Memproses...' : 'Unduh Excel' }}
        </button>
        <button @click="downloadReport('pdf')" class="btn pdf-btn" :disabled="isDownloading">
          {{ isDownloading ? 'Memproses...' : 'Unduh PDF' }}
        </button>
      </div>
      <p v-if="errorMsg" class="error-msg">{{ errorMsg }}</p>
    </div>
    
    <div class="sales-list">
      <h3>Seluruh Riwayat Penjualan</h3>
      <div v-if="allSales.length === 0" class="empty-state">
        Belum ada data penjualan yang tercatat.
      </div>
      <table v-else class="sales-table">
        <thead>
          <tr>
            <th>Foto Produk</th>
            <th @click="sortBy('transactionDate')" class="sortable">Tanggal Transaksi <span v-if="sortKey === 'transactionDate'">{{ sortOrder === 1 ? '▲' : '▼' }}</span></th>
            <th>Nama Produk</th>
            <th>Jumlah Produk</th>
            <th @click="sortBy('totalAmount')" class="sortable">Total Harga <span v-if="sortKey === 'totalAmount'">{{ sortOrder === 1 ? '▲' : '▼' }}</span></th>
            <th>Aksi</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="sale in sortedAllSales" :key="sale.id">
            <td>
              <img v-if="sale.lineItems && sale.lineItems[0] && sale.lineItems[0].product && sale.lineItems[0].product.fotoProduk" :src="sale.lineItems[0].product.fotoProduk" alt="Foto Produk" class="product-thumb" />
              <div v-else class="no-image">No Image</div>
            </td>
            <td>{{ formatDateOnly(sale.transactionDate) }}</td>
            <td>{{ sale.lineItems && sale.lineItems[0] && sale.lineItems[0].product ? sale.lineItems[0].product.namaProduk : '-' }}</td>
            <td>{{ sale.lineItems && sale.lineItems[0] ? sale.lineItems[0].quantity : 0 }}</td>
            <td>{{ formatCurrency(sale.totalAmount) }}</td>
            <td>
              <div style="display: flex; gap: 0.5rem; align-items: center;">
                <button v-if="sale.fotoBukti" class="btn-action view" @click="viewProof(sale.fotoBukti)">Bukti</button>
                <span v-else class="no-proof">-</span>
                <button class="btn-action delete" @click="confirmDeleteSale(sale.id, sale.lineItems && sale.lineItems[0] && sale.lineItems[0].product ? sale.lineItems[0].product.namaProduk : 'Penjualan')">Hapus</button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- Modal Bukti Penjualan -->
    <Teleport to="body">
      <div v-if="showProofModal" class="modal-overlay" @click.self="showProofModal = false">
        <div class="modal-content">
          <h3>Bukti Penjualan</h3>
          <img :src="proofImageUrl" alt="Bukti Penjualan" class="proof-img" />
          <button @click="showProofModal = false" class="btn-close-modal">Tutup</button>
        </div>
      </div>
    </Teleport>
  </div>
</template>

<script setup>
  import { ref, computed } from 'vue'
  import { globalStore } from '../store.js'
  import SalesForm from './SalesForm.vue'
  import * as XLSX from 'xlsx-js-style'
  import { jsPDF } from 'jspdf'
  import autoTable from 'jspdf-autotable'

const showSalesModal = ref(false)
const startDate = ref('')
const endDate = ref('')
const isDownloading = ref(false)
const errorMsg = ref('')

const downloadReport = async (type) => {
  if (!startDate.value || !endDate.value) {
    errorMsg.value = 'Harap pilih tanggal mulai dan tanggal akhir.'
    return
  }

  errorMsg.value = ''
  isDownloading.value = true

  try {
    const start = new Date(startDate.value)
    start.setHours(0, 0, 0, 0)
    const end = new Date(endDate.value)
    end.setHours(23, 59, 59, 999)

    const filteredSales = globalStore.sales.filter(sale => {
      const saleDate = new Date(sale.transactionDate)
      return saleDate >= start && saleDate <= end
    })

    if (filteredSales.length === 0) {
      errorMsg.value = 'Tidak ada data penjualan pada rentang tanggal tersebut.'
      isDownloading.value = false
      return
    }

      if (type === 'excel') {
        // 1. Header Khusus Laporan
        const headerRows = [
          ['LAPORAN PENJUALAN INVENTARIS'],
          [`Periode: ${startDate.value} s/d ${endDate.value}`],
          [], // Baris kosong pemisah
          ['Tanggal Transaksi', 'Nama Produk', 'Jumlah Produk', 'Total Harga (Rp)']
        ]

        // 2. Data Penjualan
        const dataRows = filteredSales.map(s => [
          formatDateOnly(s.transactionDate),
          s.lineItems && s.lineItems[0] && s.lineItems[0].product ? s.lineItems[0].product.namaProduk : '-',
          s.lineItems && s.lineItems[0] ? s.lineItems[0].quantity : 0,
          s.totalAmount
        ])

        // 3. Kalkulasi Total
        const totalQty = filteredSales.reduce((sum, s) => sum + (s.lineItems && s.lineItems[0] ? Number(s.lineItems[0].quantity) : 0), 0)
        const totalIncome = filteredSales.reduce((sum, s) => sum + Number(s.totalAmount), 0)
        
        // Gabungkan semua ke dalam satu Array of Arrays (aoa)
        const wsData = [...headerRows, ...dataRows, [], ['', 'TOTAL KESELURUHAN:', totalQty, totalIncome]]
        
        // 4. Buat Worksheet
        const worksheet = XLSX.utils.aoa_to_sheet(wsData)

        // 5. Gaya Tabel (Warna dan Garis)
        const borderAll = {
          top: { style: 'thin' },
          bottom: { style: 'thin' },
          left: { style: 'thin' },
          right: { style: 'thin' }
        };

        const range = XLSX.utils.decode_range(worksheet['!ref']);
        for (let R = range.s.r; R <= range.e.r; ++R) {
          for (let C = range.s.c; C <= range.e.c; ++C) {
            const cellRef = XLSX.utils.encode_cell({c: C, r: R});
            if (!worksheet[cellRef]) continue;

            // Baris Judul
            if (R === 0) {
              worksheet[cellRef].s = { font: { bold: true, sz: 14, color: { rgb: "1E293B" } }, alignment: { horizontal: 'center' } }
            }
            // Baris Sub-Judul (Periode)
            else if (R === 1) {
              worksheet[cellRef].s = { font: { italic: true, color: { rgb: "475569" } }, alignment: { horizontal: 'center' } }
            }
            // Header Tabel
            else if (R === 3) {
              worksheet[cellRef].s = {
                font: { bold: true, color: { rgb: "FFFFFF" } },
                fill: { fgColor: { rgb: "10B981" } },
                border: borderAll,
                alignment: { horizontal: 'center', vertical: 'center' }
              }
            }
            // Data Rows (hindari baris kosong)
            else if (R > 3 && R < wsData.length - 1 && wsData[R].length > 0) {
              worksheet[cellRef].s = { border: borderAll }
            }
            // Baris Total Paling Bawah
            else if (R === wsData.length - 1 && C >= 2) {
              worksheet[cellRef].s = {
                font: { bold: true },
                fill: { fgColor: { rgb: "F1F5F9" } },
                border: borderAll
              }
            }
          }
        }

        // Merge Judul
        worksheet['!merges'] = [
          { s: {r: 0, c: 0}, e: {r: 0, c: 4} },
          { s: {r: 1, c: 0}, e: {r: 1, c: 4} }
        ];

        // 6. Percantik (Lebar Kolom)
        worksheet['!cols'] = [
          { wch: 22 }, // Tanggal Transaksi
          { wch: 30 }, // Nama Produk
          { wch: 15 }, // Jumlah Produk
          { wch: 25 }  // Total Harga
        ]

        const workbook = XLSX.utils.book_new()
        XLSX.utils.book_append_sheet(workbook, worksheet, "Laporan Penjualan")
        XLSX.writeFile(workbook, `Laporan_Penjualan_${startDate.value}_${endDate.value}.xlsx`)
    } else if (type === 'pdf') {
      const doc = new jsPDF()
      doc.text(`Laporan Penjualan (${startDate.value} - ${endDate.value})`, 14, 15)
      
      const tableData = filteredSales.map(s => [
        formatDateOnly(s.transactionDate),
        s.lineItems && s.lineItems[0] && s.lineItems[0].product ? s.lineItems[0].product.namaProduk : '-',
        s.lineItems && s.lineItems[0] ? s.lineItems[0].quantity : 0,
        formatCurrency(s.totalAmount)
      ])
      
      autoTable(doc, {
        startY: 20,
        head: [['Tanggal Transaksi', 'Nama Produk', 'Jumlah Produk', 'Total Harga (Rp)']],
        body: tableData,
        styles: { fontSize: 10 },
        headStyles: { fillColor: [16, 185, 129] } // matching #10b981
      })
      
      doc.save(`Laporan_Penjualan_${startDate.value}_${endDate.value}.pdf`)
    }

  } catch (error) {
    errorMsg.value = "Gagal memproses file: " + error.message
  } finally {
    isDownloading.value = false
  }
}

// State untuk Sorting
const sortKey = ref('transactionDate') // default sort by transaction date
const sortOrder = ref(-1) // default newest first

const sortBy = (key) => {
  if (sortKey.value === key) {
    sortOrder.value *= -1
  } else {
    sortKey.value = key
    sortOrder.value = 1
  }
}

  // Fitur Daftar Seluruh Penjualan
  const allSales = computed(() => {
    return globalStore.sales
  })
  
  const sortedAllSales = computed(() => {
    return [...allSales.value].sort((a, b) => {
    let valA = a[sortKey.value]
    let valB = b[sortKey.value]
    
    if (sortKey.value === 'transactionDate' || sortKey.value === 'inputDate') {
      valA = new Date(valA).getTime()
      valB = new Date(valB).getTime()
    }
    
    if (typeof valA === 'string') valA = valA.toLowerCase()
    if (typeof valB === 'string') valB = valB.toLowerCase()

    if (valA < valB) return -1 * sortOrder.value
    if (valA > valB) return 1 * sortOrder.value
    return 0
  })
})

const formatDate = (dateString) => {
  const options = { year: 'numeric', month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit' }
  return new Date(dateString).toLocaleDateString('id-ID', options)
}

const formatDateOnly = (dateString) => {
  const options = { year: 'numeric', month: 'short', day: 'numeric' }
  return new Date(dateString).toLocaleDateString('id-ID', options)
}

const formatCurrency = (value) => {
  if (value === undefined || value === null) return ''
  return new Intl.NumberFormat('id-ID', { style: 'currency', currency: 'IDR', minimumFractionDigits: 0 }).format(value)
}

// Modal Bukti
const showProofModal = ref(false)
const proofImageUrl = ref('')

const viewProof = (url) => {
  proofImageUrl.value = url
  showProofModal.value = true
}

const confirmDeleteSale = (id, productName) => {
  if (confirm(`Apakah Anda yakin ingin menghapus data penjualan "${productName}" ini?`)) {
    if (globalStore.deleteSale(id)) {
      alert('Data penjualan berhasil dihapus.')
    }
  }
}
</script>

<style scoped>
/* Premium offline-first styling */
.report-container { 
  max-width: 1000px; 
  margin: 2rem auto; 
  padding: 3rem; 
  background: rgba(255, 255, 255, 0.9); 
  border-radius: 20px; 
  box-shadow: 0 10px 30px -5px rgba(0,0,0,0.05); 
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255,255,255,0.8);
}
.report-container h2 { 
  color: #1e293b; 
  margin-top: 0; 
  margin-bottom: 2rem; 
  border-bottom: 2px solid #f1f5f9; 
  padding-bottom: 1rem; 
  font-size: 2rem;
  font-weight: 700;
}

.top-actions { margin-bottom: 2.5rem; }
.btn-primary-action { 
  background: linear-gradient(135deg, #10b981 0%, #059669 100%); 
  color: white; 
  border: none; 
  padding: 0.8rem 1.75rem; 
  border-radius: 9999px; 
  font-weight: 600; 
  font-size: 1rem; 
  cursor: pointer; 
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1); 
  display: inline-flex; 
  align-items: center; 
  gap: 0.5rem; 
  box-shadow: 0 4px 15px rgba(16, 185, 129, 0.4); 
}
.btn-primary-action:hover { 
  transform: translateY(-2px) scale(1.02); 
  box-shadow: 0 10px 25px rgba(5, 150, 105, 0.5); 
}

.report-section { margin-bottom: 2rem; }
.report-section h3 { margin-top: 0; color: #0f172a; margin-bottom: 1.5rem; font-size: 1.25rem; font-weight: 600; }

.date-filters { display: flex; gap: 1.5rem; margin-bottom: 1.5rem; }
.form-group { display: flex; flex-direction: column; flex: 1; }
label { font-weight: 500; margin-bottom: 0.5rem; color: #475569; font-size: 0.95rem; }
input[type="date"] { 
  padding: 0.85rem; 
  border: 1px solid #cbd5e1; 
  border-radius: 8px; 
  font-size: 1rem; 
  transition: all 0.2s;
  font-family: inherit;
}
input[type="date"]:focus { 
  outline: none; 
  border-color: #6366f1; 
  box-shadow: 0 0 0 4px rgba(99, 102, 241, 0.2); 
}
.filter-note {
  font-size: 0.85rem;
  color: #64748b;
  margin-top: -0.5rem;
  margin-bottom: 1rem;
  text-align: center;
}
.actions { display: flex; gap: 1rem; }
.btn { 
  flex: 1; 
  padding: 0.85rem; 
  border: none; 
  border-radius: 9999px; 
  font-weight: 600; 
  font-size: 1rem; 
  cursor: pointer; 
  color: #fff; 
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}
.excel-btn { background: linear-gradient(135deg, #10b981 0%, #059669 100%); box-shadow: 0 4px 15px rgba(16, 185, 129, 0.3); }
.excel-btn:hover:not(:disabled) { transform: translateY(-2px); box-shadow: 0 8px 20px rgba(5, 150, 105, 0.4); }
.pdf-btn { background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%); box-shadow: 0 4px 15px rgba(239, 68, 68, 0.3); }
.pdf-btn:hover:not(:disabled) { transform: translateY(-2px); box-shadow: 0 8px 20px rgba(220, 38, 38, 0.4); }
.btn:disabled { background: #cbd5e1; box-shadow: none; cursor: not-allowed; transform: none; }
.error-msg { color: #ef4444; margin-top: 1rem; text-align: center; }

/* CSS Tambahan untuk Tabel Penjualan */
.sales-list { margin-top: 3rem; border-top: 1px solid #f1f5f9; padding-top: 2rem; }
.sales-list h3 { color: #334155; margin-bottom: 1.5rem; font-size: 1.25rem; font-weight: 600;}
.empty-state { text-align: center; color: #94a3b8; padding: 3rem; background: #f8fafc; border-radius: 12px; font-style: italic; border: 1px dashed #cbd5e1; }
.sales-table { width: 100%; border-collapse: separate; border-spacing: 0; margin-top: 1rem; }
.sales-table th, .sales-table td { padding: 1.25rem 1rem; text-align: left; border-bottom: 1px solid #f1f5f9; }
.sales-table th { background-color: rgba(241, 245, 249, 0.6); font-weight: 600; color: #475569; font-size: 0.9rem; text-transform: uppercase; letter-spacing: 0.05em; }
.sales-table th:first-child { border-top-left-radius: 12px; }
.sales-table th:last-child { border-top-right-radius: 12px; }
.sales-table th.sortable { cursor: pointer; transition: background-color 0.2s; }
.sales-table th.sortable:hover { background-color: #e2e8f0; }
.sales-table tbody tr { transition: background-color 0.2s; }
.sales-table tbody tr:hover { background-color: #f8fafc; }

.product-thumb { width: 50px; height: 50px; object-fit: cover; border-radius: 4px; border: 1px solid #e2e8f0; }
.no-image { width: 50px; height: 50px; background-color: #f1f5f9; color: #94a3b8; font-size: 0.6rem; display: flex; align-items: center; justify-content: center; border-radius: 4px; text-align: center; }

.btn-action { padding: 0.4rem 0.8rem; border: none; border-radius: 4px; font-weight: 500; font-size: 0.85rem; cursor: pointer; transition: background-color 0.2s; }
.btn-action.view { background-color: #3b82f6; color: white; }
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

.no-proof {
  color: #94a3b8;
  font-size: 0.85rem; }

/* Modal CSS */
/* Modal CSS */
.modal-overlay { position: fixed; top: 0; left: 0; right: 0; bottom: 0; background-color: rgba(15,23,42,0.6); display: flex; align-items: center; justify-content: center; z-index: 1000; backdrop-filter: blur(8px); }
.modal-content { background: white; padding: 2rem; border-radius: 20px; width: 90%; max-width: 550px; max-height: 90vh; overflow-y: auto; text-align: left; box-shadow: 0 25px 50px -12px rgba(0,0,0,0.25); animation: modalFadeIn 0.3s cubic-bezier(0.16, 1, 0.3, 1); }
@keyframes modalFadeIn { from { opacity: 0; transform: translateY(-20px) scale(0.95); } to { opacity: 1; transform: translateY(0) scale(1); } }
.modal-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 1.5rem; border-bottom: 1px solid #f1f5f9; padding-bottom: 1rem; }
.modal-header h3 { margin: 0; color: #1e293b; font-size: 1.25rem; }
.btn-close-modal-icon { background: none; border: none; font-size: 1.5rem; cursor: pointer; color: #94a3b8; line-height: 1; transition: color 0.2s; }
.btn-close-modal-icon:hover { color: #ef4444; }
.proof-img { max-width: 100%; max-height: 60vh; object-fit: contain; border-radius: 12px; margin: 1rem 0; border: 1px solid #f1f5f9; box-shadow: 0 4px 6px rgba(0,0,0,0.05); }
.btn-close-modal { padding: 0.75rem 1.5rem; background-color: transparent; color: #64748b; border: 1px solid #cbd5e1; border-radius: 9999px; font-weight: 600; cursor: pointer; transition: all 0.2s; }
.btn-close-modal:hover { background-color: #f1f5f9; color: #0f172a; }
</style>
