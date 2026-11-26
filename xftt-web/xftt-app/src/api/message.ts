import { request } from '../utils/request'
import type { PageResult } from '../types/api'

/** APP-F15 消息项（后端 ap_user_message 出参；SNAKE_CASE，id 由全局契约加密） */
export interface MessageItem {
  /** 消息 id（密文串） */
  id: string
  /** 接收人 id（明文） */
  user_id?: number
  /** 触发人 id（明文，系统消息可为空） */
  sender_id?: number
  sender_name?: string
  /** 消息类型，见 MessageType 常量 */
  type: number
  content: string
  is_read: boolean
  created_time: string
}

/** 消息分页（统一外壳 current_page/size/total/data） */
export function getMessageList(page: number, size = 10): Promise<PageResult<MessageItem>> {
  return request<PageResult<MessageItem>>('/v1/user/message/list', { data: { page, size } })
}

/** 未读数 */
export function getUnreadCount(): Promise<{ unread_count: number }> {
  return request<{ unread_count: number }>('/v1/user/message/unread_count')
}

/** 全部标记已读 */
export function readAllMessages(): Promise<void> {
  return request<void>('/v1/user/message/read_all', { method: 'POST' })
}
