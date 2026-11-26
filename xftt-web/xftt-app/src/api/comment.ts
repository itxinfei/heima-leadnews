import { request } from '../utils/request'

/** 评论项（后端输出 snake_case，此处统一映射为前端字段） */
export interface CommentItem {
  id: number | string
  authorId?: string
  authorName: string
  content: string
  likes: number
  /** 当前用户是否已赞：后端未返回时按 false 处理 */
  liked?: boolean
  reply: number
  createdTime: string
}

/** 回复项 */
export interface ReplyItem {
  id: number | string
  authorName: string
  content: string
  likes: number
  createdTime: string
}

/** 提交评论参数 */
export interface CreateCommentParams {
  articleId: number | string
  content: string
}

/** 提交回复参数 */
export interface CreateReplyParams {
  commentId: number | string
  content: string
}

interface RawComment {
  id: number | string
  author_id?: string
  author_name?: string
  content?: string
  likes?: number
  reply?: number
  created_time?: string
}

interface RawReply {
  id: number | string
  author_name?: string
  content?: string
  likes?: number
  created_time?: string
}

function mapComment(raw: RawComment): CommentItem {
  return {
    id: raw.id,
    authorId: raw.author_id,
    authorName: raw.author_name ?? '',
    content: raw.content ?? '',
    likes: raw.likes ?? 0,
    liked: false,
    reply: raw.reply ?? 0,
    createdTime: raw.created_time ?? '',
  }
}

function mapReply(raw: RawReply): ReplyItem {
  return {
    id: raw.id,
    authorName: raw.author_name ?? '',
    content: raw.content ?? '',
    likes: raw.likes ?? 0,
    createdTime: raw.created_time ?? '',
  }
}

/** 评论列表（articleId 传文章加密串或明文数字；后端参数为 article_id） */
export function getCommentList(articleId: number | string, page = 1, size = 20): Promise<CommentItem[]> {
  return request<RawComment[]>('/v1/comment/list', { data: { article_id: articleId, page, size } })
    .then((list) => (Array.isArray(list) ? list.map(mapComment) : []))
}

/** 发表文章评论（后端字段为 entry_id/content） */
export function createComment(params: CreateCommentParams): Promise<void> {
  return request<void>('/v1/comment/create', {
    method: 'POST',
    data: { entry_id: params.articleId, content: params.content },
  })
}

/** 评论点赞（后端 ApComment 主键字段名为 id） */
export function likeComment(commentId: number | string): Promise<void> {
  return request<void>('/v1/comment/like', { method: 'POST', data: { id: commentId } })
}

/** 查询某条评论的回复列表 */
export function getReplyList(commentId: number | string): Promise<ReplyItem[]> {
  return request<RawReply[]>('/v1/comment/reply/list', { data: { comment_id: commentId } })
    .then((list) => (Array.isArray(list) ? list.map(mapReply) : []))
}

/** 发表回复 */
export function createReply(params: CreateReplyParams): Promise<void> {
  return request<void>('/v1/comment/reply', {
    method: 'POST',
    data: { comment_id: params.commentId, content: params.content },
  })
}
