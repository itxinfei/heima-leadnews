import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'

// 自媒体端接口全部归属 xftt-media(:9006)；dev 直连后端服务。
// 地址可用 .env.local 覆盖：VITE_MEDIA_URL，默认 http://localhost:9006
// 统一网关路由配置好后可把默认值改回 :10000。
export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), '')
  const media = env.VITE_MEDIA_URL || 'http://localhost:9006'
  return {
    plugins: [vue()],
    server: {
      port: 8081,
      proxy: {
        '/api/v1/media': { target: media, changeOrigin: true },
        '/api/v1/channel': { target: media, changeOrigin: true },
        '/api/v1/statistics': { target: media, changeOrigin: true },
        '/login': { target: media, changeOrigin: true },
      },
    },
  }
})
