import request from '@/utils/request'

export function getWorkers(params) {
  return request.get('/workers', { params })
}

export function createWorker(data) {
  return request.post('/workers', data)
}

export function updateWorker(id, data) {
  return request.put(`/workers/${id}`, data)
}

export function deleteWorker(id) {
  return request.delete(`/workers/${id}`)
}

export function resetPassword(id) {
  return request.post(`/workers/${id}/resetPassword`)
}

export function getWorkerProcesses(id) {
  return request.get(`/workers/${id}/processes`)
}

export function configWorkerProcesses(id, processIds) {
  return request.put(`/workers/${id}/processes`, { processIds })
}
