import { createApp } from 'vue'
import App from './App.vue'
import router from './router/index.js'

const app = createApp(App)

// Inisialisasi Vue Router
app.use(router)

app.mount('#app')
