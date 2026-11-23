import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import router from '@/router'

const request = axios.create({
  baseURL: '/api',
  timeout: 30000
})

request.interceptors.request.use((config) => {
  const user = useUserStore()
  if (user.token) {
    config.headers.Authorization = `Bearer ${user.token}`
  }
  return config
})

request.interceptors.response.use(
  (response) => {
    // blob download
    if (response.config.responseType === 'blob') {
      return response
    }
    const res = response.data
    if (res.code !== 200) {
      const url = response.config.url || ''
      const isLogin = url.includes('/auth/login')
      if (!isLogin) {
        ElMessage.error(res.message || '请求失败')
      }
      if (res.code === 401 && !isLogin) {
        const user = useUserStore()
        user.logout()
        router.push('/login')
      }
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res.data
  },
  (error) => {
    const msg = error.response?.data?.message || error.message || '网络错误'
    ElMessage.error(msg)
    if (error.response?.status === 401 || error.response?.status === 403) {
      const user = useUserStore()
      user.logout()
      router.push('/login')
    }
    return Promise.reject(error)
  }
)

export default request
