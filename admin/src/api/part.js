import request from '@/utils/request'

export function getParts(params) {
  return request.get('/parts', { params })
}

export function createPart(data) {
  return request.post('/parts', data)
}

export function updatePart(id, data) {
  return request.put(`/parts/${id}`, data)
}

export function deletePart(id) {
  return request.delete(`/parts/${id}`)
}

export function getPartProcesses(id) {
  return request.get(`/parts/${id}/processes`)
}

export function bindPartProcess(id, data) {
  return request.post(`/parts/${id}/processes`, data)
}

export function updatePartProcessSort(id, pid, sortOrder) {
  return request.put(`/parts/${id}/processes/${pid}`, { sortOrder })
}

export function unbindPartProcess(id, pid) {
  return request.delete(`/parts/${id}/processes/${pid}`)
}
