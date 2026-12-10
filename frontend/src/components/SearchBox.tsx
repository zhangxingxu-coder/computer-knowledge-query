/**
 * 计算机知识查询软件 — 搜索框组件
 *
 * 严格遵循 design.md 第 3.1 节 与 FR-04.1：
 * - 关键词输入与提交
 * - 支持回车提交与按钮提交
 * - 支持搜索历史联想（最近 10 条，FR-04.8）
 */

import React, { useState, useMemo } from 'react'
import { Input, AutoComplete } from 'antd'
import type { AutoCompleteProps } from 'antd'
import { SearchOutlined, HistoryOutlined } from '@ant-design/icons'
import { useSearchHistoryStore } from '@/store/searchHistoryStore'
import { useNavigate } from 'react-router-dom'

interface SearchBoxProps {
  /** 初始关键词 */
  defaultValue?: string
  /** 占位提示 */
  placeholder?: string
  /** 搜索提交回调（覆盖默认跳转行为） */
  onSearch?: (keyword: string) => void
  /** 宽度 */
  className?: string
  /** 样式 */
  style?: React.CSSProperties
  /** 是否自动聚焦 */
  autoFocus?: boolean
}

/**
 * 搜索框组件
 * 关键词输入与提交，支持搜索历史联想（FR-04.1/FR-04.8）
 */
export default function SearchBox({
  defaultValue = '',
  placeholder = '搜索知识点/课程/著作章节',
  onSearch,
  style,
  autoFocus = false,
}: SearchBoxProps): React.ReactElement {
  const navigate = useNavigate()
  const { history, addKeyword } = useSearchHistoryStore()
  const [value, setValue] = useState(defaultValue)

  /** 搜索历史作为联想选项（最近 10 条，FR-04.8） */
  const options: AutoCompleteProps['options'] = useMemo(
    () =>
      history.slice(0, 10).map((h) => ({
        value: h.关键词,
        label: (
          <span style={{ display: 'flex', alignItems: 'center' }}>
            <HistoryOutlined style={{ marginRight: 8, color: 'rgba(0,0,0,0.45)' }} />
            {h.关键词}
          </span>
        ),
      })),
    [history],
  )

  /** 提交搜索 */
  const handleSubmit = (keyword: string): void => {
    const trimmed = keyword.trim()
    if (!trimmed) return
    // 记录搜索历史（去重，最近 10 条）
    addKeyword(trimmed)
    if (onSearch) {
      onSearch(trimmed)
    } else {
      // 默认跳转搜索结果页（NFR-06.1 搜索直达 1 步）
      navigate(`/search?q=${encodeURIComponent(trimmed)}`)
    }
  }

  return (
    <AutoComplete
      options={options}
      style={{ width: 320, ...style }}
      onSelect={(val) => handleSubmit(val)}
    >
      <Input
        value={value}
        onChange={(e) => setValue(e.target.value)}
        onKeyDown={(e) => {
          if (e.key === 'Enter') handleSubmit(value)
        }}
        placeholder={placeholder}
        allowClear
        autoFocus={autoFocus}
        suffix={
          <SearchOutlined
            onClick={() => handleSubmit(value)}
            style={{ cursor: 'pointer', color: 'rgba(0,0,0,0.45)' }}
          />
        }
      />
    </AutoComplete>
  )
}