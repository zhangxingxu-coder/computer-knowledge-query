/**
 * 计算机知识查询软件 — 字号调节控件
 *
 * 严格遵循 design.md 第 4.3 节 FR-03.6：
 * - 三档：小/中/大
 * - 前端 CSS 变量驱动重渲染
 * - localStorage 持久化跨会话保留（T-030 readingPreferenceStore）
 */

import React from 'react'
import { Segmented, Tooltip } from 'antd'
import type { SegmentedProps } from 'antd'
import { FontSizeOutlined } from '@ant-design/icons'
import { useReadingPreferenceStore } from '@/store/readingPreferenceStore'
import type { FontSizeLevel } from '@/types'

interface FontSizeControlProps {
  /** 覆盖默认字号档位（用于阅读器受控模式） */
  value?: FontSizeLevel
  /** 字号变化回调 */
  onChange?: (level: FontSizeLevel) => void
  /** 尺寸 */
  size?: SegmentedProps['size']
  /** 是否显示标签 */
  showLabel?: boolean
}

/** 字号档位显示标签 */
const LEVEL_LABELS: Record<FontSizeLevel, string> = {
  small: '小',
  medium: '中',
  large: '大',
}

/**
 * 字号调节控件
 * 三档（小/中/大），CSS 变量驱动重渲染（FR-03.6）
 */
export default function FontSizeControl({
  value,
  onChange,
  size = 'middle',
  showLabel = true,
}: FontSizeControlProps): React.ReactElement {
  const store = useReadingPreferenceStore()
  const current = value ?? store.preference.字号档位

  const handleChange: SegmentedProps['onChange'] = (val) => {
    const level = val as FontSizeLevel
    if (onChange) {
      onChange(level)
    } else {
      // 默认写入 store（localStorage 持久化，跨会话保留）
      store.setFontSize(level)
    }
  }

  return (
    <Tooltip title="调节阅读字号（小/中/大）">
      <span style={{ display: 'inline-flex', alignItems: 'center', gap: 8 }}>
        {showLabel && <FontSizeOutlined style={{ color: 'rgba(0,0,0,0.65)' }} />}
        <Segmented<FontSizeLevel>
          size={size}
          options={([
            'small',
            'medium',
            'large',
          ] as FontSizeLevel[]).map((level) => ({
            label: LEVEL_LABELS[level],
            value: level,
          }))}
          value={current}
          onChange={handleChange}
        />
      </span>
    </Tooltip>
  )
}