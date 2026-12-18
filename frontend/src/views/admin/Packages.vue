<template>
  <div class="admin-page">
    <div class="search-bar">
      <el-input v-model="query.keyword" placeholder="套餐名称/编码" clearable style="width:200px" @keyup.enter="onSearch" />
      <el-select v-model="query.categoryId" placeholder="全部分类" clearable style="width:150px">
        <el-option v-for="c in categories" :key="c.id" :label="c.categoryName" :value="c.id" />
      </el-select>
      <el-select v-model="query.status" placeholder="全部状态" clearable style="width:120px">
        <el-option label="上架" :value="1" />
        <el-option label="下架" :value="0" />
      </el-select>
      <el-button type="primary" @click="onSearch">查询</el-button>
      <el-button @click="onReset">重置</el-button>
      <el-button plain @click="loadData">刷新</el-button>
      <el-button type="success" @click="openDialog(null)">新增</el-button>
    </div>

    <el-table :data="list" v-loading="loading" border stripe>
      <el-table-column type="index" label="#" width="55" />
      <el-table-column prop="packageName" label="名称" min-width="150" />
      <el-table-column label="类型" width="90" align="center">
        <template #default="{ row }">
          <el-tag v-if="row.sourceServiceId" type="info" size="small">单项服务</el-tag>
          <el-tag v-else type="warning" size="small">组合套餐</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="categoryName" label="分类" width="100">
        <template #default="{ row }">{{ row.categoryName || '—' }}</template>
      </el-table-column>
      <el-table-column label="原价" width="90" align="right">
        <template #default="{ row }">¥{{ row.totalPrice }}</template>
      </el-table-column>
      <el-table-column label="优惠" width="70" align="center">
        <template #default="{ row }">
          <el-tag v-if="row.discount != null && row.discount < 1" type="warning" size="small">
            {{ (row.discount * 10).toFixed(1) }}折
          </el-tag>
          <span v-else class="no-discount">无</span>
        </template>
      </el-table-column>
      <el-table-column label="优惠价" width="100" align="right">
        <template #default="{ row }">
          <span v-if="row.discountPrice != null && row.discountPrice < row.totalPrice" class="price-sale">¥{{ row.discountPrice }}</span>
          <span v-else>¥{{ row.totalPrice }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="description" label="描述" min-width="160" show-overflow-tooltip />
      <el-table-column label="状态" width="80" align="center">
        <template #default="{ row }">
          <el-switch
            v-model="row.status"
            :active-value="1"
            :inactive-value="0"
            inline-prompt
            active-text="上"
            inactive-text="下"
            @change="(v) => handleToggleStatus(row, v)"
          />
        </template>
      </el-table-column>
      <el-table-column label="操作" width="140" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="openDialog(row)">编辑</el-button>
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

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="editId ? '编辑套餐' : '新增套餐/服务'"
      width="520px"
      @closed="resetForm"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="名称" prop="packageName">
          <el-input v-model="form.packageName" placeholder="请输入名称" />
        </el-form-item>
        <el-form-item label="编码" prop="packageCode">
          <el-input v-model="form.packageCode" placeholder="如 PKG_NEW（可选）" />
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择分类（组合套餐可留空）" clearable style="width:100%">
            <el-option v-for="c in categories" :key="c.id" :label="c.categoryName" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="原价" prop="totalPrice">
          <el-input-number v-model="form.totalPrice" :min="0" :precision="2" :step="100" style="width:100%" />
        </el-form-item>
        <el-form-item label="折扣" prop="discount">
          <el-input-number v-model="form.discount" :min="0.01" :max="1" :precision="2" :step="0.05" style="width:100%" />
          <div class="form-tip">1.00 = 无折扣，0.90 = 9折</div>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入描述" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">上架</el-radio>
            <el-radio :label="0">下架</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  packagePage,
  addPackage,
  updatePackage,
  deletePackage,
  updatePackageStatus
} from '@/api/admin/package'
import { serviceCategories } from '@/api/admin/category'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ current: 1, size: 10, keyword: '', categoryId: null, status: null })
const categories = ref([])

async function loadData() {
  loading.value = true
  try {
    const res = await packagePage(query)
    const data = res.data || {}
    list.value = data.records || data.list || []
    total.value = data.total || 0
  } catch (e) { /* ignore */ }
  finally { loading.value = false }
}

async function loadCategories() {
  try {
    const res = await serviceCategories()
    categories.value = res.data || []
  } catch (e) { /* ignore */ }
}

function onSearch() { query.current = 1; loadData() }
function onReset() { query.keyword = ''; query.categoryId = null; query.status = null; onSearch() }

async function handleToggleStatus(row, status) {
  try {
    await updatePackageStatus(row.id, status)
    ElMessage.success(status === 1 ? '已上架' : '已下架')
  } catch (e) {
    row.status = status === 1 ? 0 : 1 // 回滚
  }
}

/* 对话框 */
const dialogVisible = ref(false)
const submitting = ref(false)
const editId = ref(null)
const formRef = ref(null)
const form = reactive({
  packageName: '',
  packageCode: '',
  categoryId: undefined,
  totalPrice: 0,
  discount: 1.00,
  description: '',
  status: 1
})
const rules = {
  packageName: [{ required: true, message: '请输入名称', trigger: 'blur' }],
  totalPrice: [{ required: true, message: '请输入原价', trigger: 'blur' }]
}

function openDialog(row) {
  if (row) {
    editId.value = row.id
    Object.assign(form, {
      packageName: row.packageName,
      packageCode: row.packageCode || '',
      categoryId: row.categoryId,
      totalPrice: row.totalPrice,
      discount: row.discount ?? 1.00,
      description: row.description || '',
      status: row.status ?? 1
    })
  } else {
    editId.value = null
    resetForm()
  }
  dialogVisible.value = true
}

function resetForm() {
  Object.assign(form, { packageName: '', packageCode: '', categoryId: undefined, totalPrice: 0, discount: 1.00, description: '', status: 1 })
  formRef.value && formRef.value.clearValidate()
}

async function handleSubmit() {
  if (!formRef.value) return
  try { await formRef.value.validate() } catch (e) { return }
  submitting.value = true
  try {
    if (editId.value) {
      await updatePackage(editId.value, { ...form })
      ElMessage.success('编辑成功')
    } else {
      await addPackage({ ...form })
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (e) { /* ignore */ }
  finally { submitting.value = false }
}

async function handleDelete(row) {
  try { await ElMessageBox.confirm(`确定删除"${row.packageName}"吗？`, '提示', { type: 'warning' }) } catch (e) { return }
  try {
    await deletePackage(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) { /* ignore */ }
}

onMounted(() => { loadCategories(); loadData() })
</script>

<style scoped>
.admin-page { padding: 0; }
.search-bar { margin-bottom: 16px; display: flex; gap: 10px; flex-wrap: wrap; }
.price-sale { color: #f56c6c; font-weight: 600; }
.no-discount { color: #999; font-size: 12px; }
.form-tip { font-size: 11px; color: #999; margin-top: 4px; }
</style>
