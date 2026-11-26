/**
 * API 响应契约类型定义
 * 说明：后端全局 Jackson 契约为 SNAKE_CASE，且任意名为 id 或带 @IdEncrypt 的属性输出加密串，此处按真实返回结构声明
 */

/** 统一响应结构（字段名与后端 SNAKE_CASE 输出一致） */
export interface ApiResponse<T> {
  code: number
  error_message: string
  data: T
}

/** 通用分页结构（后端 PageResponseResult：data 为列表） */
/** 后端分页协议（SNAKE_CASE）：current_page / size / total / data */
export interface PageResult<T> {
  current_page: number
  size: number
  total: number
  data: T[]
}

/** 频道项（id 为密文串或明文数字） */
export interface ChannelItem {
  id: number | string
  name: string
  description?: string
}

/** 资讯卡片（与 ap_article 表返回字段一致，snake_case） */
export interface ArticleItem {
  id: number // 加密 ID
  title: string
  images?: string // "[url1,url2]" 字符串
  layout?: number // 0 右图 1 三图 2 大图 3 大图多文
  likes?: number
  collection?: number
  comment?: number
  views?: number
  author_id?: number // 加密 ID
  author_name?: string
  channel_id?: number
  channel_name?: string
  labels?: string
  flag?: number
  publish_time?: string
  created_time?: string
}

/** APP-F19：作者行信息 */
export interface AuthorInfo {
  id: string // 加密 ID
  name: string
  avatar: string | null
}

/** APP-F19：相关推荐项 */
export interface RelatedArticle {
  id: string // 加密 ID
  title: string
  authorId: string | null
  authorName: string
  images: string | null
  comment: number
  views: number
  publishTime: string | null
}

/** 文章详情（扁平端点；字段为 camelCase，id 均为加密串） */
export interface ArticleDetail {
  id: number | string // 加密 ID
  title: string
  content: string
  images?: string // "[url1,url2]"
  authorId?: string
  authorName?: string
  publishTime?: string
  channelName?: string
  views?: number
  likes?: number
  collection?: number
  comment?: number
  isDown?: boolean
  isComment?: boolean
  islike?: boolean
  iscollection?: boolean
  isfollow?: boolean
  author?: AuthorInfo
  relatedArticles?: RelatedArticle[]
  [key: string]: unknown
}

/** 评论项 */
export interface CommentItem {
  id: number
  authorName: string
  content: string
  publishTime: string
  likeCount: number
  isLike?: boolean
}

/** 登录用户信息 */
export interface LoginUser {
  id: string // 加密 ID
  name: string
  image: string | null
  phone?: string
  sex?: number
  token?: string
}

/** 登录入参 */
export interface LoginParams {
  phone: string
  password: string
}

/** v2 登录返回（data.user 为 ApUser，id 加密） */
export interface LoginResult {
  token: string
  user: LoginUser
}

/** APP-F12：资料编辑入参 */
export interface ProfilePayload {
  name: string
  image?: string
  sex?: number
}

/** APP-F12：实名认证提交入参 */
export interface CertificationPayload {
  /** 真实姓名 */
  name: string
  /** 身份证号（18 位，末位可为 X） */
  idCard: string
}

/** 个人中心聚合数据（顶层统计 + user 资料） */
export interface UserCenter {
  follows: number
  fans: number
  collections: number
  user?: LoginUser & { phone?: string; sex?: number; isCertification?: number }
  [key: string]: unknown
}
