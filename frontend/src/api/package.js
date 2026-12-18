import request from '@/utils/request'

export function packageList() {
  return request({ url: '/packages', method: 'get' })
}

// 按服务ID查询包含该服务的套餐
export function packageListByService(serviceId) {
  return request({ url: '/packages', method: 'get', params: { serviceId } })
}

export function packageDetail(id) {
  return request({ url: `/packages/${id}`, method: 'get' })
}
