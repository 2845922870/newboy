import request from '@/utils/request'

export function myPets() {
  return request({ url: '/pets', method: 'get' })
}
export function petDetail(id) {
  return request({ url: `/pets/${id}`, method: 'get' })
}
export function addPet(data) {
  return request({ url: '/pets', method: 'post', data })
}
export function updatePet(id, data) {
  return request({ url: `/pets/${id}`, method: 'put', data })
}
export function deletePet(id) {
  return request({ url: `/pets/${id}`, method: 'delete' })
}
