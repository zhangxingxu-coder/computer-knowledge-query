/**
 * 计算机知识查询软件 — HTML 净化工具
 *
 * 用于在渲染富文本内容（知识点正文、著作章节正文、课程章节正文）前净化 HTML，
 * 防止存储型 XSS（CWE-79）。
 *
 * 设计说明：
 * - 运行环境无 Node.js，无法安装 DOMPurify，故基于浏览器 DOMParser 实现。
 * - 净化策略：移除 <script> 等危险标签、on* 事件属性、javascript: 协议。
 * - 保留安全格式化标签（p/b/i/u/h1-h6/ul/ol/li/a/blockquote/pre/code 等），
 *   富文本编辑器（Quill）输出不受影响。
 */

/** 危险标签：直接移除（含其内容） */
const DANGEROUS_TAGS: readonly string[] = [
  'script',
  'iframe',
  'object',
  'embed',
  'style',
  'link',
  'meta',
  'base',
];

/**
 * 净化 HTML 字符串，移除 XSS 载荷。
 * @param html 原始 HTML 字符串
 * @returns 净化后的 HTML 字符串；输入为空时返回空字符串
 */
export function sanitizeHtml(html: string): string {
  if (!html) return '';

  const doc = new DOMParser().parseFromString(html, 'text/html');

  // 移除危险标签（含其内容）
  DANGEROUS_TAGS.forEach((tag) => {
    doc.querySelectorAll(tag).forEach((el) => el.remove());
  });

  // 遍历所有剩余元素，移除事件属性与危险协议
  doc.querySelectorAll('*').forEach((el) => {
    Array.from(el.attributes).forEach((attr) => {
      const name = attr.name.toLowerCase();
      // 移除 on* 事件属性（onclick/onerror/onload 等）
      if (name.startsWith('on')) {
        el.removeAttribute(attr.name);
        return;
      }
      // 移除 javascript: 伪协议（href/src 等）
      if ((name === 'href' || name === 'src') && /^\s*javascript:/i.test(attr.value)) {
        el.removeAttribute(attr.name);
      }
    });
  });

  return doc.body.innerHTML;
}