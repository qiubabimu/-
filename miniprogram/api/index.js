const request = require('../utils/request')

function login(data) {
  return request.post('/api/auth/login', data, { silent: true })
}

function changePassword(data) {
  return request.post('/api/auth/changePassword', data)
}

function getProfile() {
  return request.get('/api/workers/me')
}

function getMyProcesses() {
  return request.get('/api/workers/me/processes')
}

function getParts(status = 1) {
  return request.get('/api/parts', { status })
}

function getPartProcesses(partId) {
  return request.get(`/api/parts/${partId}/processes`)
}

function getAvailableBatches(partId) {
  return request.get('/api/batches/available', partId ? { partId } : {})
}

function submitRecord(data) {
  return request.post('/api/records/submit', data)
}

function getMyRecords(params) {
  return request.get('/api/records/my', params)
}

function getWorkerSummary(params) {
  return request.get('/api/statistics/worker', params)
}

function getWorkerDaily(params) {
  return request.get('/api/statistics/worker/daily', params)
}

function getWorkerByProcess(params) {
  return request.get('/api/statistics/worker/byProcess', params)
}

module.exports = {
  login,
  changePassword,
  getProfile,
  getMyProcesses,
  getParts,
  getPartProcesses,
  getAvailableBatches,
  submitRecord,
  getMyRecords,
  getWorkerSummary,
  getWorkerDaily,
  getWorkerByProcess
}
