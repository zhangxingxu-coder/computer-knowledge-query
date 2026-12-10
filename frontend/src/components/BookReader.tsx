/**
 * 计算机知识查询软件 — 自研章节渲染器
 *
 * 严格遵循 design.md 第 4.3 节 FR-03.3/FR-03.6/FR-04.5 与 AS-05：
 * - 基于 HTML/CSS 渲染著作章节正文（AS-05：内容为文本，不支持 PDF/EPUB）
 * - 字号档位 CSS 变量驱动重渲染（FR-03.6 三档）
 * - 关键词高亮 <mark> 标签渲染（FR-04.5）
 * - 接收字号档位与高亮关键词
 */

import React, { useMemo } from 'react'
import type { ChapterContentDTO } from '@/types'
import type { FontSizeLevel } from '@/types'
import { FONT_SIZE_MAP } from '@/store/readingPreferenceStore'
import { sanitizeHtml } from '@/utils/sanitize'

interface BookReaderProps {
  /** 章节内容 */
  chapter?: ChapterContentDTO
  /** 字号档位（FR-03.6） */
  fontSize?: FontSizeLevel
  /** 高亮关键词（FR-04.5） */
  highlightKeyword?: string
  /** 加载状态 */
  loading?: boolean
  /** loading 时展示的骨架屏 */
  skeleton?: React.ReactNode
}

/** 转义正则特殊字符 */
function escapeRegExp(str: string): string {
  return str.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')
}

/**
 * 在 HTML 正文中高亮关键词
 * 注：正文来自后端 ES 高亮片段，此处对正文 HTML 做关键词包裹
 * 为避免破坏 HTML 标签，仅在文本节点上做替换（简化实现：对非标签文本替换）
 */
function highlightInHtml(html: string, keyword: string): string {
  if (!keyword) return html
  const trimmed = keyword.trim()
  if (!trimmed) return html
  // 匹配 > 与 < 之间的文本节点，替换关键词为 <mark>
  const pattern = escapeRegExp(trimmed)
  // 使用 lookahead 确保不在标签内替换
  return html.replace(
    new RegExp(`>([^<]*)(${pattern})([^<]*)<`, 'gi'),
    (_match, before: string, _kw: string, after: string) =>
      `>${before}<mark>${trimmed}</mark>${after}<`,
  )
}

/**
 * 自研章节渲染器
 * 基于 HTML/CSS 渲染著作章节正文（AS-05）
 */
export default function BookReader({
  chapter,
  fontSize = 'medium',
  highlightKeyword,
  loading = false,
  skeleton,
}: BookReaderProps): React.ReactElement {
  const fontSizeCss = FONT_SIZE_MAP[fontSize]

  const processedHtml = useMemo(() => {
    if (!chapter?.正文HTML) return ''
    // 先净化 HTML 去除 XSS 载荷，再做关键词高亮（FR-04.5）
    const clean = sanitizeHtml(chapter.正文HTML)
    if (highlightKeyword) {
      return highlightInHtml(clean, highlightKeyword)
    }
    return clean
  }, [chapter?.正文HTML, highlightKeyword])

  if (loading) {
    return <>{skeleton ?? <div className="book-reader-content skeleton" style={{ height: 400 }} />}</>
  }

  if (!chapter) {
    return (
      <div className="book-reader-content" style={{ padding: 24, textAlign: 'center', color: 'rgba(0,0,0,0.45)' }}>
        请选择章节开始阅读
      </div>
    )
  }

  return (
    <div className="book-reader-content" style={{ padding: '32px 48px' }}>
      {/* 章节标题 */}
      <h2
        style={{
          fontSize: `calc(${fontSizeCss} * 1.4)`,
          textAlign: 'center',
          marginBottom: 24,
          fontWeight: 600,
        }}
      >
        {chapter.章节标题}
      </h2>
      {/* 章节正文（AS-05：文本内容，HTML 渲染） */}
      <div
        className="book-reader-body"
        style={{
          fontSize: fontSizeCss,
          lineHeight: 1.8,
          color: 'rgba(0,0,0,0.88)',
          maxWidth: 900,
          margin: '0 auto',
        }}
        dangerouslySetInnerHTML={{ __html: processedHtml }}
      />
      {/* 高亮片段（design.md 6.3 ChapterContentDTO 高亮片段） */}
      {chapter.高亮片段 && chapter.高亮片段.length > 0 && (
        <div style={{ marginTop: 32, padding: 16, background: '#fffbe6', borderRadius: 6 }}>
          <div style={{ fontWeight: 600, marginBottom: 8, fontSize: 14 }}>高亮片段</div>
          {chapter.高亮片段.map((frag, i) => (
            <p key={i} style={{ fontSize: 13, color: 'rgba(0,0,0,0.65)', margin: '4px 0' }}>
              <mark>{highlightKeyword ?? ''}</mark>
              {frag}
            </p>
          ))}
        </div>
      )}
    </div>
  )
}