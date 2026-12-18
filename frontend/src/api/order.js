import request from '@/utils/request'

export function createOrder(data) {
  return request({ url: '/orders', method: 'post', data })
}
export function myOrders() {
  return request({ url: '/orders/my', method: 'get' })
}
export function orderDetail(id) {
  return request({ url: `/orders/${id}`, method: 'get' })
}
export function payOrder(id, payType) {
  return request({ url: `/orders/${id}/pay`, method: 'post', params: { payType } })
}
export function cancelOrder(id) {
  return request({ url: `/orders/${id}/cancel`, method: 'put' })
}
