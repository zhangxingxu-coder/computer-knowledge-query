/**
 * 计算机知识查询软件 — 筛选器组件
 *
 * 严格遵循 design.md 第 4.4 节 FR-04.3：
 * - 内容类型分面筛选：知识点/课程/著作章节
 * - 支持多维度筛选（领域/课程/著作）
 */

import React from 'react'
import { Checkbox, Tag, Space, Tooltip } from 'antd'
import type { CheckboxValueType } from 'antd/es/checkbox/Group'
import type { SearchContentType } from '@/types'

interface FilterPanelProps {
  /** 内容类型筛选（FR-04.3） */
  typeFilter?: SearchContentType[]
  /** 类型筛选变化回调 */
  onTypeChange?: (types: SearchContentType[]) => void
  /** 领域选项 */
  domainOptions?: { label: string; value: string }[]
  /** 当前领域筛选值 */
  domainFilter?: string[]
  /** 领域筛选变化回调 */
  onDomainChange?: (ids: string[]) => void
  /** 标题 */
  title?: string
}

/** 内容类型标签映射（FR-04.3 知识点/课程/著作章节） */
const TYPE_LABELS: Record<SearchContentType, string> = {
  knowledge_point: '知识点',
  course: '课程',
  book_chapter: '著作章节',
}

const TYPE_COLORS: Record<SearchContentType, string> = {
  knowledge_point: 'blue',
  course: 'green',
  book_chapter: 'purple',
}

/**
 * 筛选器组件
 * 内容类型分面筛选（FR-04.3）+ 领域筛选
 */
export default function FilterPanel({
  typeFilter,
  onTypeChange,
  domainOptions = [],
  domainFilter,
  onDomainChange,
  title = '筛选',
}: FilterPanelProps): React.ReactElement {
  return (
    <div style={{ padding: 16, background: '#fff', borderRadius: 6, marginBottom: 16 }}>
      <div style={{ fontWeight: 600, marginBottom: 12, fontSize: 14 }}>{title}</div>

      {/* 内容类型分面筛选（FR-04.3） */}
      <div style={{ marginBottom: 16 }}>
        <div style={{ fontSize: 13, color: 'rgba(0,0,0,0.65)', marginBottom: 8 }}>
          内容类型
        </div>
        <Checkbox.Group
          options={Object.entries(TYPE_LABELS).map(([value, label]) => ({
            label: (
              <Tag color={TYPE_COLORS[value as SearchContentType]} bordered={false}>
                {label}
              </Tag>
            ),
            value,
          }))}
          value={typeFilter ?? []}
          onChange={(checked: CheckboxValueType[]) =>
            onTypeChange?.(checked as SearchContentType[])
          }
        />
      </div>

      {/* 领域筛选 */}
      {domainOptions.length > 0 && (
        <div>
          <div style={{ fontSize: 13, color: 'rgba(0,0,0,0.65)', marginBottom: 8 }}>
            领域分类
          </div>
          <Space wrap>
            {domainOptions.map((opt) => (
              <Tooltip key={opt.value} title={opt.label}>
                <Tag
                  color={domainFilter?.includes(opt.value) ? '#1677ff' : 'default'}
                  style={{ cursor: 'pointer' }}
                  onClick={() => {
                    const current = domainFilter ?? []
                    const next = current.includes(opt.value)
                      ? current.filter((v) => v !== opt.value)
                      : [...current, opt.value]
                    onDomainChange?.(next)
                  }}
                >
                  {opt.label}
                </Tag>
              </Tooltip>
            ))}
          </Space>
        </div>
      )}
    </div>
  )
}