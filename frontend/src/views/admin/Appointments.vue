<template>
  <div class="admin-page">
    <div class="search-bar">
      <el-input v-model="query.keyword" placeholder="预约号/用户/宠物" clearable style="width:220px" @keyup.enter="onSearch" />
      <el-select v-model="query.status" placeholder="全部状态" clearable style="width:150px" @change="onSearch">
        <el-option v-for="opt in statusOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
      </el-select>
      <el-button type="primary" @click="onSearch">查询</el-button>
      <el-button @click="onReset">重置</el-button>
      <el-button plain @click="loadData">刷新</el-button>
    </div>

    <el-table :data="list" v-loading="loading" border stripe>
      <el-table-column type="index" label="#" width="55" />
      <el-table-column prop="appointmentNo" label="预约号" min-width="170" />
      <el-table-column prop="userUsername" label="用户" min-width="120" />
      <el-table-column prop="petName" label="宠物" min-width="110" />
      <el-table-column prop="serviceName" label="服务" min-width="120" />
      <el-table-column prop="appointmentDate" label="预约日期" min-width="120" />
      <el-table-column prop="appointmentTime" label="时间段" min-width="120" />
      <el-table-column prop="address" label="地址" min-width="160" show-overflow-tooltip />
      <el-table-column prop="contactName" label="联系人" min-width="100" />
      <el-table-column prop="contactPhone" label="联系电话" min-width="130" />
      <el-table-column label="状态" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="statusTag(row.status)">{{ statusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" min-width="170" />
      <el-table-column label="操作" width="240" fixed="right">
        <template #default="{ row }">
          <el-button size="small" type="success" :disabled="row.status !== 0" @click="handleConfirm(row)">确认</el-button>
          <el-button size="small" type="primary" :disabled="row.status !== 1" @click="handleComplete(row)">完成</el-button>
          <el-button size="small" type="danger" :disabled="row.status === 2 || row.status === 3" @click="handleCancel(row)">取消</el-button>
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  appointmentPage,
  confirmAppointment,
  completeAppointment,
  cancelAppointment
} from '@/api/admin/appointment'

const statusOptions = [
  { label: '待确认', value: 0 },
  { label: '已确认', value: 1 },
  { label: '已完成', value: 2 },
  { label: '已取消', value: 3 }
]

function statusText(s) {
  return statusOptions.find((i) => i.value === s)?.label || '-'
}
function statusTag(s) {
  return ['warning', 'primary', 'success', 'info'][s] || ''
}

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ current: 1, size: 10, keyword: '', status: undefined })

async function loadData() {
  loading.value = true
  try {
    const params = { ...query }
    // 默认隐藏已取消(status=3)，可通过下拉手动查看
    if (params.status === undefined) params.status = -1  // 特殊值给后端识别
    const res = await appointmentPage(params)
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
  query.status = undefined
  onSearch()
}

async function handleConfirm(row) {
  try {
    await ElMessageBox.confirm('确定要确认该预约吗？', '提示', { type: 'warning' })
  } catch (e) {
    return
  }
  try {
    await confirmAppointment(row.id)
    ElMessage.success('已确认')
    loadData()
  } catch (e) {
    // 忽略
  }
}

async function handleComplete(row) {
  try {
    await ElMessageBox.confirm('确定要将该预约标记为已完成吗？', '提示', { type: 'warning' })
  } catch (e) {
    return
  }
  try {
    await completeAppointment(row.id)
    ElMessage.success('已完成')
    loadData()
  } catch (e) {
    // 忽略
  }
}

async function handleCancel(row) {
  try {
    await ElMessageBox.confirm('确定要取消该预约吗？', '提示', { type: 'warning' })
  } catch (e) {
    return
  }
  try {
    await cancelAppointment(row.id)
    ElMessage.success('已取消')
    loadData()
  } catch (e) {
    // 忽略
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
