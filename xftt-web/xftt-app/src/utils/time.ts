/**
 * 相对时间格式化（APP-F22）
 * 刚刚 / x分钟前 / x小时前 / x天前；超过 7 天回退为 YYYY-MM-DD。
 */
export function formatRelativeTime(value?: string | number | null): string {
  if (!value) return ''
  const date = new Date(value)
  const time = date.getTime()
  if (Number.isNaN(time)) return ''

  const diff = Date.now() - time
  if (diff < 0) {
    return toDate(date)
  }
  const minutes = Math.floor(diff / 60000)
  if (minutes < 1) return '刚刚'
  if (minutes < 60) return `${minutes}分钟前`
  const hours = Math.floor(minutes / 60)
  if (hours < 24) return `${hours}小时前`
  const days = Math.floor(hours / 24)
  if (days < 7) return `${days}天前`
  return toDate(date)
}

function toDate(date: Date): string {
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${date.getFullYear()}-${month}-${day}`
}
