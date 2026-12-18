import request from '@/utils/request'

export function addReview(data) {
  return request({ url: '/reviews', method: 'post', data })
}
export function getReviewByOrder(orderId) {
  return request({ url: `/reviews/order/${orderId}`, method: 'get' })
}
export function listReviewsByService(serviceId) {
  return request({ url: `/reviews/service/${serviceId}`, method: 'get' })
}
