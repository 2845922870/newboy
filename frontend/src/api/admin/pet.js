import request from '@/utils/request'

export function petPage(params) {
  return request({ url: '/admin/pets', method: 'get', params })
}

export function updatePet(id, data) {
  return request({ url: `/admin/pets/${id}`, method: 'put', data })
}

export function deletePet(id) {
  return request({ url: `/admin/pets/${id}`, method: 'delete' })
}
