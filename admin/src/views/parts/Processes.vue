<template>
  <div class="page-card">
    <div class="toolbar">
      <div class="toolbar-left">
        <el-button @click="$router.back()">返回</el-button>
      </div>
      <div class="toolbar-right">
        <el-button type="primary" @click="openBind">绑定工序</el-button>
      </div>
    </div>

    <el-table :data="list" v-loading="loading" stripe>
      <el-table-column prop="sortOrder" label="顺序" width="90" />
      <el-table-column prop="processCode" label="工序编号" min-width="120" />
      <el-table-column prop="processName" label="工序名称" min-width="140" />
      <el-table-column prop="unitPrice" label="工价" width="120" />
      <el-table-column label="操作" width="220" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="onSort(row)">改顺序</el-button>
          <el-popconfirm title="确认解绑？" @confirm="onUnbind(row.processId)">
            <template #reference>
              <el-button link type="danger">解绑</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="bindVisible" title="绑定工序" width="420px">
      <el-form label-width="80px">
        <el-form-item label="工序">
          <el-select v-model="bindForm.processId" filterable style="width: 100%">
            <el-option
              v-for="p in availableProcesses"
              :key="p.id"
              :label="`${p.processName}（¥${p.unitPrice}）`"
              :value="p.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="顺序">
          <el-input-number v-model="bindForm.sortOrder" :min="0" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="bindVisible = false">取消</el-button>
        <el-button type="primary" @click="onBind">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPartProcesses, bindPartProcess, updatePartProcessSort, unbindPartProcess } from '@/api/part'
import { getProcesses } from '@/api/process'

const route = useRoute()
const partId = Number(route.params.id)
const loading = ref(false)
const list = ref([])
const allProcesses = ref([])
const bindVisible = ref(false)
const bindForm = reactive({ processId: null, sortOrder: 1 })

const availableProcesses = computed(() => {
  const used = new Set(list.value.map((i) => i.processId))
  return allProcesses.value.filter((p) => p.status === 1 && !used.has(p.id))
})

async function loadData() {
  loading.value = true
  try {
    list.value = (await getPartProcesses(partId)) || []
  } finally {
    loading.value = false
  }
}

function openBind() {
  bindForm.processId = availableProcesses.value[0]?.id || null
  bindForm.sortOrder = (list.value.at(-1)?.sortOrder || 0) + 1
  bindVisible.value = true
}

async function onBind() {
  if (!bindForm.processId) {
    ElMessage.warning('请选择工序')
    return
  }
  await bindPartProcess(partId, bindForm)
  ElMessage.success('绑定成功')
  bindVisible.value = false
  loadData()
}

async function onSort(row) {
  const { value } = await ElMessageBox.prompt('请输入新的顺序', '调整顺序', {
    inputValue: String(row.sortOrder),
    inputPattern: /^\d+$/,
    inputErrorMessage: '请输入数字'
  })
  await updatePartProcessSort(partId, row.processId, Number(value))
  ElMessage.success('已更新')
  loadData()
}

async function onUnbind(pid) {
  await unbindPartProcess(partId, pid)
  ElMessage.success('已解绑')
  loadData()
}

onMounted(async () => {
  allProcesses.value = (await getProcesses({})) || []
  loadData()
})
</script>
