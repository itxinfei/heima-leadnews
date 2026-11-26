import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import './theme.css'
// WM-F09：接入 DESIGN.md 的 token 与 Element Plus 桥接（放在 theme.css 之后，保持存量主色不变）
import './tokens.css'
import './theme/lib-bridge.css'
import App from './App.vue'
import router from './router'

createApp(App).use(createPinia()).use(router).use(ElementPlus).mount('#app')
