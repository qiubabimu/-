import request from '@/utils/request'

export function getAllRecords(params) {
  return request.get('/records/all', { params })
}

export function deleteRecord(id) {
  return request.delete(`/records/${id}`)
}
