import request from '@/utils/request'

export function logPage(params) {
  return request({ url: '/admin/logs', method: 'get', params })
}
