import { defineStore } from 'pinia'
import { login as loginApi } from '@/api/auth'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    workerId: Number(localStorage.getItem('workerId') || 0),
    workNo: localStorage.getItem('workNo') || '',
    name: localStorage.getItem('name') || '',
    isAdmin: localStorage.getItem('isAdmin') === 'true'
  }),
  actions: {
    async login(form) {
      const data = await loginApi(form)
      this.token = data.token
      this.workerId = data.workerId
      this.workNo = data.workNo
      this.name = data.name
      this.isAdmin = !!data.isAdmin
      localStorage.setItem('token', this.token)
      localStorage.setItem('workerId', String(this.workerId))
      localStorage.setItem('workNo', this.workNo)
      localStorage.setItem('name', this.name)
      localStorage.setItem('isAdmin', String(this.isAdmin))
      return data
    },
    logout() {
      this.token = ''
      this.workerId = 0
      this.workNo = ''
      this.name = ''
      this.isAdmin = false
      localStorage.clear()
    }
  }
})
