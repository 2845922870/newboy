import request from '@/utils/request'

export function appointmentPage(params) {
  return request({ url: '/admin/appointments', method: 'get', params })
}
export function confirmAppointment(id) {
  return request({ url: `/admin/appointments/${id}/confirm`, method: 'put' })
}
export function completeAppointment(id) {
  return request({ url: `/admin/appointments/${id}/complete`, method: 'put' })
}
export function cancelAppointment(id) {
  return request({ url: `/admin/appointments/${id}/cancel`, method: 'put' })
}
