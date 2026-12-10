/**
 * 计算机知识查询软件 — 骨架屏组件
 *
 * 严格遵循 design.md 8.1 节 NFR-01.2：前端骨架屏提升首屏感知性能
 */

import React from 'react'

interface SkeletonProps {
  /** 骨架类型：page 整页 / block 区块 / line 文本行 */
  type?: 'page' | 'block' | 'line'
  /** 行数（type=line 时生效） */
  lines?: number
}

/**
 * 骨架屏组件
 * 在数据加载时展示占位，提升首屏感知性能（NFR-01.2）
 */
export default function Skeleton({ type = 'block', lines = 3 }: SkeletonProps): React.ReactElement {
  if (type === 'page') {
    return (
      <div className="skeleton-page" style={{ padding: 24 }}>
        <div className="skeleton" style={{ height: 48, width: 300, marginBottom: 24 }} />
        <div className="skeleton" style={{ height: 200, marginBottom: 16 }} />
        {Array.from({ length: lines }).map((_, i) => (
          <div
            key={i}
            className="skeleton"
            style={{ height: 24, marginBottom: 12, width: `${90 - i * 8}%` }}
          />
        ))}
      </div>
    )
  }

  if (type === 'line') {
    return (
      <>
        {Array.from({ length: lines }).map((_, i) => (
          <div
            key={i}
            className="skeleton"
            style={{ height: 20, marginBottom: 12, width: `${95 - i * 10}%` }}
          />
        ))}
      </>
    )
  }

  // type === 'block'
  return <div className="skeleton" style={{ height: 200 }} />
}