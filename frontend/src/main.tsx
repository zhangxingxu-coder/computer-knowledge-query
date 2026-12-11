document.getElementById("root").innerHTML="JS_STARTED"
document.getElementById("root").innerHTML="JS_STARTED"
import React from 'react'
import ReactDOM from 'react-dom/client'
import { HashRouter } from 'react-router-dom'
import { ConfigProvider } from 'antd'
import zhCN from 'antd/lib/locale/zh_CN'
import App from './App'
import './styles/global.css'

// 计算机知识查询软件 — 应用入口
// 严格遵循 design.md 第 3.1/2 章：React 18 + TypeScript 5 严格模式
ReactDOM.createRoot(document.getElementById('root')!).render(
  <React.StrictMode>
    <ConfigProvider locale={zhCN}>
      <HashRouter>
        <App />
      </HashRouter>
    </ConfigProvider>
  </React.StrictMode>,
)