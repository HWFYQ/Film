import { createApp } from 'vue'
import router from './router'
import App from './App.vue'
import './styles/admin.css'
import '@fortawesome/fontawesome-free/css/all.min.css'

const app = createApp(App)

app.use(router)
app.mount('#app')