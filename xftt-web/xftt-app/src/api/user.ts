import { request } from '../utils/request'
import type {
  LoginParams,
  LoginResult,
  PageResult,
  UserCenter,
  ProfilePayload,
  CertificationPayload,
} from '../types/api'

/**
 * APP-F06：登录（与 xftt-login v2 端点一致）
 * 注：v1 的 /api/v1/user/login 在服务端不存在，避免 404 统一走 v2 login_auth
 */
export function login(params: LoginParams): Promise<LoginResult> {
  return request<LoginResult>('/v2/login/login_auth', { method: 'POST', data: params })
}

/** 用户中心聚合（APP-F09）：关注数 / 粉丝数 / 收藏数 + 资料 */
export function getUserCenter(): Promise<UserCenter> {
  return request<UserCenter>('/v1/user/user_center')
}

/** APP-F12：资料编辑（昵称/头像/性别） */
export function updateProfile(payload: ProfilePayload): Promise<void> {
  return request<void>('/v1/user/profile', { method: 'POST', data: payload })
}

/** APP-F12：实名认证提交（提交后进入待审核，由 AD-F09 审核） */
export function submitCertification(payload: CertificationPayload): Promise<void> {
  return request<void>('/v1/user/certification', { method: 'POST', data: payload })
}

/** 关注记录（我的关注，后端实体 SNAKE_CASE 出参） */
export interface UserFollowItem {
  id: number
  user_id: number
  follow_id: number
  follow_name: string
  level?: number
  is_notice?: boolean
  created_time?: string
}

/** 粉丝记录（我的粉丝，后端实体 SNAKE_CASE 出参） */
export interface UserFanItem {
  id: number
  user_id: number
  fans_id: number
  fans_name: string
  level?: number
  created_time?: string
}

/** 收藏文章（后端 Map 手工组装回填标题/封面/作者，键为 camelCase；articleId/authorId 加密） */
export interface CollectionItem {
  articleId: number
  title?: string
  images?: string
  authorName?: string
  authorId?: number
  publishTime?: string
  collectionTime?: string
}

export function getFollows(page = 1, size = 10): Promise<PageResult<UserFollowItem>> {
  return request<PageResult<UserFollowItem>>('/v1/user/follows', { data: { page, size } })
}

export function getFans(page = 1, size = 10): Promise<PageResult<UserFanItem>> {
  return request<PageResult<UserFanItem>>('/v1/user/fans', { data: { page, size } })
}

export function getCollections(page = 1, size = 10): Promise<PageResult<CollectionItem>> {
  return request<PageResult<CollectionItem>>('/v1/user/collections', { data: { page, size } })
}

/**
 * 收藏 / 取消收藏（APP-F10）
 * @param articleId 文章ID
 * @param operation 0 收藏，1 取消收藏
 */
// articleId 支持加密串：后端 CollectionDto.articleId 带 @IdEncrypt，输入解密
export function saveCollection(articleId: number | string, operation: 0 | 1): Promise<void> {
  return request<void>('/v1/user/collection', {
    method: 'POST',
    data: { articleId, operation },
  })
}

/** 关注 / 取消关注（operation 0 关注，1 取消）；authorId 与 userId 二选一 */
export function followUser(params: {
  authorId?: number
  userId?: number
  articleId?: number
  operation: 0 | 1
}): Promise<void> {
  return request<void>('/v1/user/user_follow', { method: 'POST', data: params })
}
