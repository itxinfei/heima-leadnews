import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'

// dev 直连后端服务，地址可用 .env.local 覆盖（默认取本机服务端口）：
//   VITE_MEDIA_URL  默认 http://localhost:9006
//   VITE_ADMIN_URL  默认 http://localhost:9007
// 频道管理走 media 的 /api/v1/channel/channels（返回完整 AdChannel 列表），
// 必须用更具体的路径命中 media，避免与 article 的 /api/v1/channel/list 混淆。
export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), '')
  const media = env.VITE_MEDIA_URL || 'http://localhost:9006'
  const admin = env.VITE_ADMIN_URL || 'http://localhost:9007'
  return {
    plugins: [vue()],
    server: {
      port: 8082,
      proxy: {
        '/api/v1/channel/channels': { target: media, changeOrigin: true },
        '/api/v1/admin': { target: admin, changeOrigin: true },
        '/login': { target: admin, changeOrigin: true },
      },
    },
  }
})
