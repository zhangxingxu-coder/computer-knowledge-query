import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'
import autoprefixer from 'autoprefixer'

// 计算机知识查询软件 — Vite 构建配置
// 严格遵循 design.md 第 2/8 章：React 18 + TypeScript 5 严格模式 + 响应式 + 兼容性
// PWA 采用手动 manifest + sw.js（放 public/），不依赖 vite-plugin-pwa 插件
export default defineConfig({
  base: '/',
  plugins: [react()],
  resolve: {
    alias: {
      '@': '/src',
    },
  },
  server: {
    port: 5173,
    host: true,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
    },
  },
  build: {
    outDir: 'dist',
    target: 'es2018',
    minify: 'esbuild',
    sourcemap: false,
    chunkSizeWarningLimit: 1500,
  },
  css: {
    postcss: {
      plugins: [
        autoprefixer({
          overrideBrowserslist: [
            'Chrome >= 2 last 2 major versions',
            'Edge >= 2 last 2 major versions',
            'Firefox >= 2 last 2 major versions',
            'Safari >= 2 last 2 major versions',
            'iOS >= 15',
          ],
        }),
      ],
    },
  },
})