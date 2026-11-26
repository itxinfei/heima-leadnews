/** 后端统一响应结构（SNAKE_CASE 契约） */
export interface ApiResponse<T> {
  code: number
  error_message: string | null
  data: T
}

export interface PageResult<T> {
  /** 后端分页协议（SNAKE_CASE）：current_page / size / total / data */
  current_page: number
  size: number
  total: number
  data: T[]
}

export interface LoginParams {
  name: string
  password: string
}

/** 登录用户（后端出参 data.user 子集，SNAKE_CASE；media=WmUser） */
export interface LoginUser {
  id: number
  name?: string
  phone?: string | null
}

export interface LoginResult {
  token: string
  user: LoginUser
}

export interface NewsItem {
  id: number
  title: string
  status: number
  /** 后端 SNAKE_CASE：created_time */
  create_time: string
  type: number
}

/**
 * 文章状态文案唯一口径，对齐后端 WmMediaConstans：
 * 0 草稿 / 1 待审核 / 2 审核失败 / 3 需人工审核 / 8 审核通过 / 9 已发布
 * 注意：xftt-admin 端有一份同名常量，改动需两端同步
 */
export const NEWS_STATUS_TEXT: Record<number, string> = {
  0: '草稿',
  1: '待审核',
  2: '审核失败',
  3: '需人工审核',
  8: '审核通过',
  9: '已发布',
}

export interface MaterialItem {
  id: number
  url: string
  type: number
  create_time: string
  /** 后端 SNAKE_CASE：is_collection，1=已收藏 */
  is_collection: number
}
