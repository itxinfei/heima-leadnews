import request from '../utils/request'

/**
 * 粉丝行（ap_user_fan，全局 SNAKE_CASE 出参）
 * 说明：id/user_id/fans_id 出参被加密，页面用不到，故不声明为可用值。
 */
export interface FanItem {
  id: string
  user_id: string
  fans_id: string
  fans_name: string
  level: number
  created_time: string | null
  is_display: boolean
  is_shield_letter: boolean
  is_shield_comment: boolean
  /** 当前作者是否也关注了该粉丝（互相关注） */
  is_follow: boolean
}

export interface FanPage {
  current_page: number
  size: number
  total: number
  data: FanItem[]
}

/**
 * 当前登录作者的粉丝分页（WM-F10）
 */
export function getFans(page: number, size: number): Promise<FanPage> {
  return request.get('/api/v1/media/fans', { params: { page, size } })
}
