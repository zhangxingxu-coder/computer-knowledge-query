/**
 * 计算机知识查询软件 — 用户管理页
 *
 * 严格遵循 design.md 第 6.2.7 节 与 FR-05.2：
 * - 用户列表
 * - 创建用户
 * - 用户启用/禁用
 * - 调用 GET/POST/PATCH /api/v1/admin/users
 * - 需系统管理员权限（NFR-03.3）
 */

import React, { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import {
  Card,
  Typography,
  Table,
  Button,
  Space,
  message,
  Modal,
  Form,
  Input,
  Select,
  Switch,
  Tag,
  Tooltip,
} from 'antd'
import type { FormProps, TableProps } from 'antd'
import {
  UserAddOutlined,
  StopOutlined,
  CheckCircleOutlined,
  PlusOutlined,
  KeyOutlined,
} from '@ant-design/icons'
import Skeleton from '@/components/Skeleton'
import EmptyState from '@/components/EmptyState'
import Breadcrumb from '@/components/Breadcrumb'
import { useSessionStore } from '@/store/sessionStore'
import { fetchUsers, createUser, updateUserStatus } from '@/api/adminApi'
import type { UserDTO, UserCreateRequest, UserRole, UserStatusEnum } from '@/types'

const { Title, Text } = Typography
const { Option } = Select

/** 用户管理页（FR-05.2 系统管理员权限） */
export default function UserManagerPage(): React.ReactElement {
  const navigate = useNavigate()
  const session = useSessionStore((s) => s.session)

  const [users, setUsers] = useState<UserDTO[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [modalOpen, setModalOpen] = useState(false)
  const [form] = Form.useForm()
  const [creating, setCreating] = useState(false)

  // 权限校验（NFR-03.3：仅系统管理员可访问）
  if (session.角色 !== '系统管理员') {
    return (
      <div>
        <Breadcrumb
          items={[
            { title: '首页', path: '/' },
            { title: '用户管理' },
          ]}
        />
        <EmptyState
          description="无权限访问用户管理（FR-05.2 / NFR-03.3）— 仅系统管理员可访问"
          actionText="返回首页"
          onAction={() => navigate('/')}
        />
      </div>
    )
  }

  const loadData = (): void => {
    setLoading(true)
    fetchUsers({ page: 1, pageSize: 100 })
      .then((resp) => {
        setUsers(resp.list)
        setLoading(false)
      })
      .catch((err: Error) => {
        setError(err.message)
        setLoading(false)
      })
  }

  useEffect(() => {
    loadData()
  }, [])

  /** 创建用户 */
  const onFinish: FormProps<UserCreateRequest>['onFinish'] = (values) => {
    const payload: UserCreateRequest = {
      账号: values.账号.trim(),
      密码: values.密码,
      角色: values.角色,
      状态: values.状态 ?? '启用',
    }
    setCreating(true)
    createUser(payload)
      .then((resp) => {
        message.success(`用户创建成功，标识：${resp.标识}`)
        setCreating(false)
        setModalOpen(false)
        form.resetFields()
        loadData()
      })
      .catch((err: Error) => {
        message.error(`创建失败：${err.message}`)
        setCreating(false)
      })
  }

  /** 启用/禁用用户 */
  const toggleStatus = (user: UserDTO): void => {
    const next: UserStatusEnum = user.状态 === '启用' ? '禁用' : '启用'
    updateUserStatus(user.用户标识, { 状态: next })
      .then(() => {
        message.success(`用户${next}成功`)
        loadData()
      })
      .catch((err: Error) => {
        message.error(`操作失败：${err.message}`)
      })
  }

  /** 角色标签颜色 */
  const roleColor: Record<UserRole, string> = {
    学习者: 'default',
    教师: 'cyan',
    内容管理员: 'purple',
    系统管理员: 'red',
  }

  const columns: TableProps<UserDTO>['columns'] = [
    {
      title: '用户标识',
      dataIndex: '用户标识',
      key: '用户标识',
      render: (val: string) => <Text code>{val}</Text>,
    },
    {
      title: '账号',
      dataIndex: '账号',
      key: '账号',
    },
    {
      title: '角色',
      dataIndex: '角色',
      key: '角色',
      render: (val: UserRole) => <Tag color={roleColor[val]}>{val}</Tag>,
    },
    {
      title: '状态',
      dataIndex: '状态',
      key: '状态',
      render: (val: UserStatusEnum) => (
        <Tag color={val === '启用' ? 'green' : 'red'}>{val}</Tag>
      ),
    },
    {
      title: '创建时间',
      dataIndex: '创建时间',
      key: '创建时间',
      render: (val: string) => <Text type="secondary" style={{ fontSize: 12 }}>{val}</Text>,
    },
    {
      title: '操作',
      key: '操作',
      render: (_: unknown, record: UserDTO) => (
        <Space>
          <Tooltip title={record.状态 === '启用' ? '禁用用户（禁用后不可登录）' : '启用用户'}>
            <Switch
              checked={record.状态 === '启用'}
              onChange={() => toggleStatus(record)}
              checkedChildren={<CheckCircleOutlined />}
              uncheckedChildren={<StopOutlined />}
              size="small"
            />
          </Tooltip>
        </Space>
      ),
    },
  ]

  return (
    <div>
      <Breadcrumb
        items={[
          { title: '首页', path: '/' },
          { title: '用户管理' },
        ]}
      />

      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 24 }}>
        <Title level={2} style={{ fontSize: 20, margin: 0 }}>
          用户管理（FR-05.2 系统管理员权限）
        </Title>
        <Button type="primary" icon={<PlusOutlined />} onClick={() => setModalOpen(true)}>
          创建用户
        </Button>
      </div>

      {loading && <Skeleton type="page" />}

      {error && (
        <EmptyState
          description={`加载失败：${error}`}
          actionText="重试"
          onAction={loadData}
        />
      )}

      {!loading && !error && users.length === 0 && (
        <EmptyState description="暂无用户数据" actionText="创建用户" onAction={() => setModalOpen(true)} />
      )}

      {!loading && !error && users.length > 0 && (
        <Card>
          <Table<UserDTO>
            columns={columns}
            dataSource={users}
            rowKey="用户标识"
            pagination={false}
            scroll={{ x: 800 }}
          />
        </Card>
      )}

      {/* 创建用户弹窗 */}
      <Modal
        title={<><UserAddOutlined /><span style={{ marginLeft: 8 }}>创建用户</span></>}
        open={modalOpen}
        onCancel={() => setModalOpen(false)}
        footer={null}
      >
        <Form form={form} layout="vertical" onFinish={onFinish}>
          <Form.Item
            name="账号"
            label="账号（必填，4-30 字符，唯一）"
            rules={[{ required: true, min: 4, max: 30 }]}
          >
            <Input prefix={<KeyOutlined />} placeholder="输入账号" autoComplete="off" />
          </Form.Item>
          <Form.Item
            name="密码"
            label="密码（必填）"
            rules={[{ required: true, min: 6 }]}
            extra="密码将使用 bcrypt 加盐哈希存储（NFR-03.2），禁止明文"
          >
            <Input.Password prefix={<KeyOutlined />} placeholder="输入密码" autoComplete="new-password" />
          </Form.Item>
          <Form.Item name="角色" label="角色（必填）" rules={[{ required: true }]}>
            <Select placeholder="选择角色">
              <Option value="学习者">学习者</Option>
              <Option value="教师">教师</Option>
              <Option value="内容管理员">内容管理员</Option>
              <Option value="系统管理员">系统管理员</Option>
            </Select>
          </Form.Item>
          <Form.Item name="状态" label="状态" valuePropName="checked" initialValue={true}>
            <Switch checkedChildren="启用" uncheckedChildren="禁用" />
          </Form.Item>
          <Form.Item>
            <Space>
              <Button type="primary" htmlType="submit" loading={creating} icon={<UserAddOutlined />}>
                创建
              </Button>
              <Button onClick={() => setModalOpen(false)}>取消</Button>
            </Space>
          </Form.Item>
        </Form>
      </Modal>
    </div>
  )
}