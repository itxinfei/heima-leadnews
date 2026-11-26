import { createSSRApp } from 'vue'
import { createPinia } from 'pinia'
// 设计 token 全局注入：唯一取值来源，组件样式一律 var() 引用
import './tokens.css'
import App from './App.vue'

export function createApp() {
  const app = createSSRApp(App)
  app.use(createPinia())
  return { app }
}
