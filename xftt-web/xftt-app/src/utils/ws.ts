import { getToken } from './request'
import type { MessageItem } from '../api/message'

/** user 服务 WebSocket 端口（内部约定，与 application.properties 规划一致） */
const WS_PORT = 9005

let connected = false
let opening = false

/** WS 地址：H5 直连当前主机的 user 服务；其它端用 VITE_WS_URL 显式指定（原生打包前需配置） */
function resolveSocketUrl(): string {
  let base = (import.meta.env.VITE_WS_URL as string) || ''
  // #ifdef H5
  if (!base) {
    const protocol = document.location.protocol === 'https:' ? 'wss:' : 'ws:'
    base = `${protocol}//${document.location.hostname}:${WS_PORT}`
  }
  // #endif
  if (!base) {
    base = `ws://localhost:${WS_PORT}`
  }
  const token = getToken()
  return `${base}/ws?token=${encodeURIComponent(token)}`
}

/**
 * 建立消息长连接（APP-F15）。
 * 收到服务端推送后通过 uni.$emit('message:new', msg) 广播，页面自行刷新未读/列表。
 * 已连接或正在连接时重复调用无副作用。
 */
export function connectMessageSocket(): void {
  if (connected || opening) return
  const token = getToken()
  if (!token) return
  opening = true
  uni.connectSocket({ url: resolveSocketUrl() })
  uni.onSocketOpen(() => {
    connected = true
    opening = false
  })
  uni.onSocketMessage((res) => {
    const data = typeof res.data === 'string' ? res.data : ''
    if (data === 'pong' || !data) {
      return
    }
    try {
      const msg = JSON.parse(data) as MessageItem
      uni.$emit('message:new', msg)
    } catch {
      // 非 JSON 帧直接忽略
    }
  })
  uni.onSocketClose(() => {
    connected = false
    opening = false
  })
  uni.onSocketError(() => {
    connected = false
    opening = false
  })
}

/** 主动断开（退出登录/页面卸载时调用） */
export function disconnectMessageSocket(): void {
  if (!connected && !opening) return
  try {
    uni.closeSocket()
  } catch {
    // 已断开时忽略
  }
  connected = false
  opening = false
}
