import request from '@/utils/request'

export function memorialPage(params) {
  return request({ url: '/admin/memorials', method: 'get', params })
}
export function updateMemorialStatus(id, status) {
  return request({ url: `/admin/memorials/${id}/status`, method: 'put', params: { status } })
}
export function deleteMemorial(id) {
  return request({ url: `/admin/memorials/${id}`, method: 'delete' })
}
