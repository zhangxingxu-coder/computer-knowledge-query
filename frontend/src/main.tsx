
import React from 'react'
import ReactDOM from 'react-dom/client'
import { HashRouter } from 'react-router-dom'
import { ConfigProvider } from 'antd'
import { StyleProvider } from '@ant-design/cssinjs'
import zhCN from 'antd/lib/locale/zh_CN'
import App from './App'
import './styles/global.css'

// 计算机知识查询软件 — 应用入口
// 严格遵循 design.md 第 3.1/2 章：React 18 + TypeScript 5 严格模式
// StyleProvider container=document.body: antd v5 CSS-in-JS 运行时把 <style> 注入
// 默认 document.head，但 Capacitor serve 链剥离 <head> → 样式丢失致布局错乱；
// 指定 container 为 body 使 <style> tag 进入 <body>，绕过 serve 链剥离。
ReactDOM.createRoot(document.getElementById('root')!).render(
  <React.StrictMode>
    <StyleProvider container={document.body}>
      <ConfigProvider locale={zhCN}>
        <HashRouter>
          <App />
        </HashRouter>
      </ConfigProvider>
    </StyleProvider>
  </React.StrictMode>,
)