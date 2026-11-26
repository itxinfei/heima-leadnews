import { request } from '../utils/request'

/** 频道选项 */
export interface ChannelOption {
  id: number | string
  name: string
}

/** 用户频道偏好项（ap_user_channel，id/channel_id 为密文） */
export interface UserChannelItem {
  id: number | string
  channel_id: number | string
  name: string
  ord: number
}

/** 本地兜底频道（含固定首位的「推荐」），接口不可用时保持首页可用 */
export const DEFAULT_CHANNELS: ChannelOption[] = [
  { id: 0, name: '推荐' },
  { id: 1, name: '热点' },
  { id: 2, name: '科技' },
  { id: 3, name: '财经' },
  { id: 4, name: '娱乐' },
  { id: 5, name: '体育' },
  { id: 6, name: '汽车' },
  { id: 7, name: '教育' },
]

/** 固定首位「推荐」频道（id=0，非 ad_channel 真实记录） */
export const RECOMMEND_CHANNEL: ChannelOption = { id: 0, name: '推荐' }

/** 频道接口可降级：失败时首页使用 DEFAULT_CHANNELS 兜底，不弹错误提示 */
export function getChannelList(): Promise<ChannelOption[]> {
  return request<ChannelOption[]>('/v1/channel/list', { silent: true })
}

/** APP-F21：当前登录用户的频道偏好；未登录返回 code=52 */
export function getUserChannelList(): Promise<UserChannelItem[]> {
  return request<UserChannelItem[]>('/v1/channel/user/list', { silent: true })
}

/** APP-F21：全量覆盖保存用户频道偏好 */
export function saveUserChannelList(
  list: Array<{ channel_id: number | string; name: string; ord: number }>,
): Promise<string> {
  return request<string>('/v1/channel/user/save', { method: 'POST', data: list })
}
