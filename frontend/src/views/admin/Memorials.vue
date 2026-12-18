<template>
  <div class="admin-page">
    <div class="search-bar">
      <el-input v-model="query.keyword" placeholder="宠物名/主人名" clearable style="width:220px" @keyup.enter="onSearch" />
      <el-select v-model="query.status" placeholder="全部状态" clearable style="width:150px" @change="onSearch">
        <el-option v-for="opt in statusOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
      </el-select>
      <el-button type="primary" @click="onSearch">查询</el-button>
      <el-button @click="onReset">重置</el-button>
      <el-button plain @click="loadData">刷新</el-button>
    </div>

    <el-table :data="list" v-loading="loading" border stripe>
      <el-table-column type="index" label="#" width="55" />
      <el-table-column label="封面" width="80" align="center">
        <template #default="{ row }">
          <el-image
            v-if="row.coverImage"
            :src="row.coverImage"
            fit="cover"
            style="width:42px;height:42px;border-radius:8px"
            :preview-src-list="[row.coverImage]"
            preview-teleported
          />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="petName" label="宠物名" min-width="120" />
      <el-table-column prop="ownerName" label="主人" min-width="120" />
      <el-table-column prop="intro" label="简介" min-width="200" show-overflow-tooltip />
      <el-table-column prop="viewCount" label="浏览量" width="100" align="center" />
      <el-table-column label="状态" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="statusTag(row.status)">{{ statusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" min-width="170" />
      <el-table-column label="操作" width="280" fixed="right">
        <template #default="{ row }">
          <el-button size="small" type="success" :disabled="row.status === 1" @click="handleUpdateStatus(row, 1)">通过</el-button>
          <el-button size="small" type="warning" :disabled="row.status === 2" @click="handleUpdateStatus(row, 2)">拒绝</el-button>
          <el-button size="small" :disabled="row.status === 0" @click="handleUpdateStatus(row, 0)">待审核</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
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
import { memorialPage, updateMemorialStatus, deleteMemorial } from '@/api/admin/memorial'

const statusOptions = [
  { label: '待审核', value: 0 },
  { label: '已通过', value: 1 },
  { label: '已拒绝', value: 2 }
]

function statusText(s) {
  return statusOptions.find((i) => i.value === s)?.label || '-'
}
function statusTag(s) {
  return ['warning', 'success', 'danger'][s] || ''
}

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ current: 1, size: 10, keyword: '', status: undefined })

async function loadData() {
  loading.value = true
  try {
    const res = await memorialPage(query)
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

async function handleUpdateStatus(row, status) {
  const action = statusText(status)
  try {
    await ElMessageBox.confirm(`确定要将该纪念馆状态更新为「${action}」吗？`, '提示', { type: 'warning' })
  } catch (e) {
    return
  }
  try {
    await updateMemorialStatus(row.id, status)
    ElMessage.success('操作成功')
    loadData()
  } catch (e) {
    // 忽略
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确定要删除该纪念馆吗？', '提示', { type: 'warning' })
  } catch (e) {
    return
  }
  try {
    await deleteMemorial(row.id)
    ElMessage.success('删除成功')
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
