import { fileURLToPath, URL } from 'node:url'

import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import vueDevTools from 'vite-plugin-vue-devtools'

// https://vite.dev/config/
export default defineConfig({
  // 核心：Hybrid 打包必须用相对路径。
  // Android WebView 以 file:///android_asset/index.html 加载本地资源，
  // 若保持默认的绝对路径 /assets/xxx.js，在 file:// 协议下会解析成
  // file:///assets/xxx.js 导致资源 404 白屏。
  base: './',
  plugins: [
    vue(),
    vueDevTools(),
  ],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url)),
    },
  },
})
