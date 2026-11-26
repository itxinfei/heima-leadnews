import { defineConfig, loadEnv } from 'vite'
import uni from '@dcloudio/vite-plugin-uni'

// 统一走网关 10000：请求路径 /{service}/api/{version}/... 与生产一致。
// 地址可用 .env.local 覆盖：VITE_GATEWAY_URL，默认 http://localhost:10000
export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), '')
  const gateway = env.VITE_GATEWAY_URL || 'http://localhost:10000'
  return {
    plugins: [uni()],
    server: {
      proxy: {
        '/xftt-': {
          target: gateway,
          changeOrigin: true,
        },
        '/api': {
          target: gateway,
          changeOrigin: true,
        },
      },
    },
  }
})
