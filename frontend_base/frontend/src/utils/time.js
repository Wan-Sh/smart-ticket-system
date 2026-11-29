/** 统一时间展示：后端返回 2026-11-24T09:21:00，展示为 2026-11-24 09:21:00。 */
export function formatTime(value) {
  if (!value) return ''
  return String(value).replace('T', ' ').slice(0, 19)
}
