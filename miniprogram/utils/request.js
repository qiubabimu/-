const app = getApp()

function request(options) {
  const token = wx.getStorageSync('token')
  const silent = !!options.silent
  return new Promise((resolve, reject) => {
    wx.request({
      url: `${app.globalData.baseUrl}${options.url}`,
      method: options.method || 'GET',
      data: options.data || {},
      header: {
        'Content-Type': 'application/json',
        Authorization: token ? `Bearer ${token}` : '',
        ...(options.header || {})
      },
      success(res) {
        const body = res.data || {}
        const msg = body.message || '请求失败'
        const isLoginApi = (options.url || '').indexOf('/api/auth/login') >= 0

        // 登录接口的业务失败不要当成“未登录踢出”
        if (!isLoginApi && (res.statusCode === 401 || body.code === 401)) {
          wx.removeStorageSync('token')
          wx.removeStorageSync('userInfo')
          if (!silent) {
            wx.showToast({ title: msg || '请重新登录', icon: 'none' })
          }
          wx.reLaunch({ url: '/pages/login/login' })
          reject(Object.assign(new Error(msg), { code: 401, message: msg }))
          return
        }

        if (body.code !== 200) {
          if (!silent) {
            wx.showToast({ title: msg, icon: 'none', duration: 2500 })
          }
          reject(Object.assign(new Error(msg), { code: body.code, message: msg }))
          return
        }
        resolve(body.data)
      },
      fail(err) {
        if (!silent) {
          wx.showToast({ title: '网络异常，请检查服务是否启动', icon: 'none' })
        }
        reject(Object.assign(new Error('网络异常'), { code: -1, message: '网络异常，请检查服务是否启动' }))
      }
    })
  })
}

module.exports = {
  get: (url, data, opts) => request({ url, method: 'GET', data, ...(opts || {}) }),
  post: (url, data, opts) => request({ url, method: 'POST', data, ...(opts || {}) }),
  put: (url, data, opts) => request({ url, method: 'PUT', data, ...(opts || {}) }),
  del: (url, data, opts) => request({ url, method: 'DELETE', data, ...(opts || {}) })
}
