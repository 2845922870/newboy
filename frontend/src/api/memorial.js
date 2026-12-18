import request from '@/utils/request'

export function publicMemorials(params) {
  return request({ url: '/memorials', method: 'get', params })
}
export function memorialDetail(id) {
  return request({ url: `/memorials/${id}`, method: 'get' })
}
export function createMemorial(data) {
  return request({ url: '/memorials', method: 'post', data })
}
export function updateMemorial(id, data) {
  return request({ url: `/memorials/${id}`, method: 'put', data })
}
export function deleteMemorial(id) {
  return request({ url: `/memorials/${id}`, method: 'delete' })
}
export function memorialMessages(id) {
  return request({ url: `/memorials/${id}/messages`, method: 'get' })
}
export function addMemorialMessage(id, data) {
  return request({ url: `/memorials/${id}/messages`, method: 'post', data })
}
export function myMemorials() {
  return request({ url: '/memorials/my', method: 'get' })
}
export function addMemorialContent(id, params) {
  return request({ url: `/memorials/${id}/contents`, method: 'post', params })
}
