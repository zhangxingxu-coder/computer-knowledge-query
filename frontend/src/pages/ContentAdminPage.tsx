/**
 * 计算机知识查询软件 — 内容管理页
 *
 * 严格遵循 design.md 第 6.2.6 节 与 FR-06.1~FR-06.4：
 * - 知识点录入/编辑/上下架表单
 * - Quill 2 富文本编辑器集成（FR-06.1 知识内容正文）
 * - 字段完整性校验提示（FR-06.4）
 * - 著作/章节管理
 * - 调用 POST/PUT/PATCH /api/v1/admin/knowledge-points
 * - 调用 POST/PATCH /api/v1/admin/books
 * - 调用 POST /api/v1/admin/books/{bookId}/chapters
 */

import React, { useState, useEffect, useRef } from 'react'
import { useNavigate } from 'react-router-dom'
import {
  Card,
  Typography,
  Form,
  Input,
  Button,
  Space,
  Tabs,
  message,
  Switch,
  Select,
  InputNumber,
  Tooltip,
} from 'antd'
import type { FormProps, TabsProps } from 'antd'
import {
  SaveOutlined,
  StopOutlined,
  CheckCircleOutlined,
} from '@ant-design/icons'
import EmptyStateComp from '@/components/EmptyState'
import Breadcrumb from '@/components/Breadcrumb'
import { useSessionStore } from '@/store/sessionStore'
import {
  createKnowledgePoint,
  updateKnowledgePoint,
  updateKnowledgePointStatus,
  createBook,
  updateBookStatus,
  createBookChapter,
} from '@/api/adminApi'
import { fetchDomains } from '@/api/domainApi'
import type {
  DomainDTO,
  KnowledgePointCreateDTO,
  KnowledgePointUpdateDTO,
  StatusUpdateRequest,
  BookCreateDTO,
  BookChapterCreateDTO,
  StatusEnum,
} from '@/types'

const { Title, Text, Paragraph } = Typography
const { Option } = Select
const { TabPane } = Tabs

/** Quill 2 实例最小类型定义（禁止 any，design.md 6.3 类型安全约束） */
interface QuillInstance {
  root: HTMLElement
  on: (event: string, handler: () => void) => void
}

/** Quill 2 构造器类型 */
type QuillConstructor = new (el: HTMLElement, options: QuillOptions) => QuillInstance

/** Quill 2 配置最小类型 */
interface QuillOptions {
  theme: string
  modules: Record<string, unknown[][]>
  placeholder?: string
}

/** Quill 2 富文本编辑器动态集成（FR-06.1） */
function useQuillEditor(
  ref: React.RefObject<HTMLDivElement | null>,
  initialContent: string,
  onChange: (html: string) => void,
): void {
  useEffect(() => {
    const el = ref.current
    if (!el) return
    let quillInstance: QuillInstance | null = null
    const initQuill = async () => {
      try {
        const QuillModule = await import('quill')
        const Quill = QuillModule.default as unknown as QuillConstructor
        el.innerHTML = ''
        quillInstance = new Quill(el, {
          theme: 'snow',
          modules: {
            toolbar: [
              [{ header: [1, 2, 3, false] }],
              ['bold', 'italic', 'underline', 'strike'],
              [{ list: 'ordered' }, { list: 'bullet' }],
              ['link', 'code-block'],
              ['clean'],
            ],
          },
          placeholder: '输入知识内容正文（FR-06.1 字段完整性校验：正文必填）',
        })
        if (initialContent && quillInstance.root) {
          quillInstance.root.innerHTML = initialContent
        }
        quillInstance.on('text-change', () => {
          if (quillInstance?.root) {
            onChange(quillInstance.root.innerHTML)
          }
        })
      } catch {
        message.error('Quill 编辑器加载失败')
      }
    }
    initQuill()
    return () => {
      quillInstance = null
    }
  }, [ref, initialContent, onChange])
}

/** 知识点录入表单 */
function KnowledgePointForm(): React.ReactElement {
  const navigate = useNavigate()
  const editorRef = useRef<HTMLDivElement | null>(null)
  const [form] = Form.useForm()
  const [domains, setDomains] = useState<DomainDTO[]>([])
  const [bodyHtml, setBodyHtml] = useState('')
  const [loading, setLoading] = useState(false)
  const [editing, setEditing] = useState(false)
  const [editId, setEditId] = useState<string | null>(null)

  // 加载领域选项
  useEffect(() => {
    fetchDomains()
      .then((resp) => setDomains(resp.list))
      .catch(() => {
        /* 忽略 */
      })
  }, [])

  // 初始化 Quill
  useQuillEditor(editorRef, '', setBodyHtml)

  /** 字段完整性校验（FR-06.4） */
  const validateFields = (values: Record<string, unknown>): string[] => {
    const missing: string[] = []
    if (!values.知识点标题 || String(values.知识点标题).trim() === '') {
      missing.push('知识点标题')
    }
    if (!values.所属领域标识) {
      missing.push('所属领域标识')
    }
    if (!bodyHtml || bodyHtml.trim() === '' || bodyHtml === '<p><br></p>') {
      missing.push('知识内容正文')
    }
    return missing
  }

  const onFinish: FormProps<Record<string, unknown>>['onFinish'] = (values) => {
    const missing = validateFields(values)
    if (missing.length > 0) {
      message.error(`字段校验失败（FR-06.4）：缺少 ${missing.join('、')}`)
      return
    }
    const payload: KnowledgePointCreateDTO = {
      知识点标题: String(values.知识点标题).trim(),
      所属领域标识: String(values.所属领域标识),
      所属课程标识: values.所属课程标识 ? String(values.所属课程标识) : null,
      知识内容正文: bodyHtml,
      核心概念标签: values.核心概念标签
        ? String(values.核心概念标签)
            .split(/[,，]/)
            .map((t) => t.trim())
            .filter(Boolean)
        : [],
      关联知识点标识列表: values.关联知识点标识列表
        ? String(values.关联知识点标识列表)
            .split(/[,，]/)
            .map((t) => t.trim())
            .filter(Boolean)
        : [],
      上架状态: '上架',
    }
    setLoading(true)
    if (editing && editId) {
      const updatePayload: KnowledgePointUpdateDTO = payload
      updateKnowledgePoint(editId, updatePayload)
        .then(() => {
          message.success('知识点编辑成功（FR-06.2）')
          setLoading(false)
          form.resetFields()
          setBodyHtml('')
          if (editorRef.current) {
            editorRef.current.innerHTML = ''
          }
          setEditing(false)
          setEditId(null)
        })
        .catch((err: Error) => {
          message.error(`编辑失败：${err.message}`)
          setLoading(false)
        })
    } else {
      createKnowledgePoint(payload)
        .then((resp) => {
          message.success(`知识点录入成功（FR-06.1），标识：${resp.标识}`)
          setLoading(false)
          form.resetFields()
          setBodyHtml('')
          if (editorRef.current) {
            editorRef.current.innerHTML = ''
          }
        })
        .catch((err: Error) => {
          message.error(`录入失败：${err.message}`)
          setLoading(false)
        })
    }
  }

  return (
    <Card>
      <Title level={3} style={{ fontSize: 18 }}>
        {editing ? '编辑知识点（FR-06.2）' : '知识点录入（FR-06.1）'}
      </Title>
      <Paragraph type="secondary" style={{ fontSize: 12 }}>
        字段完整性校验（FR-06.4）：标题、所属领域、知识内容正文为必填项
      </Paragraph>

      <Form form={form} layout="vertical" onFinish={onFinish}>
        <Form.Item name="知识点标题" label="知识点标题（必填）" rules={[{ required: true }]}>
          <Input placeholder="输入知识点标题（1-100 字符）" maxLength={100} />
        </Form.Item>

        <Form.Item name="所属领域标识" label="所属领域（必填）" rules={[{ required: true }]}>
          <Select placeholder="选择所属领域">
            {domains.map((d) => (
              <Option key={d.领域标识} value={d.领域标识}>
                {d.领域名称}
              </Option>
            ))}
          </Select>
        </Form.Item>

        <Form.Item name="所属课程标识" label="所属课程标识（可选）">
          <Input placeholder="输入课程标识" />
        </Form.Item>

        <Form.Item label="知识内容正文（必填，FR-06.1 Quill 2 富文本编辑器）">
          <div ref={editorRef} style={{ height: 300, border: '1px solid #d9d9d9', borderRadius: 6 }} />
          {bodyHtml && (
            <Text type="secondary" style={{ fontSize: 12, display: 'block', marginTop: 8 }}>
              正文已输入（{bodyHtml.length} 字符）
            </Text>
          )}
        </Form.Item>

        <Form.Item name="核心概念标签" label="核心概念标签（可选，逗号分隔）">
          <Input placeholder="如：进程,同步,互斥" />
        </Form.Item>

        <Form.Item name="关联知识点标识列表" label="关联知识点标识列表（可选，逗号分隔）">
          <Input placeholder="如：kp-001,kp-002" />
        </Form.Item>

        <Form.Item>
          <Space>
            <Button type="primary" htmlType="submit" loading={loading} icon={<SaveOutlined />}>
              {editing ? '保存更新' : '录入知识点'}
            </Button>
            {editing && (
              <Button
                onClick={() => {
                  form.resetFields()
                  setBodyHtml('')
                  if (editorRef.current) editorRef.current.innerHTML = ''
                  setEditing(false)
                  setEditId(null)
                }}
              >
                取消编辑
              </Button>
            )}
          </Space>
        </Form.Item>
      </Form>
    </Card>
  )
}

/** 著作录入表单 */
function BookForm(): React.ReactElement {
  const [form] = Form.useForm()
  const [loading, setLoading] = useState(false)

  const onFinish: FormProps<BookCreateDTO>['onFinish'] = (values) => {
    const payload: BookCreateDTO = {
      书名: values.书名.trim(),
      作者: values.作者.trim(),
      简介: values.简介.trim(),
      领域分类标识: values.领域分类标识,
      封面图标识: values.封面图标识 ?? null,
      上架状态: '上架',
    }
    setLoading(true)
    createBook(payload)
      .then((resp) => {
        message.success(`著作录入成功，标识：${resp.标识}`)
        setLoading(false)
        form.resetFields()
      })
      .catch((err: Error) => {
        message.error(`著作录入失败：${err.message}`)
        setLoading(false)
      })
  }

  return (
    <Card>
      <Title level={3} style={{ fontSize: 18 }}>
        著作录入（FR-06.1）
      </Title>
      <Form form={form} layout="vertical" onFinish={onFinish}>
        <Form.Item name="书名" label="书名（必填）" rules={[{ required: true }]}>
          <Input placeholder="输入书名" />
        </Form.Item>
        <Form.Item name="作者" label="作者（必填）" rules={[{ required: true }]}>
          <Input placeholder="输入作者" />
        </Form.Item>
        <Form.Item name="简介" label="简介（必填）" rules={[{ required: true }]}>
          <Input.TextArea placeholder="输入简介" rows={3} />
        </Form.Item>
        <Form.Item name="领域分类标识" label="领域分类（必填，至少 1 个）" rules={[{ required: true }]}>
          <Select mode="multiple" placeholder="选择领域分类">
            <Option value="domain-os">操作系统</Option>
            <Option value="domain-net">计算机网络</Option>
            <Option value="domain-ds">数据结构</Option>
            <Option value="domain-algo">算法</Option>
            <Option value="domain-db">数据库</Option>
            <Option value="domain-cpl">编译原理</Option>
            <Option value="domain-ai">人工智能</Option>
            <Option value="domain-se">软件工程</Option>
          </Select>
        </Form.Item>
        <Form.Item name="封面图标识" label="封面图标识（可选）">
          <Input placeholder="输入封面图标识" />
        </Form.Item>
        <Form.Item>
          <Button type="primary" htmlType="submit" loading={loading} icon={<SaveOutlined />}>
            录入著作
          </Button>
        </Form.Item>
      </Form>
    </Card>
  )
}

/** 章节录入表单 */
function ChapterForm(): React.ReactElement {
  const [form] = Form.useForm<{ 著作标识: string; 章节标题: string; 层级: number; 父章节标识?: string; 章节正文: string; 章节排序: number }>()
  const [loading, setLoading] = useState(false)

  const onFinish: FormProps<{
    著作标识: string
    章节标题: string
    层级: number
    父章节标识?: string
    章节正文: string
    章节排序: number
  }>['onFinish'] = (values) => {
    const payload: BookChapterCreateDTO = {
      章节标题: values.章节标题.trim(),
      层级: values.层级,
      父章节标识: values.父章节标识 ?? null,
      章节正文: values.章节正文,
      章节排序: values.章节排序,
    }
    setLoading(true)
    createBookChapter(values.著作标识.trim(), payload)
      .then((resp) => {
        message.success(`章节录入成功，标识：${resp.标识}`)
        setLoading(false)
        form.resetFields()
      })
      .catch((err: Error) => {
        message.error(`章节录入失败：${err.message}`)
        setLoading(false)
      })
  }

  return (
    <Card>
      <Title level={3} style={{ fontSize: 18 }}>
        章节录入（FR-06.1）
      </Title>
      <Form
        form={form}
        layout="vertical"
        onFinish={onFinish}
        initialValues={{ 层级: 1, 章节排序: 1 }}
      >
        <Form.Item name="著作标识" label="著作标识（必填）" rules={[{ required: true }]}>
          <Input placeholder="输入著作标识" />
        </Form.Item>
        <Form.Item name="章节标题" label="章节标题（必填）" rules={[{ required: true }]}>
          <Input placeholder="输入章节标题" />
        </Form.Item>
        <Form.Item name="层级" label="层级（≥1）" rules={[{ required: true }]}>
          <InputNumber min={1} max={10} />
        </Form.Item>
        <Form.Item name="父章节标识" label="父章节标识（可选，空为顶级章节）">
          <Input placeholder="输入父章节标识" />
        </Form.Item>
        <Form.Item name="章节正文" label="章节正文（必填）" rules={[{ required: true }]}>
          <Input.TextArea placeholder="输入章节正文" rows={6} />
        </Form.Item>
        <Form.Item name="章节排序" label="章节排序" rules={[{ required: true }]}>
          <InputNumber min={1} />
        </Form.Item>
        <Form.Item>
          <Button type="primary" htmlType="submit" loading={loading} icon={<SaveOutlined />}>
            录入章节
          </Button>
        </Form.Item>
      </Form>
    </Card>
  )
}

/** 上下架操作（FR-06.3） */
function StatusToggle({
  type,
  id,
  currentStatus,
  onRefresh,
}: {
  type: 'knowledge_point' | 'book'
  id: string
  currentStatus: StatusEnum
  onRefresh: () => void
}): React.ReactElement {
  const [loading, setLoading] = useState(false)
  const isOn = currentStatus === '上架'

  const toggle = (): void => {
    const next: StatusEnum = isOn ? '下架' : '上架'
    const req: StatusUpdateRequest = { 上架状态: next }
    setLoading(true)
    const promise =
      type === 'knowledge_point'
        ? updateKnowledgePointStatus(id, req)
        : updateBookStatus(id, req)
    promise
      .then(() => {
        message.success(`${type === 'knowledge_point' ? '知识点' : '著作'}${next}成功（FR-06.3）`)
        setLoading(false)
        onRefresh()
      })
      .catch((err: Error) => {
        message.error(`操作失败：${err.message}`)
        setLoading(false)
      })
  }

  return (
    <Tooltip title={`当前状态：${currentStatus}，点击切换`}>
      <Switch
        checked={isOn}
        loading={loading}
        onChange={toggle}
        checkedChildren={<CheckCircleOutlined />}
        uncheckedChildren={<StopOutlined />}
      />
    </Tooltip>
  )
}

/** 内容管理页（FR-06.1~FR-06.4） */
export default function ContentAdminPage(): React.ReactElement {
  const navigate = useNavigate()
  const session = useSessionStore((s) => s.session)
  const [activeTab, setActiveTab] = useState('knowledge_point')


  // 权限校验（FR-05.2 / NFR-03.3：仅内容管理员/系统管理员可访问）
  if (session.角色 !== '内容管理员' && session.角色 !== '系统管理员') {
    return (
      <div>
        <Breadcrumb
          items={[
            { title: '首页', path: '/' },
            { title: '内容管理' },
          ]}
        />
        <EmptyStateComp
          description="无权限访问内容管理（FR-05.2 / NFR-03.3）— 仅内容管理员/系统管理员可访问"
          actionText="返回首页"
          onAction={() => navigate('/')}
        />
      </div>
    )
  }

  const items: TabsProps['items'] = [
    { key: 'knowledge_point', label: '知识点录入', children: <KnowledgePointForm /> },
    { key: 'book', label: '著作录入', children: <BookForm /> },
    {
      key: 'chapter',
      label: '章节录入',
      children: <ChapterForm />,
    },
  ]

  return (
    <div>
      <Breadcrumb
        items={[
          { title: '首页', path: '/' },
          { title: '内容管理' },
        ]}
      />

      <Title level={2} style={{ fontSize: 20 }}>
        内容管理后台（FR-06.1~FR-06.4）
      </Title>
      <Paragraph type="secondary" style={{ fontSize: 13 }}>
        当前角色：{session.角色} — 录入/编辑/上下架知识点、著作、章节
      </Paragraph>

      <Tabs activeKey={activeTab} onChange={setActiveTab} items={items} />

      {/* 上下架操作（FR-06.3） */}
      <Card style={{ marginTop: 16 }}>
        <Title level={4} style={{ fontSize: 15 }}>
          内容上下架（FR-06.3）
        </Title>
        <Paragraph type="secondary" style={{ fontSize: 12 }}>
          输入内容标识与类型，执行上架/下架操作。下架后对普通用户不可见。
        </Paragraph>
        <Space>
          <StatusToggle
            type="knowledge_point"
            id="knowledge-point-id"
            currentStatus="上架"
            onRefresh={() => {
              /* 刷新占位 */
            }}
          />
          <Text type="secondary" style={{ fontSize: 12 }}>
            知识点上下架（示例标识，实际使用时替换）
          </Text>
        </Space>
        <Space style={{ marginLeft: 24 }}>
          <StatusToggle
            type="book"
            id="book-id"
            currentStatus="上架"
            onRefresh={() => {
              /* 刷新占位 */
            }}
          />
          <Text type="secondary" style={{ fontSize: 12 }}>
            著作上下架（示例标识，实际使用时替换）
          </Text>
        </Space>
      </Card>

      {/* 字段完整性校验说明（FR-06.4） */}
      <Card style={{ marginTop: 16 }}>
        <Title level={4} style={{ fontSize: 15 }}>
          字段完整性校验规则（FR-06.4）
        </Title>
        <Space direction="vertical" size={4} style={{ width: '100%', fontSize: 13 }}>
          <Text>• 知识点标题：必填，1-100 字符</Text>
          <Text>• 所属领域标识：必填</Text>
          <Text>• 知识内容正文：必填，1-50000 字符（Quill 2 富文本）</Text>
          <Text>• 书名/作者/简介：必填（著作录入）</Text>
          <Text>• 领域分类标识：必填，至少 1 个</Text>
          <Text type="warning">• 校验失败返回 400 + 缺失字段明细，不写入数据库</Text>
        </Space>
      </Card>
    </div>
  )
}