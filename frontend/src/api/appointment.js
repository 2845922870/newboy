import request from '@/utils/request'

export function createAppointment(data) {
  return request({ url: '/appointments', method: 'post', data })
}
export function myAppointments() {
  return request({ url: '/appointments/my', method: 'get' })
}
export function cancelAppointment(id) {
  return request({ url: `/appointments/${id}/cancel`, method: 'put' })
}
