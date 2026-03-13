import http from './http'

export function fetchSchedules(params) {
  return http.get('/api/schedules', { params })
}

export function createSchedule(payload) {
  return http.post('/api/schedules', payload)
}

export function updateSchedule(id, payload) {
  return http.put(`/api/schedules/${id}`, payload)
}

export function updateScheduleStatus(id, status) {
  return http.put(`/api/schedules/${id}/status`, { status })
}
