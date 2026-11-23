<template>
  <el-container class="layout">
    <!-- 桌面侧栏 -->
    <el-aside v-if="!isMobile" width="220px" class="aside">
      <div class="brand">泌阳县长盈电子有限公司</div>
      <el-menu
        :default-active="route.path"
        router
        background-color="#0f172a"
        text-color="#cbd5e1"
        active-text-color="#fff"
      >
        <el-menu-item v-for="item in menus" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.title }}</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <!-- 手机侧栏抽屉 -->
    <el-drawer
      v-model="drawerVisible"
      direction="ltr"
      size="78%"
      :with-header="false"
      class="mobile-drawer"
    >
      <div class="aside drawer-aside">
        <div class="brand">泌阳县长盈电子有限公司</div>
        <el-menu
          :default-active="route.path"
          router
          background-color="#0f172a"
          text-color="#cbd5e1"
          active-text-color="#fff"
          @select="drawerVisible = false"
        >
          <el-menu-item v-for="item in menus" :key="item.path" :index="item.path">
            <el-icon><component :is="item.icon" /></el-icon>
            <span>{{ item.title }}</span>
          </el-menu-item>
        </el-menu>
      </div>
    </el-drawer>

    <el-container class="main-wrap">
      <el-header class="header">
        <div class="header-left">
          <el-button v-if="isMobile" class="menu-btn" text @click="drawerVisible = true">
            <el-icon :size="22"><Menu /></el-icon>
          </el-button>
          <div class="title">{{ route.meta.title || '管理后台' }}</div>
        </div>
        <div class="user">
          <span class="user-name">{{ user.name }}<template v-if="!isMobile">（{{ user.workNo }}）</template></span>
          <el-button link type="primary" @click="onLogout">退出</el-button>
        </div>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Menu } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const user = useUserStore()
const drawerVisible = ref(false)
const windowWidth = ref(typeof window !== 'undefined' ? window.innerWidth : 1200)
const isMobile = computed(() => windowWidth.value < 768)

const menus = [
  { path: '/dashboard', title: '工作台', icon: 'Odometer' },
  { path: '/records', title: '报工管理', icon: 'Document' },
  { path: '/batches', title: '批次管理', icon: 'Box' },
  { path: '/parts', title: '零件管理', icon: 'Cpu' },
  { path: '/processes', title: '工序管理', icon: 'SetUp' },
  { path: '/workers', title: '工人管理', icon: 'User' },
  { path: '/logs', title: '系统日志', icon: 'Notebook' }
]

function onResize() {
  windowWidth.value = window.innerWidth
  if (!isMobile.value) drawerVisible.value = false
}

function onLogout() {
  user.logout()
  router.push('/login')
}

watch(() => route.path, () => {
  if (isMobile.value) drawerVisible.value = false
})

onMounted(() => {
  window.addEventListener('resize', onResize)
})
onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
})
</script>

<style scoped>
.layout {
  height: 100%;
  min-height: 100%;
}
.aside {
  background: #0f172a;
  color: #fff;
  height: 100%;
}
.drawer-aside {
  min-height: 100%;
}
.brand {
  min-height: 60px;
  padding: 12px 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  text-align: center;
  font-size: 14px;
  font-weight: 700;
  line-height: 1.35;
  letter-spacing: 0;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  color: #fff;
  word-break: break-all;
}
.main-wrap {
  min-width: 0;
  flex: 1;
}
.header {
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid #e5e7eb;
  height: 56px !important;
  padding: 0 12px 0 8px;
}
.header-left {
  display: flex;
  align-items: center;
  gap: 4px;
  min-width: 0;
}
.menu-btn {
  padding: 8px;
  margin-right: 2px;
}
.title {
  font-size: 16px;
  font-weight: 600;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.user {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #4b5563;
  flex-shrink: 0;
}
.user-name {
  font-size: 13px;
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.main {
  padding: 20px;
  overflow-x: hidden;
}
.el-menu {
  border-right: none;
}

@media (max-width: 767px) {
  .main {
    padding: 12px;
  }
  .title {
    font-size: 15px;
  }
  .header {
    padding: 0 8px 0 4px;
  }
}
</style>

<style>
/* 抽屉内容铺满深色侧栏 */
.mobile-drawer .el-drawer__body {
  padding: 0;
  background: #0f172a;
}
</style>
