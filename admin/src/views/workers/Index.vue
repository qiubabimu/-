<template>
  <div class="page-card">
    <div class="toolbar">
      <div class="toolbar-left">
        <el-input v-model="query.keyword" clearable placeholder="工号/姓名" style="width: 200px" />
        <el-button type="primary" @click="loadData(1)">查询</el-button>
      </div>
      <div class="toolbar-right">
        <el-button type="primary" @click="openEdit()">新增工人</el-button>
      </div>
    </div>

    <el-table :data="list" v-loading="loading" stripe>
      <el-table-column prop="workNo" label="工号" width="110" />
      <el-table-column prop="name" label="姓名" width="110" />
      <el-table-column prop="phone" label="手机号" width="130" />
      <el-table-column label="角色" width="100">
        <template #default="{ row }">
          <el-tag :type="row.isAdmin === 1 ? 'danger' : 'primary'">{{ row.isAdmin === 1 ? '管理员' : '工人' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '在职' : '离职' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" min-width="170" />
      <el-table-column label="操作" width="300" fixed="right">
        <template #default="{ row }">
          <div class="table-actions">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="warning" @click="onReset(row.id)">重置密码</el-button>
            <el-button v-if="row.isAdmin !== 1" link type="success" @click="openAuth(row)">工序权限</el-button>
            <el-popconfirm title="确认删除该工人？有报工记录将设为离职。" @confirm="onDelete(row.id)">
              <template #reference>
                <el-button link type="danger">删除</el-button>
              </template>
            </el-popconfirm>
          </div>
        </template>
      </el-table-column>
    </el-table>

    <div class="pager">
      <el-pagination
        background
        layout="total, prev, pager, next"
        :total="total"
        :page-size="query.size"
        :current-page="query.page"
        @current-change="loadData"
      />
    </div>

    <el-dialog v-model="visible" :title="form.id ? '编辑工人' : '新增工人'" width="480px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="工号" required>
          <el-input v-model="form.workNo" />
        </el-form-item>
        <el-form-item label="姓名" required>
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item v-if="!form.id" label="初始密码">
          <el-input v-model="form.password" placeholder="默认 worker123" />
        </el-form-item>
        <el-form-item label="角色">
          <el-radio-group v-model="form.isAdmin">
            <el-radio :value="0">工人</el-radio>
            <el-radio :value="1">管理员</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" @click="onSave">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="authVisible" title="配置工序权限" width="520px">
      <el-checkbox-group v-model="authProcessIds">
        <el-checkbox v-for="p in allProcesses" :key="p.id" :label="p.id" :value="p.id">
          {{ p.processName }}（¥{{ p.unitPrice }}）
        </el-checkbox>
      </el-checkbox-group>
      <template #footer>
        <el-button @click="authVisible = false">取消</el-button>
        <el-button type="primary" @click="onSaveAuth">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getWorkers, createWorker, updateWorker, deleteWorker, resetPassword,
  getWorkerProcesses, configWorkerProcesses
} from '@/api/worker'
import { getProcesses } from '@/api/process'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ page: 1, size: 10, keyword: '' })
const visible = ref(false)
const form = reactive({ id: null, workNo: '', name: '', phone: '', password: '', isAdmin: 0, status: 1 })
const authVisible = ref(false)
const authWorkerId = ref(null)
const authProcessIds = ref([])
const allProcesses = ref([])

async function loadData(page = query.page) {
  query.page = page
  loading.value = true
  try {
    const data = await getWorkers(query)
    list.value = data.records || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

function openEdit(row) {
  if (row) {
    Object.assign(form, {
      id: row.id,
      workNo: row.workNo,
      name: row.name,
      phone: row.phone || '',
      password: '',
      isAdmin: row.isAdmin,
      status: row.status
    })
  } else {
    Object.assign(form, { id: null, workNo: '', name: '', phone: '', password: '', isAdmin: 0, status: 1 })
  }
  visible.value = true
}

async function onSave() {
  if (!form.workNo || !form.name) {
    ElMessage.warning('请填写工号和姓名')
    return
  }
  if (form.id) {
    await updateWorker(form.id, form)
  } else {
    await createWorker(form)
  }
  ElMessage.success('保存成功')
  visible.value = false
  loadData()
}

async function onReset(id) {
  await ElMessageBox.confirm('确认重置为默认密码 worker123？', '提示')
  await resetPassword(id)
  ElMessage.success('密码已重置')
}

async function onDelete(id) {
  await deleteWorker(id)
  ElMessage.success('已删除')
  loadData()
}

async function openAuth(row) {
  authWorkerId.value = row.id
  const current = await getWorkerProcesses(row.id)
  authProcessIds.value = (current || []).map((i) => i.processId)
  authVisible.value = true
}

async function onSaveAuth() {
  await configWorkerProcesses(authWorkerId.value, authProcessIds.value)
  ElMessage.success('权限已保存')
  authVisible.value = false
}

onMounted(async () => {
  allProcesses.value = (await getProcesses({ status: 1 })) || []
  loadData()
})
</script>

<style scoped>
.pager {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
.el-checkbox {
  display: block;
  margin: 8px 0;
}
</style>
