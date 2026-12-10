/**
 * 计算机知识查询软件 — Jest 初始化配置
 *
 * 在所有测试文件执行前加载：
 * - 注册 @testing-library/jest-dom 自定义断言（toBeInTheDocument 等）
 * - 提供 jsdom 环境下 localStorage / window 等浏览器全局对象
 */
import '@testing-library/jest-dom'

// 全局测试辅助：重置 localStorage，保证测试隔离
beforeEach(() => {
  localStorage.clear()
})