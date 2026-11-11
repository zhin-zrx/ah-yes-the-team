import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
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