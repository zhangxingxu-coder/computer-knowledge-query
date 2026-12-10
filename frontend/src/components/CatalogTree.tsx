/**
 * 计算机知识查询软件 — 可折叠目录树组件
 *
 * 严格遵循 design.md 第 4.3 节 FR-03.4 / 4.1 节 FR-01.2：
 * - Ant Design Tree 组件
 * - 支持点击跳转
 * - 可折叠
 * - 通用：领域主题树、课程章节树、著作目录树
 */

import React, { useMemo } from 'react'
import { Tree } from 'antd'
import type { DataNode } from 'antd/es/tree'
import { useNavigate } from 'react-router-dom'

interface CatalogTreeProps {
  /** 树数据（Ant Design DataNode 格式） */
  treeData: DataNode[]
  /** 点击节点跳转路径生成器（返回路径则跳转，返回 null 则不跳转） */
  onSelectPath?: (nodeKey: string) => string | null
  /** 默认展开的节点 key 列表 */
  defaultExpandedKeys?: string[]
  /** 当前选中节点 key */
  selectedKey?: string
  /** 标题前缀（用于区分不同树的 key 命名空间） */
  keyPrefix?: string
  /** 加载状态 */
  loading?: boolean
}

/**
 * 可折叠目录树组件
 * 支持点击跳转至任意章节（FR-03.4 / FR-01.2）
 */
export default function CatalogTree({
  treeData,
  onSelectPath,
  defaultExpandedKeys,
  selectedKey,
  keyPrefix = '',
  loading = false,
}: CatalogTreeProps): React.ReactElement {
  const navigate = useNavigate()

  const handleSelect: (selectedKeys: string[], info: { node: DataNode }) => void = (
    selectedKeys,
  ) => {
    if (!onSelectPath || selectedKeys.length === 0) return
    const key = selectedKeys[0]
    if (key === undefined) return
    // 去除前缀
    const rawKey = keyPrefix ? key.replace(new RegExp(`^${keyPrefix}:`), '') : key
    const path = onSelectPath(rawKey)
    if (path) navigate(path)
  }

  const scopedSelectedKey = useMemo(() => {
    if (!selectedKey) return undefined
    return keyPrefix ? `${keyPrefix}:${selectedKey}` : selectedKey
  }, [selectedKey, keyPrefix])

  const scopedExpandedKeys = useMemo(() => {
    if (!defaultExpandedKeys) return undefined
    return defaultExpandedKeys.map((k) => (keyPrefix ? `${keyPrefix}:${k}` : k))
  }, [defaultExpandedKeys, keyPrefix])

  // 给所有节点 key 加前缀以避免命名冲突
  const scopedTreeData = useMemo<DataNode[]>(() => {
    if (!keyPrefix) return treeData
    const addPrefix = (nodes: DataNode[]): DataNode[] =>
      nodes.map((n) => ({
        ...n,
        key: `${keyPrefix}:${String(n.key ?? '')}`,
        children: n.children ? addPrefix(n.children) : undefined,
      }))
    return addPrefix(treeData)
  }, [treeData, keyPrefix])

  return (
    <Tree
      treeData={scopedTreeData}
      onSelect={handleSelect}
      defaultExpandedKeys={scopedExpandedKeys}
      selectedKeys={scopedSelectedKey ? [scopedSelectedKey] : undefined}
      loading={loading}
      defaultExpandAll={!defaultExpandedKeys}
      style={{ overflow: 'auto' }}
    />
  )
}