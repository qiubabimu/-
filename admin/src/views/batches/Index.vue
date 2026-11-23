<template>
  <div class="page-card">
    <div class="toolbar">
      <div class="toolbar-left">
        <el-select v-model="query.partId" clearable filterable placeholder="零件" style="width: 180px">
          <el-option v-for="p in parts" :key="p.id" :label="p.partName" :value="p.id" />
        </el-select>
        <el-select v-model="query.status" clearable placeholder="状态" style="width: 140px">
          <el-option label="生产中" :value="1" />
          <el-option label="已完成" :value="2" />
          <el-option label="已取消" :value="0" />
        </el-select>
        <el-input v-model="query.keyword" clearable placeholder="批次号" style="width: 180px" />
        <el-button type="primary" @click="loadData(1)">查询</el-button>
      </div>
      <div class="toolbar-right">
        <el-button type="primary" @click="openCreate">新建批次</el-button>
      </div>
    </div>

    <el-table :data="list" v-loading="loading" stripe>
      <el-table-column prop="batchNo" label="批次号" min-width="150" />
      <el-table-column prop="partName" label="零件" min-width="120" />
      <el-table-column prop="totalQuantity" label="总数" width="90" />
      <el-table-column label="完成率" min-width="180">
        <template #default="{ row }">
          <el-progress :percentage="Number((row.completionRate || 0).toFixed(1))" />
        </template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" min-width="170" />
      <el-table-column label="操作" width="220" fixed="right">
        <template #default="{ row }">
          <div class="table-actions">
            <el-button link type="primary" @click="openDetail(row.id)">详情</el-button>
            <el-dropdown v-if="row.status === 1" @command="(c) => onStatus(row.id, c)">
              <el-button link type="warning">状态</el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item :command="2">标记完成</el-dropdown-item>
                  <el-dropdown-item :command="0">取消批次</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
            <el-popconfirm title="确认删除该批次？有报工记录将取消。" @confirm="onDelete(row.id)">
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

    <el-dialog v-model="createVisible" title="新建批次" width="480px">
      <el-form :model="createForm" label-width="90px">
        <el-form-item label="零件" required>
          <el-select v-model="createForm.partId" filterable style="width: 100%">
            <el-option v-for="p in parts" :key="p.id" :label="`${p.partCode} - ${p.partName}`" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="批次总数" required>
          <el-input-number v-model="createForm.totalQuantity" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="批次号">
          <el-input v-model="createForm.batchNo" placeholder="可空，系统自动生成" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="createForm.remark" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" @click="onCreate">确定</el-button>
      </template>
    </el-dialog>

    <el-drawer v-model="detailVisible" title="批次详情" size="480px">
      <template v-if="detail">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="批次号">{{ detail.batch.batchNo }}</el-descriptions-item>
          <el-descriptions-item label="零件">{{ detail.batch.partName }}</el-descriptions-item>
          <el-descriptions-item label="总数">{{ detail.batch.totalQuantity }}</el-descriptions-item>
          <el-descriptions-item label="完成率">{{ Number((detail.batch.completionRate || 0).toFixed(1)) }}%</el-descriptions-item>
        </el-descriptions>
        <h4 style="margin: 20px 0 12px">工序进度</h4>
        <div v-for="p in detail.progress" :key="p.processId" class="progress-item">
          <div class="progress-label">{{ p.processName }}（{{ p.doneCount }}/{{ p.totalQuantity }}）</div>
          <el-progress :percentage="Number((p.rate || 0).toFixed(1))" />
        </div>
      </template>
    </el-drawer>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getBatches, createBatch, getBatchDetail, updateBatchStatus, deleteBatch } from '@/api/batch'
import { getParts } from '@/api/part'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const parts = ref([])
const query = reactive({ page: 1, size: 10, partId: null, status: null, keyword: '' })
const createVisible = ref(false)
const createForm = reactive({ partId: null, totalQuantity: 100, batchNo: '', remark: '' })
const detailVisible = ref(false)
const detail = ref(null)

function statusText(s) {
  return ({ 0: '已取消', 1: '生产中', 2: '已完成' })[s] || '-'
}
function statusType(s) {
  return ({ 0: 'info', 1: 'warning', 2: 'success' })[s] || 'info'
}

async function loadData(page = query.page) {
  query.page = page
  loading.value = true
  try {
    const data = await getBatches(query)
    list.value = data.records || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

function openCreate() {
  createForm.partId = parts.value[0]?.id || null
  createForm.totalQuantity = 100
  createForm.batchNo = ''
  createForm.remark = ''
  createVisible.value = true
}

async function onCreate() {
  if (!createForm.partId || !createForm.totalQuantity) {
    ElMessage.warning('请填写完整')
    return
  }
  await createBatch(createForm)
  ElMessage.success('创建成功')
  createVisible.value = false
  loadData(1)
}

async function openDetail(id) {
  detail.value = await getBatchDetail(id)
  detailVisible.value = true
}

async function onStatus(id, status) {
  await updateBatchStatus(id, status)
  ElMessage.success('状态已更新')
  loadData()
}

async function onDelete(id) {
  await deleteBatch(id)
  ElMessage.success('已删除')
  loadData()
}

onMounted(async () => {
  parts.value = (await getParts({ status: 1 })) || []
  loadData()
})
</script>

<style scoped>
.pager {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
.progress-item {
  margin-bottom: 14px;
}
.progress-label {
  margin-bottom: 6px;
  color: #374151;
}
</style>
