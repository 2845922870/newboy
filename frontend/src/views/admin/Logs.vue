<template>
  <div class="admin-page">
    <div class="search-bar">
      <el-input v-model="query.keyword" placeholder="管理员/操作/方法/IP" clearable style="width:240px" @keyup.enter="onSearch" />
      <el-button type="primary" @click="onSearch">查询</el-button>
      <el-button @click="onReset">重置</el-button>
    </div>

    <el-table :data="list" v-loading="loading" border stripe>
      <el-table-column type="index" label="#" width="55" />
      <el-table-column prop="adminUsername" label="管理员" min-width="120" />
      <el-table-column prop="operation" label="操作" min-width="180" show-overflow-tooltip />
      <el-table-column prop="method" label="请求方法" width="110" align="center" />
      <el-table-column prop="ip" label="IP地址" width="140" />
      <el-table-column prop="params" label="参数" min-width="200" show-overflow-tooltip />
      <el-table-column label="耗时" width="100" align="right">
        <template #default="{ row }">{{ row.takeTime }}ms</template>
      </el-table-column>
      <el-table-column prop="createdAt" label="操作时间" min-width="170" />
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
import { logPage } from '@/api/admin/log'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ current: 1, size: 10, keyword: '' })

async function loadData() {
  loading.value = true
  try {
    const res = await logPage(query)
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
  onSearch()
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
