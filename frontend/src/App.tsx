/**
 * 计算机知识查询软件 — 应用根组件
 *
 * 严格遵循 design.md 第 3.1 节 与 tasks.md T-023/T-032：
 * - 挂载路由
 * - 路由懒加载已在 router/index.tsx 通过 React.lazy 实现
 * - 全局样式入口
 */

import React from 'react'
import Router from './router'

/** 应用根组件 */
export default function App(): React.ReactElement {
  return <Router />
}