import request from '../utils/request'

/**
 * 图文统计行（后端 wm_news_statistics，全局 SNAKE_CASE 出参）
 * 说明：userId/id 出参被加密，页面用不到，故不声明。
 */
export interface StatisticItem {
  article: number
  read_count: number
  comment: number
  follow: number
  collection: number
  forward: number
  likes: number
  unlikes: number
  unfollow: number
  created_time: string
}

/**
 * 查询图文统计（WM-F09）
 * @param type 0 当日；1 自定义区间（需 stime/etime，yyyy-MM-dd）
 */
export function getStatistics(type: number, stime?: string, etime?: string): Promise<StatisticItem[]> {
  return request.post('/api/v1/statistics/news', { type, stime, etime })
}
