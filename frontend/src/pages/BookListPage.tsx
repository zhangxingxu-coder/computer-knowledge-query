/**
 * 计算机知识查询软件 — 著作列表页
 *
 * 严格遵循 design.md 第 6.2.3 节 与 FR-03.1：
 * - 展示 ≥10 本著作可点击进入阅读
 * - 领域筛选（domainId 可选）
 * - 调用 GET /api/v1/books
 */

import React, { useEffect, useState, useMemo } from 'react'
import { useNavigate, useSearchParams, Link } from 'react-router-dom'
import { Card, Row, Col, Typography, Select, Tag, Space } from 'antd'
import type { CardProps } from 'antd'
import { BookOutlined, ArrowRightOutlined, ReadOutlined } from '@ant-design/icons'
import Skeleton from '@/components/Skeleton'
import EmptyState from '@/components/EmptyState'
import Breadcrumb from '@/components/Breadcrumb'
import { fetchBooks } from '@/api/bookApi'
import { fetchDomains } from '@/api/domainApi'
import type { BookDTO, DomainDTO } from '@/types'

const { Title, Text } = Typography
const { Option } = Select

/** 著作卡片 */
function BookCard({ book }: { book: BookDTO }): React.ReactElement {
  const cardProps: CardProps = {
    hoverable: true,
    style: { borderRadius: 8, height: '100%' },
    cover: (
      <div
        style={{
          height: 160,
          background: 'linear-gradient(135deg, #e6f7ff 0%, #f6ffed 100%)',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
        }}
      >
        <BookOutlined style={{ fontSize: 48, color: '#1677ff' }} />
      </div>
    ),
    children: (
      <Link to={`/books/${book.著作标识}`}>
        <Title level={5} style={{ margin: '0 0 8px' }}>
          {book.书名}
        </Title>
        <Text type="secondary" style={{ fontSize: 12, display: 'block' }}>
          作者：{book.作者}
        </Text>
        <Space wrap style={{ marginTop: 8 }}>
          {book.领域分类名称 && (
            <Tag color="blue" style={{ fontSize: 11 }}>
              {book.领域分类名称}
            </Tag>
          )}
        </Space>
        <div style={{ marginTop: 12, textAlign: 'right' }}>
          <ReadOutlined style={{ color: '#1677ff' }} />
          <span style={{ marginLeft: 4, fontSize: 12, color: '#1677ff' }}>开始阅读</span>
        </div>
      </Link>
    ),
  }
  return <Card {...cardProps} />
}

/** 著作列表页（FR-03.1 ≥10 本著作） */
export default function BookListPage(): React.ReactElement {
  const navigate = useNavigate()
  const [searchParams, setSearchParams] = useSearchParams()
  const selectedDomain = searchParams.get('domainId') ?? ''

  const [books, setBooks] = useState<BookDTO[]>([])
  const [domains, setDomains] = useState<DomainDTO[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    setLoading(true)
    Promise.all([fetchBooks(selectedDomain ? { domainId: selectedDomain } : undefined), fetchDomains()])
      .then(([bookResp, domainResp]) => {
        setBooks(bookResp.list)
        setDomains(domainResp.list)
        setLoading(false)
      })
      .catch((err: Error) => {
        setError(err.message)
        setLoading(false)
      })
  }, [selectedDomain])

  const handleDomainChange = (value: string): void => {
    if (value) {
      setSearchParams({ domainId: value })
    } else {
      setSearchParams({})
    }
  }

  const filteredBooks = useMemo(() => {
    if (!selectedDomain) return books
    return books.filter((b) => b.领域分类标识 === selectedDomain)
  }, [books, selectedDomain])

  return (
    <div>
      <Breadcrumb
        items={[
          { title: '首页', path: '/' },
          { title: '著作阅读' },
        ]}
      />

      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 24 }}>
        <Title level={2} style={{ fontSize: 20, margin: 0 }}>
          经典著作
          <Text type="secondary" style={{ fontSize: 13, marginLeft: 12, fontWeight: 400 }}>
            共 {books.length} 本著作（FR-03.1 ≥10 本）
          </Text>
        </Title>
        <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
          <Text type="secondary" style={{ fontSize: 13 }}>
            领域筛选：
          </Text>
          <Select
            value={selectedDomain}
            onChange={handleDomainChange}
            style={{ width: 200 }}
            allowClear
            placeholder="全部领域"
          >
            {domains.map((d) => (
              <Option key={d.领域标识} value={d.领域标识}>
                {d.领域名称}
              </Option>
            ))}
          </Select>
        </div>
      </div>

      {loading && <Skeleton type="page" />}

      {error && (
        <EmptyState
          description={`加载失败：${error}`}
          actionText="重试"
          onAction={() => navigate(0)}
        />
      )}

      {!loading && !error && filteredBooks.length === 0 && (
        <EmptyState
          description={selectedDomain ? '该领域暂无著作' : '暂无著作数据'}
          actionText={selectedDomain ? '查看全部著作' : '返回首页'}
          onAction={() => (selectedDomain ? handleDomainChange('') : navigate('/'))}
        />
      )}

      {!loading && !error && filteredBooks.length > 0 && (
        <Row gutter={[16, 16]}>
          {filteredBooks.map((book) => (
            <Col xs={24} sm={12} md={8} lg={6} key={book.著作标识}>
              <BookCard book={book} />
            </Col>
          ))}
        </Row>
      )}
    </div>
  )
}