<template>
  <div class="admin-page">
    <div class="search-bar">
      <el-input v-model="serviceQuery.keyword" placeholder="分类名称" clearable style="width:200px" @keyup.enter="loadServiceCategories" />
      <el-button type="primary" @click="loadServiceCategories">查询</el-button>
      <el-button plain @click="loadServiceCategories">刷新</el-button>
      <el-button type="success" @click="openServiceDialog(null)">新增分类</el-button>
    </div>
    <el-table :data="serviceList" v-loading="serviceLoading" border stripe>
      <el-table-column type="index" label="#" width="55" />
      <el-table-column prop="categoryName" label="分类名称" min-width="160" />
      <el-table-column prop="sortOrder" label="排序" width="100" align="center" />
      <el-table-column label="状态" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="openServiceDialog(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDeleteService(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog
      v-model="serviceDialogVisible"
      :title="serviceEditId ? '编辑服务分类' : '新增服务分类'"
      width="460px"
      @closed="resetServiceForm"
    >
      <el-form ref="serviceFormRef" :model="serviceForm" :rules="serviceRules" label-width="80px">
        <el-form-item label="名称" prop="categoryName">
          <el-input v-model="serviceForm.categoryName" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="serviceForm.sortOrder" :min="0" :step="1" style="width:100%" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-switch v-model="serviceForm.status" :active-value="1" :inactive-value="0" active-text="启用" inactive-text="禁用" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="serviceDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="serviceSubmitting" @click="handleServiceSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  serviceCategories,
  addServiceCategory,
  updateServiceCategory,
  deleteServiceCategory
} from '@/api/admin/category'

/* ===== 服务分类 ===== */
const serviceLoading = ref(false)
const serviceList = ref([])
const serviceQuery = reactive({ keyword: '' })

async function loadServiceCategories() {
  serviceLoading.value = true
  try {
    const res = await serviceCategories()
    let data = res.data || []
    const kw = serviceQuery.keyword?.trim()
    if (kw) {
      data = data.filter((i) => String(i.categoryName || '').includes(kw))
    }
    serviceList.value = data
  } catch (e) {
    // 忽略
  } finally {
    serviceLoading.value = false
  }
}

const serviceDialogVisible = ref(false)
const serviceSubmitting = ref(false)
const serviceEditId = ref(null)
const serviceFormRef = ref(null)
const serviceForm = reactive({ categoryName: '', sortOrder: 0, status: 1 })
const serviceRules = {
  categoryName: [{ required: true, message: '请输入分类名称', trigger: 'blur' }]
}

function openServiceDialog(row) {
  if (row) {
    serviceEditId.value = row.id
    Object.assign(serviceForm, {
      categoryName: row.categoryName,
      sortOrder: row.sortOrder ?? 0,
      status: row.status ?? 1
    })
  } else {
    serviceEditId.value = null
    resetServiceForm()
  }
  serviceDialogVisible.value = true
}

function resetServiceForm() {
  Object.assign(serviceForm, { categoryName: '', sortOrder: 0, status: 1 })
  serviceFormRef.value && serviceFormRef.value.clearValidate()
}

async function handleServiceSubmit() {
  if (!serviceFormRef.value) return
  try {
    await serviceFormRef.value.validate()
  } catch (e) {
    return
  }
  serviceSubmitting.value = true
  try {
    if (serviceEditId.value) {
      await updateServiceCategory(serviceEditId.value, { ...serviceForm })
      ElMessage.success('编辑成功')
    } else {
      await addServiceCategory({ ...serviceForm })
      ElMessage.success('新增成功')
    }
    serviceDialogVisible.value = false
    loadServiceCategories()
  } catch (e) {
    // 忽略
  } finally {
    serviceSubmitting.value = false
  }
}

async function handleDeleteService(row) {
  try {
    await ElMessageBox.confirm('确定要删除该分类吗？', '提示', { type: 'warning' })
  } catch (e) {
    return
  }
  try {
    await deleteServiceCategory(row.id)
    ElMessage.success('删除成功')
    loadServiceCategories()
  } catch (e) {
    // 忽略
  }
}

onMounted(() => {
  loadServiceCategories()
})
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
