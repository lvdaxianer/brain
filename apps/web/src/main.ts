import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './router'
import { useAuthStore } from './stores/auth'
import naive from 'naive-ui'
import './styles/main.scss'

const app = createApp(App)

const pinia = createPinia()
app.use(pinia)
app.use(naive)

// Initialize auth from localStorage before router guards run
const authStore = useAuthStore()
authStore.initFromStorage()

app.use(router)

app.mount('#app')