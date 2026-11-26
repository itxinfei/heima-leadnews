/** 后端统一响应结构 */
export interface ApiResponse<T> {
  code: number
  error_message: string | null
  data: T
}

export interface PageResult<T> {
  currentPage: number
  pageSize: number
  total: number
  /** 后端分页协议实际返回的行数据 */
  rows: T[]
}

export interface LoginParams {
  name: string
  password: string
}

/** 登录用户（后端出参 data.user 子集，SNAKE_CASE；media=WmUser / admin=AdUser） */
export interface LoginUser {
  id: number
  name?: string
  phone?: string | null
}

export interface LoginResult {
  token: string
  user: LoginUser
}

export interface UserItem {
  id: number
  name: string
  mobile: string
  image?: string | null
  /** 后端 SNAKE_CASE：created_time */
  created_time: string
}

export interface ChannelItem {
  id: number
  name: string
  ord: number
  status: boolean
}

export interface SensitiveItem {
  id: number
  sensitives: string
  /** 后端 SNAKE_CASE：created_time */
  created_time: string
}

/** 实名认证用户（ap_user 子集，后端只返回必要字段，不含 password/salt） */
export interface AuthUserItem {
  id: number
  name: string
  phone: string
  /** 0 未认证 / 1 待审核 / 2 已通过 / 3 已驳回（后端 SNAKE_CASE：is_certification） */
  is_certification: number
}

/** 自媒体文章状态（wm_news.status，对应后端 WmMediaConstans） */
export enum WmNewsStatusEnum {
  Draft = 0,
  Submitted = 1,
  Rejected = 2,
  ManualReview = 3,
  Authed = 8,
  Published = 9,
}

/**
 * 文章状态文案唯一口径，对齐后端 WmMediaConstans：
 * 0 草稿 / 1 待审核 / 2 审核失败 / 3 需人工审核 / 8 审核通过 / 9 已发布
 * 注意：xftt-wemedia 端有一份同名常量，改动需两端同步
 */
export const NEWS_STATUS_TEXT: Record<number, string> = {
  0: '草稿',
  1: '待审核',
  2: '审核失败',
  3: '需人工审核',
  8: '审核通过',
  9: '已发布',
}

/** 审核工作台列表项（wm_news 子集） */
export interface ReviewItem {
  id: number
  /** 后端 SNAKE_CASE：user_id */
  user_id: number
  title: string
  type: number
  labels: string
  status: WmNewsStatusEnum
  /** 后端 SNAKE_CASE：publish_time / submited_time / created_time / channel_id / article_id */
  publish_time: string | null
  reason: string | null
  images: string | null
  channel_id: number
  submited_time: string | null
  created_time: string | null
  /** 正文：JSON 块数组 [{type:'text'|'image', value}]，详情接口返回 */
  content?: string
  article_id?: number | null
}

/**
 * 菜单（ad_menu）。id 按全局 IdEncrypt 契约输出密文串，保存时原样回传即可解密
 */
export interface MenuItem {
  id: number | string
  name: string
  code: string
  parent_id: number | string | null
  created_time?: string
}

/** 角色（ad_role） */
export interface RoleItem {
  id: number | string
  name: string
  description: string
  /** 启用 / 禁用（后端 Boolean 输出 true/false） */
  is_enable: boolean
  created_time?: string
}

/** 审核列表查询参数 */
export interface ReviewPageQuery {
  page: number
  size: number
  statusList: WmNewsStatusEnum[]
  keyWord?: string
}
