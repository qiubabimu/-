<template>
  <div class="login-page">
    <div class="panel">
      <h1>泌阳县长盈电子有限公司</h1>
      <p>报工管理后台</p>
      <el-alert
        v-if="errorMsg"
        :title="errorMsg"
        type="error"
        show-icon
        :closable="false"
        style="margin-bottom: 16px"
      />
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @keyup.enter="onSubmit">
        <el-form-item label="工号" prop="workNo">
          <el-input v-model="form.workNo" placeholder="请输入工号" @input="errorMsg = ''" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" show-password placeholder="请输入密码" @input="errorMsg = ''" />
        </el-form-item>
        <el-button type="primary" class="submit" :loading="loading" :disabled="locked" @click="onSubmit">
          {{ locked ? '已锁定，请稍后再试' : '登录' }}
        </el-button>
      </el-form>
      <div class="hint">连续错误 5 次将锁定 15 分钟 · 默认管理员 admin / admin123</div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const user = useUserStore()
const formRef = ref()
const loading = ref(false)
const errorMsg = ref('')
const locked = ref(false)
const form = reactive({ workNo: 'admin', password: 'admin123' })
const rules = {
  workNo: [{ required: true, message: '请输入工号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function onSubmit() {
  await formRef.value.validate()
  loading.value = true
  errorMsg.value = ''
  try {
    const data = await user.login(form)
    if (!data.isAdmin) {
      user.logout()
      errorMsg.value = '请使用管理员账号登录后台'
      return
    }
    ElMessage.success('登录成功')
    const redirect = router.currentRoute.value.query.redirect
    router.replace(typeof redirect === 'string' && redirect.startsWith('/') ? redirect : '/dashboard')
  } catch (e) {
    const msg = e?.response?.data?.message || e?.message || '登录失败'
    errorMsg.value = msg
    locked.value = msg.includes('锁定')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background:
    radial-gradient(circle at 20% 20%, rgba(37, 99, 235, 0.18), transparent 35%),
    radial-gradient(circle at 80% 10%, rgba(14, 165, 233, 0.16), transparent 30%),
    linear-gradient(160deg, #0f172a, #1e293b 55%, #334155);
}
.panel {
  width: 400px;
  max-width: calc(100vw - 32px);
  background: rgba(255,255,255,0.96);
  border-radius: 16px;
  padding: 36px 32px 28px;
  box-shadow: 0 20px 50px rgba(15, 23, 42, 0.35);
}
h1 {
  margin: 0;
  font-size: 20px;
  line-height: 1.4;
  word-break: break-all;
}
p {
  margin: 8px 0 24px;
  color: #6b7280;
}
.submit {
  width: 100%;
  margin-top: 8px;
}
.hint {
  margin-top: 16px;
  font-size: 12px;
  color: #9ca3af;
  text-align: center;
  line-height: 1.5;
}

@media (max-width: 480px) {
  .login-page {
    padding: 16px;
    align-items: flex-start;
    padding-top: 10vh;
  }
  .panel {
    padding: 28px 20px 22px;
    border-radius: 14px;
  }
  h1 {
    font-size: 17px;
  }
  p {
    font-size: 13px;
    margin-bottom: 18px;
  }
}
</style>
