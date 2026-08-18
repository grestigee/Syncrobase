import { reactive } from 'vue'
import axios from 'axios'

export const globalStore = reactive({
  products: [],
  sales: [],
  isLoading: false,
  error: null,

  async fetchProducts() {
    this.isLoading = true
    this.error = null
    try {
      const response = await axios.get('/api/products')
      this.products = response.data
    } catch (err) {
      console.error("Error fetching products:", err)
      this.error = "Gagal memuat daftar produk."
    } finally {
      this.isLoading = false
    }
  },

  async fetchSales() {
    this.isLoading = true
    this.error = null
    try {
      const response = await axios.get('/api/sales')
      this.sales = response.data
    } catch (err) {
      console.error("Error fetching sales:", err)
      this.error = "Gagal memuat riwayat penjualan."
    } finally {
      this.isLoading = false
    }
  },

  // Metode untuk mengedit produk
  async updateProduct(updatedProduct) {
    try {
      const response = await axios.put(`/api/products/${updatedProduct.id}`, updatedProduct)
      const index = this.products.findIndex(p => p.id === updatedProduct.id)
      if (index !== -1) {
        this.products[index] = response.data
      }
      return true
    } catch (err) {
      console.error("Error updating product:", err)
      return false
    }
  },

  async updateProductWithImage(id, formData) {
    try {
      const response = await axios.put(`/api/products/${id}/image`, formData, {
        headers: { 'Content-Type': 'multipart/form-data' }
      })
      const index = this.products.findIndex(p => p.id === id)
      if (index !== -1) {
        this.products[index] = response.data
      }
      return true
    } catch (err) {
      console.error("Error updating product with image:", err)
      return false
    }
  },

  // Metode untuk menghapus produk
  async deleteProduct(id) {
    try {
      await axios.delete(`/api/products/${id}`)
      const index = this.products.findIndex(p => p.id === id)
      if (index !== -1) {
        this.products.splice(index, 1)
      }
      return true
    } catch (err) {
      console.error("Error deleting product:", err)
      return false
    }
  },

  // Metode untuk mengurangi stok (local fallback if needed)
  deductStock(productId, quantity) {
    const product = this.products.find(p => p.id === productId)
    if (product) {
      if (product.jumlahStok >= quantity) {
        product.jumlahStok -= quantity
        return true
      }
      return false
    }
    return false
  },

  // Metode untuk menambah penjualan dipanggil dari SalesForm,
  // tapi sebenarnya API yg memproses. Kita bisa cukup refresh data.
  async addSale(formData) {
    try {
      await axios.post('/api/sales', formData, {
        headers: { 'Content-Type': 'multipart/form-data' }
      })
      await this.fetchProducts()
      await this.fetchSales()
      return true
    } catch (err) {
      console.error("Error adding sale:", err)
      return false
    }
  },

  // Metode untuk menghapus penjualan
  async deleteSale(id) {
    try {
      await axios.delete(`/api/sales/${id}`)
      const index = this.sales.findIndex(s => s.id === id)
      if (index !== -1) {
        this.sales.splice(index, 1)
      }
      // Hapus penjualan juga memulihkan stok, jadi tarik ulang produk
      await this.fetchProducts()
      return true
    } catch (err) {
      console.error("Error deleting sale:", err)
      return false
    }
  }
})
