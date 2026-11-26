/**
 * 已读文章本地标记（APP-F22）。
 * 只存文章 id（加密串/明文均可），最多保留 500 条，超出丢弃最旧。
 */
const STORAGE_KEY = 'read-articles'
const MAX_SIZE = 500

function load(): string[] {
  try {
    const raw = uni.getStorageSync(STORAGE_KEY)
    const list: unknown = JSON.parse(typeof raw === 'string' ? raw : '[]')
    if (!Array.isArray(list)) return []
    return list.filter((item): item is string => typeof item === 'string')
  } catch {
    return []
  }
}

/** 已读 id 集合（供列表渲染判断置灰） */
export function getReadIds(): Set<string> {
  return new Set(load())
}

/** 标记某篇文章已读 */
export function markRead(id: number | string): void {
  const key = String(id)
  const list = load()
  if (list.includes(key)) return
  list.unshift(key)
  uni.setStorageSync(STORAGE_KEY, JSON.stringify(list.slice(0, MAX_SIZE)))
}
