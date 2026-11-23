import request from '@/utils/request'
import { useUserStore } from '@/stores/user'
import axios from 'axios'

export function getAllStatistics(params) {
  return request.get('/statistics/all', { params })
}

export function getBatchReport(id) {
  return request.get(`/statistics/batch/${id}`)
}

export async function exportRecords(params) {
  const user = useUserStore()
  const response = await axios.get('/api/statistics/export', {
    params,
    responseType: 'blob',
    headers: { Authorization: `Bearer ${user.token}` }
  })
  const blob = new Blob([response.data])
  const url = window.URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = `报工记录.xlsx`
  a.click()
  window.URL.revokeObjectURL(url)
}
