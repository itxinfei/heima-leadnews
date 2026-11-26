import request from '../utils/request'

/** 频道（对应 ad_channel / AdChannel） */
export interface Channel {
  id: number
  name: string
  description?: string
  /** 是否默认频道（后端 SNAKE_CASE：is_default） */
  is_default?: boolean
  status?: boolean
  ord?: number
  /** 后端 SNAKE_CASE：created_time */
  created_time?: string
}

export type ChannelPayload = Omit<Channel, 'id' | 'created_time'> & { id?: number }

/** 频道列表 */
export function getChannelList(): Promise<Channel[]> {
  return request.post('/api/v1/channel/channels')
}

/** 新增/编辑频道（WM-F08） */
export function saveChannel(payload: ChannelPayload): Promise<Channel> {
  return request.post('/api/v1/channel/save', payload)
}

/** 删除频道（被文章引用时后端拒绝） */
export function delChannel(id: number): Promise<void> {
  return request.post('/api/v1/channel/del', { id })
}
