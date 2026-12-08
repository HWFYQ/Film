export function formatDate(date) {
  if (!date) return '-'
  const d = new Date(date)
  return d.toLocaleDateString('zh-CN')
}

export function formatDateTime(date) {
  if (!date) return '-'
  const d = new Date(date)
  return d.toLocaleString('zh-CN')
}

export function formatTime(date) {
  if (!date) return '-'
  const d = new Date(date)
  return d.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
}

export function formatPrice(price) {
  if (price === null || price === undefined) return '¥0.00'
  return `¥${parseFloat(price).toFixed(2)}`
}

export function formatNumber(num) {
  if (!num) return '0'
  return num.toLocaleString()
}

export function truncateText(text, maxLength = 50) {
  if (!text) return '-'
  if (text.length <= maxLength) return text
  return text.slice(0, maxLength) + '...'
}