import { defineConfig } from 'vite'
import uni from '@dcloudio/vite-plugin-uni'

export default defineConfig({
  plugins: [uni()],
  server: {
        proxy: {
          // 请求统一走网关 10000，与生产路径 /{service}/api/{version}/... 一致
          '/xftt-': {
            target: 'http://localhost:10000',
            changeOrigin: true,
          },
          '/api': {
        target: 'http://localhost:10000',
        changeOrigin: true,
      },
    },
  },
})
