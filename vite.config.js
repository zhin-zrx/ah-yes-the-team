import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { fileURLToPath, URL } from 'node:url' // 👈 必须引入这个

export default defineConfig({
  plugins: [vue()],
  
  // 👇 新增 resolve 配置，解决 @ 找不到的问题
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  },
  
  server: {
    proxy: {
      // 匹配所有以 /api 开头的请求
      '/api': {
        target: 'http://localhost:8080', // 你的后端运行端口
        changeOrigin: true,
        // 如果后端接口本身没有 /api 前缀，就把下面这行的注释打开
        // rewrite: (path) => path.replace(/^\/api/, '')
      }
    }
  }
})