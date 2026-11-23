<template>
  <div class="page-card">
    <div class="toolbar">
      <div class="toolbar-left">
        <el-select v-model="query.workerId" clearable filterable placeholder="工人" style="width: 160px">
          <el-option v-for="w in workers" :key="w.id" :label="`${w.name}(${w.workNo})`" :value="w.id" />
        </el-select>
        <el-select v-model="query.partId" clearable filterable placeholder="零件" style="width: 160px">
          <el-option v-for="p in parts" :key="p.id" :label="p.partName" :value="p.id" />
        </el-select>
        <el-select v-model="query.processId" clearable filterable placeholder="工序" style="width: 160px">
          <el-option v-for="p in processes" :key="p.id" :label="p.processName" :value="p.id" />
        </el-select>
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          value-format="YYYY-MM-DD"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          style="width: 260px"
        />
        <el-button type="primary" @click="loadData(1)">查询</el-button>
      </div>
      <div class="toolbar-right">
        <el-button @click="onExport">导出 Excel</el-button>
      </div>
    </div>

    <el-table :data="list" v-loading="loading" stripe>
      <el-table-column prop="workDate" label="日期" width="120" />
      <el-table-column prop="workNo" label="工号" width="100" />
      <el-table-column prop="workerName" label="姓名" width="100" />
      <el-table-column prop="batchNoSnapshot" label="批次号" min-width="140" />
      <el-table-column prop="partNameSnapshot" label="零件" min-width="120" />
      <el-table-column prop="processNameSnapshot" label="工序" min-width="100" />
      <el-table-column prop="goodCount" label="成品" width="80" />
      <el-table-column prop="badCount" label="报废" width="80" />
      <el-table-column prop="unitPriceSnapshot" label="单价" width="100" />
      <el-table-column prop="totalPrice" label="金额" width="110" />
      <el-table-column label="操作" width="90" fixed="right">
        <template #default="{ row }">
          <el-popconfirm title="确认删除该报工记录？" @confirm="onDelete(row.id)">
            <template #reference>
              <el-button link type="danger">删除</el-button>
            </template>
          </el-popconfirm>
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
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getAllRecords, deleteRecord } from '@/api/record'
import { exportRecords } from '@/api/statistics'
import { getWorkers } from '@/api/worker'
import { getParts } from '@/api/part'
import { getProcesses } from '@/api/process'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const workers = ref([])
const parts = ref([])
const processes = ref([])
const dateRange = ref([])
const query = reactive({ page: 1, size: 10, workerId: null, partId: null, processId: null })

async function loadData(page = query.page) {
  query.page = page
  loading.value = true
  try {
    const params = { ...query }
    if (dateRange.value?.length === 2) {
      params.start = dateRange.value[0]
      params.end = dateRange.value[1]
    }
    const data = await getAllRecords(params)
    list.value = data.records || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

async function onDelete(id) {
  await deleteRecord(id)
  ElMessage.success('已删除')
  loadData()
}

async function onExport() {
  const params = {}
  if (dateRange.value?.length === 2) {
    params.start = dateRange.value[0]
    params.end = dateRange.value[1]
  }
  await exportRecords(params)
}

onMounted(async () => {
  const [w, p, pr] = await Promise.all([
    getWorkers({ page: 1, size: 200 }),
    getParts({}),
    getProcesses({})
  ])
  workers.value = w.records || []
  parts.value = p || []
  processes.value = pr || []
  loadData()
})
</script>

<style scoped>
.pager {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>
