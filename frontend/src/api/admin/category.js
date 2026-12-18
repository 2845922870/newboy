import request from '@/utils/request'

/* 服务分类管理 */
export function serviceCategories() {
  return request({ url: '/admin/service-categories', method: 'get' })
}
export function addServiceCategory(data) {
  return request({ url: '/admin/service-categories', method: 'post', data })
}
export function updateServiceCategory(id, data) {
  return request({ url: `/admin/service-categories/${id}`, method: 'put', data })
}
export function deleteServiceCategory(id) {
  return request({ url: `/admin/service-categories/${id}`, method: 'delete' })
}
