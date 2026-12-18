import request from '@/utils/request'

export function userPage(params) {
  return request({ url: '/admin/users', method: 'get', params })
}
export function updateUserStatus(id, status) {
  return request({ url: `/admin/users/${id}/status`, method: 'put', params: { status } })
}
export function userDetail(id) {
  return request({ url: `/admin/users/${id}`, method: 'get' })
}
