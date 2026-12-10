/**
 * 计算机知识查询软件 — 搜索结果页
 *
 * 严格遵循 design.md 第 6.2.4 节 与 FR-04.1~FR-04.8：
 * - 全文搜索结果列表（FR-04.1）
 * - 相关度降序排列（FR-04.2，后端 BM25 排序）
 * - 类型筛选（FR-04.3 FilterPanel）
 * - 关键词高亮（FR-04.5 HighlightText <mark>）
 * - 无结果提示与推荐词（FR-04.6）
 * - 搜索历史最近 10 条可点击复用（FR-04.8）
 * - 调用 GET /api/v1/search
 */

import React, { useEffect, useState, useCallback, useMemo } from 'react'
import { useNavigate, useSearchParams, Link } from 'react-router-dom'
import { Card, Typography, List, Tag, Pagination, Space, Input, Button, message } from 'antd'
import { SearchOutlined, HistoryOutlined } from '@ant-design/icons'
import Skeleton from '@/components/Skeleton'
import EmptyState from '@/components/EmptyState'
import Breadcrumb from '@/components/Breadcrumb'
import HighlightText from '@/components/HighlightText'
import FilterPanel from '@/components/FilterPanel'
import { search } from '@/api/searchApi'
import { fetchDomains } from '@/api/domainApi'
import { useSearchHistoryStore } from '@/store/searchHistoryStore'
import type { SearchResultItem, SearchContentType } from '@/types'

const { Title, Text } = Typography
const { Search } = Input

/** 内容类型标签映射 */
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

/** 热门搜索词兜底（FR-04.6 无结果推荐，后端 SearchSuggestService 优先） */
const HOT_KEYWORDS = ['死锁', '进程调度', '二叉树', 'TCP', '数据库索引', '编译原理', '神经网络', '排序算法', '内存管理', '操作系统']

/** 搜索结果项卡片 */
function ResultItem({ item, keyword }: { item: SearchResultItem; keyword: string }): React.ReactElement {
  const navigate = useNavigate()
  const handleClick = (): void => {
    // 根据内容类型跳转
    if (item.内容类型 === 'knowledge_point') {
      navigate(`/knowledge-points/${item.标识}?q=${encodeURIComponent(keyword)}`)
    } else if (item.内容类型 === 'book_chapter') {
      // 需要 bookId，从摘要或领域标识推断；此处使用通用入口
      navigate(`/books?domainId=${item.领域标识}&q=${encodeURIComponent(keyword)}`)
    } else if (item.内容类型 === 'course') {
      navigate(`/courses/${item.标识}?q=${encodeURIComponent(keyword)}`)
    }
  }
  return (
    <Card
      hoverable
      onClick={handleClick}
      style={{ marginBottom: 12, cursor: 'pointer' }}
    >
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <Title level={5} style={{ margin: 0 }}>
          <HighlightText text={item.标题} keywords={keyword} />
        </Title>
        <Tag color={TYPE_COLORS[item.内容类型]}>{TYPE_LABELS[item.内容类型]}</Tag>
      </div>
      <div style={{ marginTop: 8, color: 'rgba(0,0,0,0.65)', fontSize: 13 }}>
        <HighlightText text={item.摘要} keywords={keyword} />
      </div>
      {item.高亮片段 && (
        <div
          style={{ marginTop: 8, padding: 8, background: '#fffbe6', borderRadius: 4, fontSize: 12 }}
        >
          <HighlightText text={item.高亮片段} keywords={keyword} />
        </div>
      )}
      <div style={{ marginTop: 8, display: 'flex', justifyContent: 'space-between', fontSize: 12, color: 'rgba(0,0,0,0.45)' }}>
        <span>领域标识：{item.领域标识}</span>
        <span>相关度：{item.相关度评分.toFixed(3)}</span>
      </div>
    </Card>
  )
}

/** 搜索结果页（FR-04.1~FR-04.8） */
export default function SearchResultPage(): React.ReactElement {
  const navigate = useNavigate()
  const [searchParams] = useSearchParams()
  const initialQ = searchParams.get('q') ?? ''

  const [keyword, setKeyword] = useState(initialQ)
  const [results, setResults] = useState<SearchResultItem[]>([])
  const [total, setTotal] = useState(0)
  const [highlightKeyword, setHighlightKeyword] = useState('')
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [searched, setSearched] = useState(false)

  // 筛选状态
  const [typeFilter, setTypeFilter] = useState<SearchContentType[]>([])
  const [domainFilter, setDomainFilter] = useState<string[]>([])
  const [domainOptions, setDomainOptions] = useState<{ label: string; value: string }[]>([])

  // 分页
  const [page, setPage] = useState(1)
  const pageSize = 10

  // 搜索历史
  const { history, addKeyword, clear: clearHistory } = useSearchHistoryStore()

  // 加载领域选项
  useEffect(() => {
    fetchDomains()
      .then((resp) => {
        setDomainOptions(resp.list.map((d) => ({ label: d.领域名称, value: d.领域标识 })))
      })
      .catch(() => {
        /* 忽略领域选项加载失败 */
      })
  }, [])

  // URL 关键词变化时触发搜索
  useEffect(() => {
    const q = searchParams.get('q') ?? ''
    setKeyword(q)
    if (q) {
      doSearch(q)
    } else {
      setSearched(false)
      setResults([])
      setTotal(0)
    }
  }, [searchParams])

  /** 执行搜索 */
  const doSearch = useCallback(
    (q: string) => {
      const trimmed = q.trim()
      if (!trimmed) return
      setLoading(true)
      setError(null)
      setSearched(true)
      // 记录搜索历史（FR-04.8 去重最近 10 条）
      addKeyword(trimmed)
      search({
        q: trimmed,
        type: typeFilter.length > 0 ? (typeFilter[0] ?? undefined) : undefined,
        page,
        pageSize,
      })
        .then((resp) => {
          setResults(resp.list)
          setTotal(resp.total)
          setHighlightKeyword(resp.高亮关键词 || trimmed)
          setLoading(false)
        })
        .catch((err: Error) => {
          setError(err.message)
          setLoading(false)
        })
    },
    [typeFilter, page, addKeyword],
  )

  /** 提交搜索 */
  const handleSubmit = (value: string): void => {
    const trimmed = value.trim()
    if (!trimmed) return
    // 重置分页
    setPage(1)
    navigate(`/search?q=${encodeURIComponent(trimmed)}`)
  }

  /** 类型筛选变化 */
  const handleTypeChange = (types: SearchContentType[]): void => {
    setTypeFilter(types)
    setPage(1)
    // 重新搜索
    if (keyword) {
      doSearch(keyword)
    }
  }

  /** 领域筛选变化（前端过滤结果） */
  const filteredResults = useMemo(() => {
    if (domainFilter.length === 0) return results
    return results.filter((r) => domainFilter.includes(r.领域标识))
  }, [results, domainFilter])

  /** 搜索历史点击复用（FR-04.8） */
  const handleHistoryClick = (kw: string): void => {
    setPage(1)
    navigate(`/search?q=${encodeURIComponent(kw)}`)
  }

  const breadcrumbItems = [
    { title: '首页', path: '/' },
    { title: '搜索' },
  ]

  return (
    <div>
      <Breadcrumb items={breadcrumbItems} />

      {/* 搜索框 */}
      <div style={{ marginBottom: 24 }}>
        <Search
          placeholder="输入关键词搜索知识点/课程/著作章节"
          value={keyword}
          onChange={(e) => setKeyword(e.target.value)}
          onSearch={handleSubmit}
          enterButton={<SearchOutlined />}
          size="large"
          allowClear
          autoFocus
        />
      </div>

      <Row gutter={[16, 16]}>
        {/* 左侧：筛选 + 搜索历史 */}
        <Col xs={24} md={6}>
          {/* 筛选器（FR-04.3） */}
          <FilterPanel
            typeFilter={typeFilter}
            onTypeChange={handleTypeChange}
            domainOptions={domainOptions}
            domainFilter={domainFilter}
            onDomainChange={(ids) => {
              setDomainFilter(ids)
            }}
            title="分类筛选（FR-04.3）"
          />

          {/* 搜索历史（FR-04.8 最近 10 条） */}
          <Card title={<><HistoryOutlined /><span style={{ marginLeft: 8 }}>搜索历史</span></>} style={{ marginBottom: 16 }}>
            {history.length === 0 ? (
              <Text type="secondary" style={{ fontSize: 12 }}>
                暂无搜索历史
              </Text>
            ) : (
              <Space wrap>
                {history.slice(0, 10).map((h) => (
                  <Tag
                    key={h.记录标识}
                    color="default"
                    style={{ cursor: 'pointer' }}
                    onClick={() => handleHistoryClick(h.关键词)}
                  >
                    {h.关键词}
                  </Tag>
                ))}
              </Space>
            )}
            {history.length > 0 && (
              <div style={{ marginTop: 12, textAlign: 'right' }}>
                <Button type="link" size="small" onClick={clearHistory}>
                  清空历史
                </Button>
              </div>
            )}
          </Card>

          {/* 高级检索入口（FR-04.4） */}
          <Link to="/search/advanced">
            <Button block icon={<SearchOutlined />}>
              高级检索（FR-04.4 组合条件）
            </Button>
          </Link>
        </Col>

        {/* 右侧：搜索结果 */}
        <Col xs={24} md={18}>
          {loading && <Skeleton type="page" />}

          {error && (
            <EmptyState
              description={`搜索失败：${error}`}
              actionText="重试"
              onAction={() => doSearch(keyword)}
            />
          )}

          {!loading && !error && !searched && (
            <EmptyState
              description="输入关键词开始搜索（FR-04.1 全文检索）"
              actionText="热门搜索：死锁"
              onAction={() => handleSubmit('死锁')}
            />
          )}

          {!loading && !error && searched && filteredResults.length === 0 && (
            <EmptyState
              description={
                <div>
                  <Title level={5} style={{ color: '#faad14' }}>
                    未找到相关内容（FR-04.6）
                  </Title>
                  <Text type="secondary" style={{ fontSize: 13 }}>
                    关键词「{keyword}」未匹配到任何知识内容或著作章节
                  </Text>
                  <div style={{ marginTop: 16 }}>
                    <Text strong style={{ fontSize: 13 }}>
                      推荐搜索词：
                    </Text>
                    <Space wrap style={{ marginTop: 8 }}>
                      {HOT_KEYWORDS.map((kw) => (
                        <Tag
                          key={kw}
                          color="#1677ff"
                          style={{ cursor: 'pointer' }}
                          onClick={() => handleSubmit(kw)}
                        >
                          {kw}
                        </Tag>
                      ))}
                    </Space>
                  </div>
                  <div style={{ marginTop: 16 }}>
                    <Text strong style={{ fontSize: 13 }}>
                      相关领域：
                    </Text>
                    <Space wrap style={{ marginTop: 8 }}>
                      {domainOptions.slice(0, 5).map((d) => (
                        <Tag
                          key={d.value}
                          color="gold"
                          style={{ cursor: 'pointer' }}
                          onClick={() => handleSubmit(d.label)}
                        >
                          {d.label}
                        </Tag>
                      ))}
                    </Space>
                  </div>
                </div>
              }
              actionText="清除筛选重新搜索"
              onAction={() => {
                setTypeFilter([])
                setDomainFilter([])
                doSearch(keyword)
              }}
            />
          )}

          {!loading && !error && searched && filteredResults.length > 0 && (
            <div>
              <div style={{ marginBottom: 16 }}>
                <Text type="secondary">
                  找到 {total} 条结果（FR-04.2 按相关度降序排列）
                  {domainFilter.length > 0 && `，已筛选 ${filteredResults.length} 条`}
                </Text>
              </div>

              <List
                dataSource={filteredResults}
                renderItem={(item) => <ResultItem item={item} keyword={highlightKeyword || keyword} />}
              />

              {total > pageSize && (
                <div style={{ marginTop: 16, textAlign: 'right' }}>
                  <Pagination
                    current={page}
                    pageSize={pageSize}
                    total={total}
                    onChange={(p) => {
                      setPage(p)
                      doSearch(keyword)
                    }}
                  />
                </div>
              )}
            </div>
          )}
        </Col>
      </Row>
    </div>
  )
}