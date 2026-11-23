<template>
  <div class="page-card">
    <div class="toolbar">
      <div class="toolbar-left"></div>
      <div class="toolbar-right">
        <el-button type="primary" @click="openEdit()">新增零件</el-button>
      </div>
    </div>
    <el-table :data="list" v-loading="loading" stripe>
      <el-table-column prop="partCode" label="零件编号" min-width="140" />
      <el-table-column prop="partName" label="零件名称" min-width="160" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '停用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" min-width="170" />
      <el-table-column label="操作" width="240" fixed="right">
        <template #default="{ row }">
          <div class="table-actions">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="success" @click="$router.push(`/parts/${row.id}/processes`)">工序配置</el-button>
            <el-popconfirm title="确认删除该零件？有关联数据将停用。" @confirm="onDelete(row.id)">
              <template #reference>
                <el-button link type="danger">删除</el-button>
              </template>
            </el-popconfirm>
          </div>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="visible" :title="form.id ? '编辑零件' : '新增零件'" width="460px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="零件编号" required>
          <el-input v-model="form.partCode" />
        </el-form-item>
        <el-form-item label="零件名称" required>
          <el-input v-model="form.partName" />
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
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getParts, createPart, updatePart, deletePart } from '@/api/part'

const loading = ref(false)
const list = ref([])
const visible = ref(false)
const form = reactive({ id: null, partCode: '', partName: '', status: 1 })

async function loadData() {
  loading.value = true
  try {
    list.value = (await getParts({})) || []
  } finally {
    loading.value = false
  }
}

function openEdit(row) {
  if (row) {
    Object.assign(form, { id: row.id, partCode: row.partCode, partName: row.partName, status: row.status })
  } else {
    Object.assign(form, { id: null, partCode: '', partName: '', status: 1 })
  }
  visible.value = true
}

async function onSave() {
  if (!form.partCode || !form.partName) {
    ElMessage.warning('请填写完整')
    return
  }
  if (form.id) {
    await updatePart(form.id, form)
  } else {
    await createPart(form)
  }
  ElMessage.success('保存成功')
  visible.value = false
  loadData()
}

async function onDelete(id) {
  await deletePart(id)
  ElMessage.success('已删除')
  loadData()
}

onMounted(loadData)
</script>
