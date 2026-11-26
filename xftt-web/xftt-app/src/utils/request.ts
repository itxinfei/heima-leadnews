import type { ApiResponse } from '../types/api'

/** 网关统一入口：dev 走 vite proxy（/xftt-*），生产由 VITE_API_BASE_URL 指定网关地址 */
const BASE_URL = import.meta.env.VITE_API_BASE_URL || ''
const TOKEN_KEY = 'xftt-token'

/**
 * 服务名 → 网关注解前缀。
 * 说明：SCG5 经 Nacos discovery locator 转发，真实路径为 /{service}/api/{version}/{service}/...
 */
const SERVICE_PREFIX: Record<string, string> = {
  article: 'xftt-article',
  comment: 'xftt-article',
  channel: 'xftt-article',
  behavior: 'xftt-behavior',
  user: 'xftt-user',
  media: 'xftt-media',
  admin: 'xftt-admin',
  login: 'xftt-login',
}

/**
 * 将业务路径解析为网关可路由的完整路径。
 * 兼容 article/load 与 /v1/article/load 两种写法，版本号缺省 v1；
 * 必须保留 service 段：正则只吃掉了它，重组时要补回来，否则 /article/load 会变成 /load。
 */
function resolveUrl(url: string): string {
  const matched = url.match(/^\/?(v\d+\/)?(article|comment|channel|behavior|user|media|admin|login)(\/.*)$/)
  if (!matched) {
    return BASE_URL + url
  }
  // /v2/login/login_auth 必须保持 v2，不能一律降级成 v1
  const version = matched[1] ? matched[1].replace(/\/$/, '') : 'v1'
  const service = matched[2]
  const path = matched[3]
  return `${BASE_URL}/${SERVICE_PREFIX[service]}/api/${version}/${service}${path}`
}

export function getToken(): string {
  return uni.getStorageSync(TOKEN_KEY) || ''
}

export function setToken(token: string): void {
  uni.setStorageSync(TOKEN_KEY, token)
}

export function clearToken(): void {
  uni.removeStorageSync(TOKEN_KEY)
}

/** 后端全局契约为 SNAKE_CASE：请求体字段名统一 camelCase → snake_case */
function toSnakeKey(key: string): string {
  return key.replace(/[A-Z]/g, (c) => '_' + c.toLowerCase())
}

function snakeCaseData(value: unknown): unknown {
  if (Array.isArray(value)) {
    return value.map(snakeCaseData)
  }
  if (value && typeof value === 'object') {
    const result: Record<string, unknown> = {}
    Object.keys(value as Record<string, unknown>).forEach((key) => {
      result[toSnakeKey(key)] = snakeCaseData((value as Record<string, unknown>)[key])
    })
    return result
  }
  return value
}

/** 统一请求封装：解包 ApiResponse，业务失败时提示并 reject；silent 时不弹提示（用于可降级的接口） */
export function request<T>(
  url: string,
  options: { method?: 'GET' | 'POST'; data?: unknown; silent?: boolean } = {},
): Promise<T> {
  const token = getToken()
  const fullUrl = resolveUrl(url)
  return new Promise<T>((resolve, reject) => {
    uni.request({
      url: fullUrl,
      method: options.method || 'GET',
      data: options.data !== undefined ? (snakeCaseData(options.data) as Record<string, unknown>) : undefined,
      // 后端 AppTokenFilter 读取的鉴权头为 token
      header: token ? { token } : undefined,
      success: (res) => {
        const body = res.data as ApiResponse<T>
        if (body && body.code === 0) {
          // 分页协议（current_page/size/total/data）：透传完整外壳，与列表类接口的数组语义区分
          if (typeof body === 'object' && 'current_page' in body && 'data' in body) {
            resolve(body as unknown as T)
          } else {
            resolve(body.data)
          }
        } else {
          if (!options.silent) {
            uni.showToast({ title: body?.error_message || '请求失败', icon: 'none' })
          }
          reject(new Error(body?.error_message || '请求失败'))
        }
      },
      fail: (err) => {
        if (!options.silent) {
          uni.showToast({ title: '网络异常', icon: 'none' })
        }
        reject(err)
      },
    })
  })
}
