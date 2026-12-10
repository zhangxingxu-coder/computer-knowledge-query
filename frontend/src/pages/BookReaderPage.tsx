/**
 * 计算机知识查询软件 — 著作阅读页
 *
 * 严格遵循 design.md 第 6.2.3 节 与 FR-03.2~FR-03.8：
 * - 著作信息展示（书名/作者/简介/领域分类/目录）（FR-03.2）
 * - 自研 BookReader 章节渲染器（FR-03.3）
 * - 可折叠目录树点击跳转（FR-03.4）
 * - 阅读进度记录与恢复（FR-03.5，调用 PUT/GET /api/v1/reading-progress/{bookId}）
 * - 字号调节三档（FR-03.6，readingPreferenceStore localStorage 持久化）
 * - 关键词高亮渲染（FR-04.5）
 * - 不存在著作/章节处理（FR-03.7/FR-03.8）
 */

import React, { useEffect, useState, useCallback, useMemo } from 'react'
import { useParams, useNavigate, useSearchParams, Link } from 'react-router-dom'
import { Card, Typography, Row, Col, Button, Tooltip, message, Tag, Space } from 'antd'
import type { DataNode } from 'antd/es/tree'
import {
  BookOutlined,
  ArrowLeftOutlined,
  FontSizeOutlined,
  ReadOutlined,

} from '@ant-design/icons'
import Skeleton from '@/components/Skeleton'
import EmptyState from '@/components/EmptyState'
import Breadcrumb from '@/components/Breadcrumb'
import BookReader from '@/components/BookReader'
import FontSizeControl from '@/components/FontSizeControl'
import CatalogTree from '@/components/CatalogTree'
import { fetchBookDetail, fetchChapterContent, fetchReadingProgress, updateReadingProgress } from '@/api/bookApi'
import { useReadingPreferenceStore } from '@/store/readingPreferenceStore'
import { useSessionStore } from '@/store/sessionStore'
import type { BookDetailDTO, ChapterContentDTO, BookCatalogNode, FontSizeLevel } from '@/types'

const { Title, Text, Paragraph } = Typography


/** 将 BookCatalogNode 递归转换为 DataNode */
function catalogToDataNodes(nodes: BookCatalogNode[]): DataNode[] {
  return nodes.map((node) => ({
    key: node.章节标识,
    title: node.章节标题,
    children:
      node.子章节 && node.子章节.length > 0 ? catalogToDataNodes(node.子章节) : undefined,
  }))
}

/** 扁平化目录树，获取所有章节 ID 用于上/下一章导航 */
function flattenChapters(nodes: BookCatalogNode[]): string[] {
  const result: string[] = []
  const walk = (list: BookCatalogNode[]): void => {
    for (const node of list) {
      result.push(node.章节标识)
      if (node.子章节 && node.子章节.length > 0) {
        walk(node.子章节)
      }
    }
  }
  walk(nodes)
  return result
}

/** 著作阅读页（FR-03.2~FR-03.8） */
export default function BookReaderPage(): React.ReactElement {
  const { bookId = '', chapterId } = useParams<{ bookId: string; chapterId?: string }>()
  const navigate = useNavigate()
  const [searchParams] = useSearchParams()
  const highlightKeyword = searchParams.get('q') ?? undefined

  const session = useSessionStore((s) => s.session)
  const { preference, setProgress, getProgress } = useReadingPreferenceStore()
  const fontSizeLevel = preference.字号档位

  const [bookDetail, setBookDetail] = useState<BookDetailDTO | null>(null)
  const [chapter, setChapter] = useState<ChapterContentDTO | null>(null)
  const [loading, setLoading] = useState(true)
  const [chapterLoading, setChapterLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [notFound, setNotFound] = useState(false)
  const [chapterNotFound, setChapterNotFound] = useState(false)

  const treeData = useMemo<DataNode[]>(
    () => (bookDetail ? catalogToDataNodes(bookDetail.目录树) : []),
    [bookDetail],
  )
  const allChapterIds = useMemo<string[]>(
    () => (bookDetail ? flattenChapters(bookDetail.目录树) : []),
    [bookDetail],
  )

  /** 加载著作详情 */
  const loadBookDetail = useCallback(() => {
    setLoading(true)
    setError(null)
    setNotFound(false)
    fetchBookDetail(bookId)
      .then((data) => {
        setBookDetail(data)
        // 决定初始章节：
        // 1. URL 中的 chapterId
        // 2. 已登录时查询阅读进度（FR-03.5）
        // 3. 本地进度缓存
        // 4. 目录首章
        let targetChapter = chapterId ?? ''
        if (!targetChapter && session.token) {
          // 已登录：查询后端阅读进度
          return fetchReadingProgress(bookId)
            .then((progress) => {
              targetChapter = progress.最后章节标识
              if (!targetChapter && allChapterIds.length > 0) {
                targetChapter = allChapterIds[0] ?? ''
              }
              return { data, targetChapter }
            })
            .catch(() => {
              // 进度查询失败（无记录等），使用本地缓存或首章
              targetChapter = getProgress(bookId) ?? (allChapterIds.length > 0 ? (allChapterIds[0] ?? '') : '')
              return { data, targetChapter }
            })
        }
        if (!targetChapter) {
          targetChapter = getProgress(bookId) ?? (allChapterIds.length > 0 ? (allChapterIds[0] ?? '') : '')
        }
        return { data, targetChapter }
      })
      .then(({ data, targetChapter }) => {
        // 注意：此处 allChapterIds 是 useMemo 计算的，但 data 是新加载的
        // 重新基于 data 计算首章
        const ids = flattenChapters(data.目录树)
        let finalChapter = targetChapter
        if (!finalChapter && ids.length > 0) {
          finalChapter = ids[0] ?? ''
        }
        setBookDetail(data)
        setLoading(false)
        if (finalChapter) {
          loadChapter(finalChapter)
        }
      })
      .catch((err: Error) => {
        if (err.message.includes('404') || err.message.includes('不存在')) {
          setNotFound(true)
        } else {
          setError(err.message)
        }
        setLoading(false)
      })
  }, [bookId, chapterId, session.token, getProgress])

  /** 加载章节内容 */
  const loadChapter = useCallback(
    (targetChapterId: string) => {
      setChapterLoading(true)
      setChapterNotFound(false)
      fetchChapterContent(bookId, targetChapterId, highlightKeyword)
        .then((data) => {
          setChapter(data)
          setChapterLoading(false)
          // 记录阅读进度（FR-03.5）
          setProgress(bookId, targetChapterId)
          if (session.token) {
            updateReadingProgress(bookId, { 最后章节标识: targetChapterId }).catch(() => {
              // 进度记录失败不阻塞阅读
            })
          }
        })
        .catch((err: Error) => {
          if (err.message.includes('404') || err.message.includes('不存在')) {
            setChapterNotFound(true)
          } else {
            message.error(`章节加载失败：${err.message}`)
          }
          setChapterLoading(false)
        })
    },
    [bookId, highlightKeyword, session.token, setProgress],
  )

  useEffect(() => {
    loadBookDetail()
  }, [loadBookDetail])

  /** 目录树点击跳转（FR-03.4） */
  const handleTreeSelect = (keys: string[]): void => {
    if (keys.length === 0) return
    const targetChapterId = keys[0]
    if (targetChapterId === undefined) return
    // URL 跳转（保留高亮关键词）
    const search = highlightKeyword ? `?q=${encodeURIComponent(highlightKeyword)}` : ''
    navigate(`/books/${bookId}/chapters/${targetChapterId}${search}`)
    loadChapter(targetChapterId)
  }

  /** 上一章/下一章 */
  const goPrevNext = (delta: number): void => {
    if (!chapter || allChapterIds.length === 0) return
    const currentIndex = allChapterIds.indexOf(chapter.章节标识)
    const nextIndex = currentIndex + delta
    if (nextIndex < 0 || nextIndex >= allChapterIds.length) return
    const targetChapterId = allChapterIds[nextIndex]
    if (targetChapterId === undefined) return
    const search = highlightKeyword ? `?q=${encodeURIComponent(highlightKeyword)}` : ''
    navigate(`/books/${bookId}/chapters/${targetChapterId}${search}`)
    loadChapter(targetChapterId)
  }

  const currentChapterIndex = chapter ? allChapterIds.indexOf(chapter.章节标识) : -1

  const breadcrumbItems = [
    { title: '首页', path: '/' },
    { title: '著作阅读', path: '/books' },
    { title: bookDetail?.著作信息.书名 ?? '著作' },
    { title: chapter?.章节标题 ?? '章节' },
  ]

  if (loading) {
    return (
      <div>
        <Breadcrumb items={breadcrumbItems} />
        <Skeleton type="page" />
      </div>
    )
  }

  if (notFound) {
    return (
      <div>
        <Breadcrumb items={breadcrumbItems} />
        <EmptyState
          description="著作不存在（FR-03.7）"
          actionText="返回著作列表"
          onAction={() => navigate('/books')}
        />
      </div>
    )
  }

  if (error) {
    return (
      <div>
        <Breadcrumb items={breadcrumbItems} />
        <EmptyState
          description={`加载失败：${error}`}
          actionText="重试"
          onAction={loadBookDetail}
        />
      </div>
    )
  }

  return (
    <div>
      <Breadcrumb items={breadcrumbItems} />

      <Row gutter={[16, 16]}>
        {/* 左侧：著作信息 + 目录树 + 字号调节 */}
        <Col xs={24} md={6}>
          <Card
            title={
              <Space>
                <BookOutlined />
                <span style={{ fontSize: 15 }}>{bookDetail?.著作信息.书名}</span>
              </Space>
            }
            extra={
              <Link to="/books">
                <Button type="text" size="small" icon={<ArrowLeftOutlined />} />
              </Link>
            }
          >
            {/* 著作信息（FR-03.2） */}
            <div style={{ marginBottom: 16 }}>
              <Text strong>作者：</Text>
              <Text>{bookDetail?.著作信息.作者}</Text>
            </div>
            <div style={{ marginBottom: 16 }}>
              <Text strong>领域分类：</Text>
              <Text>{bookDetail?.著作信息.领域分类名称}</Text>
            </div>
            <div style={{ marginBottom: 16 }}>
              <Text strong>简介：</Text>
              <Paragraph type="secondary" style={{ fontSize: 12, margin: '4px 0 0' }}>
                {bookDetail?.著作信息.简介}
              </Paragraph>
            </div>

            {/* 字号调节控件（FR-03.6） */}
            <div style={{ marginBottom: 16, padding: '8px 0', borderTop: '1px solid #f0f0f0' }}>
              <Text strong style={{ fontSize: 13, display: 'block', marginBottom: 8 }}>
                <FontSizeOutlined /> 字号调节（FR-03.6 三档）
              </Text>
              <FontSizeControl size="small" showLabel={false} />
              <div style={{ marginTop: 8, fontSize: 12, color: 'rgba(0,0,0,0.45)' }}>
                当前档位：{fontSizeLevel === 'small' ? '小' : fontSizeLevel === 'medium' ? '中' : '大'}
                <span style={{ marginLeft: 8 }}>
                  （localStorage 持久化，跨会话保留）
                </span>
              </div>
            </div>

            {/* 可折叠目录树（FR-03.4） */}
            <div style={{ borderTop: '1px solid #f0f0f0', paddingTop: 12 }}>
              <Text strong style={{ fontSize: 13, display: 'block', marginBottom: 8 }}>
                目录导航（FR-03.4 可折叠）
              </Text>
              {treeData.length > 0 ? (
                <CatalogTree
                  treeData={treeData}
                  onSelectPath={(key) => `/books/${bookId}/chapters/${key}`}
                  selectedKey={chapter?.章节标识}
                  defaultExpandedKeys={
                    bookDetail?.目录树.map((n) => n.章节标识) ?? []
                  }
                  loading={loading}
                />
              ) : (
                <EmptyState description="暂无目录" />
              )}
            </div>
          </Card>
        </Col>

        {/* 右侧：章节阅读区 */}
        <Col xs={24} md={18}>
          <Card
            loading={chapterLoading}
            extra={
              <Space>
                <Tooltip title="上一章">
                  <Button
                    size="small"
                    icon={<ArrowLeftOutlined />}
                    disabled={currentChapterIndex <= 0}
                    onClick={() => goPrevNext(-1)}
                  />
                </Tooltip>
                <Tooltip title="下一章">
                  <Button
                    size="small"
                    icon={<ArrowRightOutlined />}
                    disabled={
                      currentChapterIndex < 0 || currentChapterIndex >= allChapterIds.length - 1
                    }
                    onClick={() => goPrevNext(1)}
                  />
                </Tooltip>
              </Space>
            }
          >
            {/* 章节内容渲染（FR-03.3 自研 BookReader） */}
            {chapterNotFound ? (
              <EmptyState
                description="章节不存在（FR-03.8）"
                actionText="返回著作目录"
                onAction={() => navigate(`/books/${bookId}`)}
              />
            ) : (
              <BookReader
                chapter={chapter}
                fontSize={fontSizeLevel}
                highlightKeyword={highlightKeyword}
                loading={chapterLoading && !chapter}
              />
            )}

            {/* 章节导航 */}
            <div
              style={{
                marginTop: 24,
                display: 'flex',
                justifyContent: 'space-between',
                borderTop: '1px solid #f0f0f0',
                paddingTop: 16,
              }}
            >
              <Button
                icon={<ArrowLeftOutlined />}
                disabled={currentChapterIndex <= 0}
                onClick={() => goPrevNext(-1)}
              >
                上一章
              </Button>
              <Link to="/books">
                <Button icon={<BookOutlined />}>返回著作列表</Button>
              </Link>
              <Button
                icon={<ArrowRightOutlined />}
                disabled={
                  currentChapterIndex < 0 || currentChapterIndex >= allChapterIds.length - 1
                }
                onClick={() => goPrevNext(1)}
              >
                下一章
              </Button>
            </div>

            {/* 阅读进度提示（FR-03.5） */}
            {session.token && chapter && (
              <div style={{ marginTop: 16, textAlign: 'center', fontSize: 12, color: 'rgba(0,0,0,0.45)' }}>
                <ReadOutlined style={{ marginRight: 4 }} />
                阅读进度已自动记录（FR-03.5）— 重新打开将定位至本章
              </div>
            )}
            {!session.token && chapter && (
              <div style={{ marginTop: 16, textAlign: 'center', fontSize: 12, color: '#faad14' }}>
                <ReadOutlined style={{ marginRight: 4 }} />
                登录后可跨会话恢复阅读进度（FR-03.5 / FR-05.3）
                <Link to="/login" style={{ marginLeft: 4 }}>
                  去登录
                </Link>
              </div>
            )}
          </Card>
        </Col>
      </Row>
    </div>
  )
}