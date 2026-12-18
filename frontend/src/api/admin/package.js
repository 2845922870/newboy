import request from '@/utils/request'

export function packagePage(params) {
  return request({ url: '/admin/packages', method: 'get', params })
}
export function packageDetail(id) {
  return request({ url: `/admin/packages/${id}`, method: 'get' })
}
export function addPackage(data) {
  return request({ url: '/admin/packages', method: 'post', data })
}
export function updatePackage(id, data) {
  return request({ url: `/admin/packages/${id}`, method: 'put', data })
}
export function deletePackage(id) {
  return request({ url: `/admin/packages/${id}`, method: 'delete' })
}
export function updatePackageStatus(id, status) {
  return request({ url: `/admin/packages/${id}/status`, method: 'put', data: { status } })
}
