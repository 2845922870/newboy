import request from '@/utils/request'

export function serviceList(categoryId) {
  return request({ url: '/services', method: 'get', params: { categoryId } })
}
export function serviceDetail(id) {
  return request({ url: `/services/${id}`, method: 'get' })
}
export function serviceCategories() {
  return request({ url: '/service-categories', method: 'get' })
}
