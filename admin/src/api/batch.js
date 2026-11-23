import request from '@/utils/request'

export function getBatches(params) {
  return request.get('/batches', { params })
}

export function createBatch(data) {
  return request.post('/batches', data)
}

export function getBatchDetail(id) {
  return request.get(`/batches/${id}`)
}

export function getBatchProgress(id) {
  return request.get(`/batches/${id}/progress`)
}

export function updateBatchStatus(id, status) {
  return request.put(`/batches/${id}/status`, { status })
}

export function deleteBatch(id) {
  return request.delete(`/batches/${id}`)
}
