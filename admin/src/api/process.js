import request from '@/utils/request'

export function getProcesses(params) {
  return request.get('/processes', { params })
}

export function createProcess(data) {
  return request.post('/processes', data)
}

export function updateProcess(id, data) {
  return request.put(`/processes/${id}`, data)
}

export function deleteProcess(id) {
  return request.delete(`/processes/${id}`)
}
