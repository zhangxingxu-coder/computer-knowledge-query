/**
 * 计算机知识查询软件 — 空状态引导组件
 *
 * 严格遵循 design.md 第 8.6 节 NFR-06.3：
 * - 统一空状态组件，展示引导文案与操作入口
 * - 替代空白页
 */

import React from 'react'
import { Button, Empty } from 'antd'
import type { EmptyProps } from 'antd'

interface EmptyStateProps {
  /** 引导文案 */
  description?: string
  /** 操作按钮文字 */
  actionText?: string
  /** 操作按钮点击回调 */
  onAction?: () => void
  /** 自定义图标（Ant Design Empty 支持） */
  image?: EmptyProps['image']
  /** 额外内容 */
  extra?: React.ReactNode
}

/**
 * 空状态引导组件
 * 统一替代空白页，展示引导文案与操作入口（NFR-06.3）
 */
export default function EmptyState({
  description = '暂无数据',
  actionText,
  onAction,
  image,
  extra,
}: EmptyStateProps): React.ReactElement {
  return (
    <div style={{ textAlign: 'center', padding: '48px 24px' }}>
      <Empty
        image={image}
        description={
          <span style={{ fontSize: 14, color: 'rgba(0,0,0,0.65)' }}>{description}</span>
        }
      />
      {actionText && onAction && (
        <Button type="primary" onClick={onAction} style={{ marginTop: 16 }}>
          {actionText}
        </Button>
      )}
      {extra && <div style={{ marginTop: 16 }}>{extra}</div>}
    </div>
  )
}