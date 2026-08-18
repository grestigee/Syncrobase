import axios from 'axios';
import router from './router/index.js'; // Asumsikan router diinisialisasi di folder src/router/index.js

// Membuat instance axios custom agar tidak mengganggu axios global secara keseluruhan
const apiClient = axios.create({
  baseURL: '/api',
  headers: {
    'Content-Type': 'application/json'
  }
});

// Request Interceptor: Otomatis menyisipkan JWT Token ke setiap request API Backend
apiClient.interceptors.request.use((config) => {
  const token = sessionStorage.getItem('jwtToken');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
}, (error) => {
  return Promise.reject(error);
});

// Response Interceptor: Global Error Handling (Khusus 401 Unauthorized / Token Expired)
apiClient.interceptors.response.use(
  (response) => {
    // Jika response sukses (HTTP 2xx), teruskan data seperti biasa
    return response;
  },
  (error) => {
    // Memeriksa apakah error yang dikembalikan oleh Spring Boot adalah 401 Unauthorized
    if (error.response && error.response.status === 401) {
      // 1. Hapus token usang yang memicu penolakan server
      sessionStorage.removeItem('jwtToken');
      sessionStorage.removeItem('userRole'); // Bersihkan data sesi lokal lainnya
      
      // 2. Beri peringatan (UX Notification)
      // Di aplikasi berskala besar, ini bisa diganti dengan Toast atau Snackbar library
      alert("Sesi Anda telah habis atau tidak valid. Demi keamanan, silakan login kembali.");
      
      // 3. KRITIS: Redirect cerdas ke /login beserta rute aktifnya
      // Menyimpan path halaman tempat user berada saat ini (misal: /admin/users)
      const currentPath = router.currentRoute.value.fullPath;
      
      // Mencegah infinite loop redirect apabila entah bagaimana user mendapat 401 saat berada di halaman login itu sendiri
      if (currentPath !== '/login') {
        router.push({
          path: '/login',
          query: { redirect: currentPath } // Menghasilkan URL: /login?redirect=/admin/users
        });
      }
    }
    
    // Melemparkan error kembali ke pemanggil agar dapat ditangani secara spesifik oleh UI per-komponen (jika perlu)
    return Promise.reject(error);
  }
);

export default apiClient;
