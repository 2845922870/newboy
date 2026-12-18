import request from '@/utils/request'

export function overview() {
  return request({ url: '/admin/statistics/overview', method: 'get' })
}
export function ordersStatistics(params) {
  return request({ url: '/admin/statistics/orders', method: 'get', params })
}
export function revenueStatistics(params) {
  return request({ url: '/admin/statistics/revenue', method: 'get', params })
}
