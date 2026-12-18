import request from '@/utils/request'

export function orderPage(params) {
  return request({ url: '/admin/orders', method: 'get', params })
}
export function updateOrderStatus(id, status) {
  return request({ url: `/admin/orders/${id}/status`, method: 'put', params: { status } })
}
export function assignOrder(id, params) {
  return request({ url: `/admin/orders/${id}/assign`, method: 'put', params })
}
