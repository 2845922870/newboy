<template>
  <div class="admin-page">
    <div class="search-bar">
      <el-input v-model="query.keyword" placeholder="订单号/用户" clearable style="width:220px" @keyup.enter="onSearch" />
      <el-select v-model="query.orderStatus" placeholder="全部状态" clearable style="width:150px" @change="onSearch">
        <el-option v-for="opt in orderStatusOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
      </el-select>
      <el-button type="primary" @click="onSearch">查询</el-button>
      <el-button @click="onReset">重置</el-button>
      <el-button plain @click="loadData">刷新</el-button>
    </div>

    <el-table :data="list" v-loading="loading" border stripe>
      <el-table-column type="index" label="#" width="55" />
      <el-table-column prop="orderNo" label="订单号" min-width="180" />
      <el-table-column prop="userUsername" label="用户" min-width="120" />
      <el-table-column label="订单金额" width="110" align="right">
        <template #default="{ row }">¥{{ row.totalAmount }}</template>
      </el-table-column>
      <el-table-column label="实付" width="110" align="right">
        <template #default="{ row }">¥{{ row.payAmount }}</template>
      </el-table-column>
      <el-table-column label="状态" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="orderStatusTag(row.orderStatus)">{{ orderStatusText(row.orderStatus) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="serviceTime" label="服务时间" min-width="160" />
      <el-table-column prop="contactName" label="联系人" min-width="100" />
      <el-table-column prop="createdAt" label="下单时间" min-width="170" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="openStatusDialog(row)">更新状态</el-button>
          <el-button size="small" type="primary" @click="openAssignDialog(row)">分配服务</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      v-model:current-page="query.current"
      v-model:page-size="query.size"
      :total="total"
      layout="total, prev, pager, next"
      @current-change="loadData"
      style="margin-top:16px;justify-content:flex-end"
    />

    <!-- 更新状态对话框 -->
    <el-dialog v-model="statusDialogVisible" title="更新订单状态" width="420px">
      <el-form label-width="80px">
        <el-form-item label="订单号">
          <span>{{ currentRow?.orderNo }}</span>
        </el-form-item>
        <el-form-item label="当前状态">
          <el-tag :type="orderStatusTag(currentRow?.orderStatus)">
            {{ orderStatusText(currentRow?.orderStatus) }}
          </el-tag>
        </el-form-item>
        <el-form-item label="新状态">
          <el-select v-model="newStatus" placeholder="请选择状态" style="width:100%">
            <el-option v-for="opt in orderStatusOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="statusDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="statusSubmitting" @click="handleStatusSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 分配服务对话框 -->
    <el-dialog v-model="assignDialogVisible" title="分配服务" width="480px" @closed="resetAssignForm">
      <el-form ref="assignFormRef" :model="assignForm" :rules="assignRules" label-width="100px">
        <el-form-item label="订单号">
          <span>{{ currentRow?.orderNo }}</span>
        </el-form-item>
        <el-form-item label="服务时间" prop="serviceTime">
          <el-date-picker
            v-model="assignForm.serviceTime"
            type="datetime"
            placeholder="选择服务时间"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width:100%"
          />
        </el-form-item>
        <el-form-item label="服务地址" prop="serviceAddress">
          <el-input v-model="assignForm.serviceAddress" placeholder="请输入服务地址" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="assignDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="assignSubmitting" @click="handleAssignSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { orderPage, updateOrderStatus, assignOrder } from '@/api/admin/order'

const orderStatusOptions = [
  { label: '待付款', value: 0 },
  { label: '已付款', value: 1 },
  { label: '服务中', value: 2 },
  { label: '已完成', value: 3 },
  { label: '已取消', value: 4 }
]

function orderStatusText(s) {
  return orderStatusOptions.find((i) => i.value === s)?.label || '-'
}
function orderStatusTag(s) {
  return ['warning', 'primary', '', 'success', 'info'][s] || ''
}

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ current: 1, size: 10, keyword: '', orderStatus: undefined })

async function loadData() {
  loading.value = true
  try {
    const res = await orderPage(query)
    const data = res.data || {}
    list.value = data.records || data.list || []
    total.value = data.total || 0
  } catch (e) {
    // 忽略
  } finally {
    loading.value = false
  }
}

function onSearch() {
  query.current = 1
  loadData()
}

function onReset() {
  query.keyword = ''
  query.orderStatus = undefined
  onSearch()
}

/* 更新状态对话框 */
const statusDialogVisible = ref(false)
const statusSubmitting = ref(false)
const currentRow = ref(null)
const newStatus = ref(undefined)

function openStatusDialog(row) {
  currentRow.value = row
  newStatus.value = row.orderStatus
  statusDialogVisible.value = true
}

async function handleStatusSubmit() {
  if (newStatus.value === undefined || newStatus.value === null) {
    ElMessage.warning('请选择状态')
    return
  }
  statusSubmitting.value = true
  try {
    await updateOrderStatus(currentRow.value.id, newStatus.value)
    ElMessage.success('状态更新成功')
    statusDialogVisible.value = false
    loadData()
  } catch (e) {
    // 忽略
  } finally {
    statusSubmitting.value = false
  }
}

/* 分配服务对话框 */
const assignDialogVisible = ref(false)
const assignSubmitting = ref(false)
const assignFormRef = ref(null)
const assignForm = reactive({ serviceTime: '', serviceAddress: '' })
const assignRules = {
  serviceTime: [{ required: true, message: '请选择服务时间', trigger: 'change' }],
  serviceAddress: [{ required: true, message: '请输入服务地址', trigger: 'blur' }]
}

function openAssignDialog(row) {
  currentRow.value = row
  Object.assign(assignForm, {
    serviceTime: row.serviceTime || '',
    serviceAddress: row.serviceAddress || ''
  })
  assignDialogVisible.value = true
}

function resetAssignForm() {
  Object.assign(assignForm, { serviceTime: '', serviceAddress: '' })
  assignFormRef.value && assignFormRef.value.clearValidate()
}

async function handleAssignSubmit() {
  if (!assignFormRef.value) return
  try {
    await assignFormRef.value.validate()
  } catch (e) {
    return
  }
  assignSubmitting.value = true
  try {
    await assignOrder(currentRow.value.id, { ...assignForm })
    ElMessage.success('分配成功')
    assignDialogVisible.value = false
    loadData()
  } catch (e) {
    // 忽略
  } finally {
    assignSubmitting.value = false
  }
}

onMounted(loadData)
</script>

<style scoped>
.admin-page {
  padding: 0;
}

.search-bar {
  margin-bottom: 16px;
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}
</style>
