import axios from 'axios'
import { ElMessage } from 'element-plus'
import type { ApiResponse } from '../types/api'

// baseURL 置空：所有请求路径在 api/*.ts 中写完整后端契约路径，避免 /api 前缀与网关/服务路径冲突
const instance = axios.create({ baseURL: '', timeout: 10000 })

/** 请求体 camelCase → snake_case（后端 Jackson 全局 SNAKE_CASE，camelCase 未知字段会 400） */
function toSnakeKey(key: string): string {
  return key.replace(/[A-Z]/g, (m) => `_${m.toLowerCase()}`)
}
function snakeCaseData(data: any): any {
  if (Array.isArray(data)) return data.map(snakeCaseData)
  if (data !== null && typeof data === 'object' && !(data instanceof FormData)) {
    const out: Record<string, unknown> = {}
    for (const [k, v] of Object.entries(data)) out[toSnakeKey(k)] = snakeCaseData(v)
    return out
  }
  return data
}

instance.interceptors.request.use((config) => {
  const token = localStorage.getItem('xftt-admin-token')
  if (token) {
    config.headers.Authorization = token
    // 后端 AdminTokenFilter 读取小写 token 头，补齐以对齐（否则 /api/v1/admin/* 返回 code=52）
    config.headers.token = token
  }
  // 后端契约统一 snake_case，请求体做深转换
  if (config.data) config.data = snakeCaseData(config.data)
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
