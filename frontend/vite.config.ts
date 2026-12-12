import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// 计算机知识查询软件 — Vite 构建配置
// 严格遵循 design.md 第 2/8 章：React 18 + TypeScript 5 严格模式 + 响应式 + 兼容性
// PWA 采用手动 manifest + sw.js（放 public/），不依赖 vite-plugin-pwa 插件
// 输出格式 IIFE：鸿蒙 7 华为 WebView 不支持 ES module，IIFE 使 script tag 非 type="module"
export default defineConfig({
  base: './',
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
    rollupOptions: {
      output: {
        format: 'i',
        entryFileNames: 'assets/[name].js',
        chunkFileNames: 'assets/[name].js',
        assetFileNames: 'assets/[name][extname]',
      },
    },
  },
})