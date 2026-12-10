import type { Config } from 'jest'

/**
 * 计算机知识查询软件 — Jest 配置
 * 严格遵循 design.md 第 3.1 节：TypeScript 严格模式，禁止 any
 * 使用 ts-jest 转换，jsdom 环境支撑 React 组件测试
 */
const config: Config = {
  testEnvironment: 'jsdom',
  setupFilesAfterEnv: ['<rootDir>/src/test-setup.ts'],
  // @ 别名映射到 src（与 vite.config.ts 一致）
  moduleNameMapper: {
    '^@/(.*)$': '<rootDir>/src/$1',
  },
  transform: {
    '^.+\\.(ts|tsx)$': ['ts-jest', { diagnostics: false }],
  },
  testMatch: ['**/*.test.ts', '**/*.test.tsx'],
  moduleFileExtensions: ['ts', 'tsx', 'js', 'json'],
  // 全局测试超时
  testTimeout: 10000,
}

export default config