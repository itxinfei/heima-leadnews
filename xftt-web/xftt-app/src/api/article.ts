import { request } from '../utils/request'
import type { ArticleDetail, ArticleItem } from '../types/api'

export interface ArticlePageQuery {
  page: number
  size: number
  /** 频道筛选：后端 ArticleHomeDto.tag，取值即 ad_channel.id（'__all__' 表示全部） */
  tag?: number | string
}

/**
 * APP-F01：信息流列表（含 APP-F18 卡片三形态所需 layout/images 字段）
 * 说明：后端 /api/v1/article/load 直接返回数组（非分页对象），此处保持真实契约
 */
export function getPage(query: ArticlePageQuery): Promise<ArticleItem[]> {
  return request<ArticleItem[]>('/v1/article/load', { method: 'POST', data: query as unknown }) as Promise<ArticleItem[]>
}

/** APP-F03 + F19：文章详情（扁平端点，id 支持加密串/明文数字） */
export function getDetail(id: number | string): Promise<ArticleDetail> {
  return request<ArticleDetail>(`/v1/article/${id}`)
}
