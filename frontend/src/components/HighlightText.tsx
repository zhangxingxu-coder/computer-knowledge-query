/**
 * 计算机知识查询软件 — 高亮文本渲染器
 *
 * 严格遵循 design.md 第 3.1/4.5 节 FR-04.5：
 * - 使用 <mark> 标签包裹关键词
 * - 支持多关键词高亮
 * - 防 XSS：转义 HTML 后再包裹 mark（NFR-03 安全：前端输出编码）
 */

import React, { useMemo } from 'react'

interface HighlightTextProps {
  /** 原始文本 */
  text: string
  /** 高亮关键词（支持多个，以 | 分隔或数组） */
  keywords?: string | string[]
  /** 是否转义 HTML（默认 true，防 XSS） */
  escapeHtml?: boolean
}

/** HTML 实体转义（NFR-03 前端输出编码防 XSS） */
function escapeHtml(raw: string): string {
  return raw
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#39;')
}

/** 转义正则特殊字符 */
function escapeRegExp(str: string): string {
  return str.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')
}

/**
 * 高亮文本渲染器
 * 将关键词用 <mark> 标签包裹渲染
 */
export default function HighlightText({
  text,
  keywords,
  escapeHtml = true,
}: HighlightTextProps): React.ReactElement {
  const safeText = useMemo(() => {
    if (!text) return ''
    return escapeHtml ? escapeHtml(text) : text
  }, [text, escapeHtml])

  const normalizedKeywords = useMemo<string[]>(() => {
    if (!keywords) return []
    const arr = Array.isArray(keywords) ? keywords : keywords.split('|')
    return arr
      .map((k) => k.trim())
      .filter((k): k is string => k.length > 0)
  }, [keywords])

  const html = useMemo(() => {
    if (!text || normalizedKeywords.length === 0) return safeText
    // 构建正则：匹配任一关键词（已转义）
    const pattern = normalizedKeywords.map(escapeRegExp).join('|')
    const regex = new RegExp(`(${pattern})`, 'gi')
    // 在已转义的文本上替换（关键词本身不含 HTML 特殊字符，安全）
    return safeText.replace(regex, '<mark>$1</mark>')
  }, [safeText, normalizedKeywords])

  return <span dangerouslySetInnerHTML={{ __html: html }} />
}