import axios from 'axios'
import { ElMessage } from 'element-plus'
import type { ApiResponse } from '../types/api'

// baseURL 置空：所有请求路径在 api/*.ts 中写完整后端契约路径，避免 /api 前缀与网关/服务路径冲突
const instance = axios.create({ baseURL: '', timeout: 10000 })

/** 后端全局契约为 SNAKE_CASE，请求体统一转 snake_case */
function toSnakeKey(key: string): string {
  return key.replace(/[A-Z]/g, (c) => '_' + c.toLowerCase())
}

function snakeCaseData(data: unknown): unknown {
  if (Array.isArray(data)) return data.map(snakeCaseData)
  if (data && typeof data === 'object' && !(data instanceof FormData)) {
    return Object.fromEntries(
      Object.entries(data as Record<string, unknown>).map(([k, v]) => [toSnakeKey(k), snakeCaseData(v)]),
    )
  }
  return data
}

instance.interceptors.request.use((config) => {
  const token = localStorage.getItem('xftt-wm-token')
  if (token) {
    // 后端 WmTokenFilter 读取 token 头（兼容保留 Authorization）
    config.headers.token = token
    config.headers.Authorization = token
  }
  if (config.data && typeof config.data === 'object' && !(config.data instanceof FormData)) {
    config.data = snakeCaseData(config.data)
  }
  return config
})

instance.interceptors.response.use(
  (response) => {
    const body = response.data as ApiResponse<unknown>
    if (body.code === 0) {
      // 分页协议（current_page/size/total/data）：保留完整外壳给页面，与列表类接口的数组语义区分
      if (body && typeof body === 'object' && 'current_page' in body && 'data' in body) {
        return body as never
      }
      return body.data as never
    }
    ElMessage.error(body.error_message || '请求失败')
    return Promise.reject(new Error(body.error_message || '请求失败'))
  },
  (error) => {
    ElMessage.error('网络异常')
    return Promise.reject(error)
  },
)

export default instance
