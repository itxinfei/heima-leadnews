/** 后端统一响应结构（SNAKE_CASE 契约） */
export interface ApiResponse<T> {
  code: number
  error_message: string | null
  data: T
}

export interface PageResult<T> {
  /** 后端分页协议：current_page / size / total / data */
  currentPage: number
  size: number
  total: number
  data: T[]
}

export interface LoginParams {
  name: string
  password: string
}

export interface LoginResult {
  token: string
  userId: number
  name?: string
}

export interface NewsItem {
  id: number
  title: string
  status: number
  createTime: string
  type: number
}

export interface MaterialItem {
  id: number
  url: string
  type: number
  createTime: string
}
