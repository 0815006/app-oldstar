import request from '@/utils/request'

/**
 * Wiki 在线文档 API 封装（13 个端点，对齐 docs/wiki功能重构.md）
 *
 * WikiNodeVO: { id, title, type(1文件夹/2文档), parentId, updateTime, children, isPublic, userId, authorName, isFavorited, sortOrder }
 * WikiDocument: { id?, title, content, type, parentId, sortOrder?, isPublic, createdAt?, updatedAt? }
 * FavoriteItemVO: { id, documentId, documentTitle, authorId, authorName, updatedAt, isValid, isAccessible }
 */

/** 获取当前操作者名下的完整目录树 */
export function getWikiTree() {
  return request.get('/wiki/tree')
}

/** 获取个人主页树（个人文档树 + 收藏夹列表） */
export function getPersonalTree() {
  return request.get('/wiki/tree/personal')
}

/** 获取公开 Wiki 树/列表，viewType: 'author_tree' | 'flat_list' */
export function getPublicTree(viewType) {
  return request.get('/wiki/tree/public', { params: { view_type: viewType } })
}

/** 根据 ID 获取本人文档详情 */
export function getDocDetail(id) {
  return request.get(`/wiki/${id}`)
}

/** 根据 ID 获取文档详情（允许访问公开文档，公开广场/收藏夹用） */
export function getDocDetailPublic(id) {
  return request.get(`/wiki/${id}/public`)
}

/** 按标题查询本人文档（双链跳转专用） */
export function getDocByTitle(title) {
  return request.get('/wiki/by-title', { params: { title } })
}

/** 创建或更新文档 */
export function saveDoc(doc) {
  return request.post('/wiki/save', doc)
}

/** 删除节点及子节点 */
export function deleteDoc(id) {
  return request.delete(`/wiki/${id}`)
}

/** 移动节点 */
export function moveNode(id, newParentId, newSortOrder) {
  return request.put(`/wiki/${id}/move`, { newParentId, newSortOrder })
}

/** 批量更新排序 */
export function batchUpdateSortOrder(items) {
  return request.put('/wiki/sort-batch', { items })
}

/** 获取文件夹直接子节点（不递归） */
export function getFolderChildren(folderId) {
  return request.get(`/wiki/${folderId}/children`)
}

/** 修改文档公开状态（仅作者），isPublic: 0|1 */
export function updateVisibility(id, isPublic) {
  return request.put(`/wiki/${id}/visibility`, { is_public: isPublic })
}

/** 添加收藏 */
export function addFavorite(id) {
  return request.post(`/wiki/${id}/favorite`)
}

/** 取消收藏 */
export function removeFavorite(id) {
  return request.delete(`/wiki/${id}/favorite`)
}
