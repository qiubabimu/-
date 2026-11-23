import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { public: true }
  },
  {
    path: '/',
    component: () => import('@/layouts/AdminLayout.vue'),
    meta: { requiresAuth: true },
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'Dashboard', component: () => import('@/views/Dashboard.vue'), meta: { title: '工作台', requiresAuth: true } },
      { path: 'records', name: 'Records', component: () => import('@/views/records/Index.vue'), meta: { title: '报工管理', requiresAuth: true } },
      { path: 'batches', name: 'Batches', component: () => import('@/views/batches/Index.vue'), meta: { title: '批次管理', requiresAuth: true } },
      { path: 'parts', name: 'Parts', component: () => import('@/views/parts/Index.vue'), meta: { title: '零件管理', requiresAuth: true } },
      { path: 'parts/:id/processes', name: 'PartProcesses', component: () => import('@/views/parts/Processes.vue'), meta: { title: '工序配置', requiresAuth: true } },
      { path: 'processes', name: 'Processes', component: () => import('@/views/processes/Index.vue'), meta: { title: '工序管理', requiresAuth: true } },
      { path: 'workers', name: 'Workers', component: () => import('@/views/workers/Index.vue'), meta: { title: '工人管理', requiresAuth: true } },
      { path: 'logs', name: 'Logs', component: () => import('@/views/logs/Index.vue'), meta: { title: '系统日志', requiresAuth: true } }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/login'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const user = useUserStore()
  const isPublic = to.matched.some((r) => r.meta.public === true)
  const needAuth = to.matched.some((r) => r.meta.requiresAuth === true)
  const hasToken = !!(user.token && String(user.token).trim())

  // 未登录：除登录页外全部跳到登录
  if (!hasToken) {
    if (isPublic || to.path === '/login') {
      next()
      return
    }
    next({ path: '/login', query: to.path !== '/' && to.path !== '/dashboard' ? { redirect: to.fullPath } : {} })
    return
  }

  // 已登录访问登录页 → 进工作台
  if (to.path === '/login') {
    next('/dashboard')
    return
  }

  // 非管理员禁止进后台
  if (needAuth && !user.isAdmin) {
    user.logout()
    next({ path: '/login', query: { reason: 'forbidden' } })
    return
  }

  next()
})

export default router
