/**
 * 轻量 Markdown 渲染器（零依赖，Vue 2 可用）
 *
 * 支持常用语法：标题、粗体/斜体、行内代码、代码块、链接、图片、
 * 无序/有序列表、引用、分隔线、表格（简单）、[[双链]]。
 * 输出 HTML 前先做 HTML 转义，防 XSS。
 *
 * 如目标工程 allstar_frontend 已有 Markdown 渲染组件，可直接替换本文件。
 */

// 转义表用字符码构建，避免源码中的实体被工具链误解
var ENT_AMP = '&' + 'amp;'
var ENT_LT = '&' + 'lt;'
var ENT_GT = '&' + 'gt;'
var ENT_QUOT = '&' + 'quot;'
var ENT_SQUOT = '&' + '#39;'

function escapeHtml(str) {
  return String(str)
    .replace(/&/g, ENT_AMP)
    .replace(/</g, ENT_LT)
    .replace(/>/g, ENT_GT)
    .replace(/"/g, ENT_QUOT)
    .replace(/'/g, ENT_SQUOT)
}

/** 行内语法处理（输入已转义） */
function renderInline(text) {
  let s = text
  // 行内代码（优先，内部不再处理其他语法）
  s = s.replace(/`([^`]+)`/g, '<code>$1</code>')
  // 图片
  s = s.replace(/!\[([^\]]*)\]\(([^)\s]+)\)/g, '<img src="$2" alt="$1" style="max-width:100%">')
  // 链接
  s = s.replace(/\[([^\]]+)\]\(([^)\s]+)\)/g, '<a href="$2" target="_blank" rel="noopener">$1</a>')
  // 双链 [[标题]]
  s = s.replace(/\[\[([^\]]+)\]\]/g, '<a href="javascript:void(0);" data-wiki-title="$1" class="wiki-internal-double-link">🔗 $1</a>')
  // 粗体/斜体
  s = s.replace(/\*\*([^*]+)\*\*/g, '<strong>$1</strong>')
  s = s.replace(/\*([^*]+)\*/g, '<em>$1</em>')
  return s
}

/**
 * 渲染 Markdown 字符串为 HTML
 */
export function renderMarkdown(md) {
  if (!md) return ''
  const lines = escapeHtml(md).split(/\r?\n/)
  const html = []
  let inCode = false
  let listMode = null // 'ul' | 'ol'
  let inTable = false

  const closeList = () => {
    if (listMode) { html.push(`</${listMode}>`); listMode = null }
  }
  const closeTable = () => {
    if (inTable) { html.push('</tbody></table>'); inTable = false }
  }

  for (let i = 0; i < lines.length; i++) {
    const line = lines[i]

    // 代码块
    if (/^```/.test(line)) {
      if (inCode) { html.push('</code></pre>'); inCode = false }
      else { closeList(); closeTable(); html.push('<pre><code>'); inCode = true }
      continue
    }
    if (inCode) { html.push(line); continue }

    // 表格
    if (/^\|.*\|\s*$/.test(line) && i + 1 < lines.length && /^\|[\s:|-]+\|\s*$/.test(lines[i + 1])) {
      closeList(); closeTable()
      const headers = line.split('|').slice(1, -1).map(h => h.trim())
      html.push('<table class="md-table"><thead><tr>' +
        headers.map(h => `<th>${renderInline(h)}</th>`).join('') + '</tr></thead><tbody>')
      inTable = true
      i++ // 跳过分隔行
      continue
    }
    if (inTable && /^\|.*\|\s*$/.test(line)) {
      const cells = line.split('|').slice(1, -1).map(c => c.trim())
      html.push('<tr>' + cells.map(c => `<td>${renderInline(c)}</td>`).join('') + '</tr>')
      continue
    }
    closeTable()

    // 标题
    const heading = line.match(/^(#{1,6})\s+(.*)$/)
    if (heading) {
      closeList()
      const level = heading[1].length
      html.push(`<h${level}>${renderInline(heading[2])}</h${level}>`)
      continue
    }

    // 分隔线
    if (/^\s*(---+|\*\*\*+)\s*$/.test(line)) {
      closeList(); html.push('<hr>')
      continue
    }

    // 引用
    const quote = line.match(/^\s*>\s?(.*)$/)
    if (quote) {
      closeList(); html.push(`<blockquote>${renderInline(quote[1])}</blockquote>`)
      continue
    }

    // 无序列表
    const ul = line.match(/^\s*[-*+]\s+(.*)$/)
    if (ul) {
      if (listMode !== 'ul') { closeList(); html.push('<ul>'); listMode = 'ul' }
      html.push(`<li>${renderInline(ul[1])}</li>`)
      continue
    }

    // 有序列表
    const ol = line.match(/^\s*\d+\.\s+(.*)$/)
    if (ol) {
      if (listMode !== 'ol') { closeList(); html.push('<ol>'); listMode = 'ol' }
      html.push(`<li>${renderInline(ol[1])}</li>`)
      continue
    }

    closeList()
    if (line.trim() === '') continue
    html.push(`<p>${renderInline(line)}</p>`)
  }

  if (inCode) html.push('</code></pre>')
  closeList()
  closeTable()
  return html.join('\n')
}
