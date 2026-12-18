<template>
  <div class="admin-page">
    <div class="search-bar">
      <el-input v-model="query.keyword" placeholder="宠物名称/品种" clearable style="width:220px" @keyup.enter="onSearch" />
      <el-input v-model="query.userId" placeholder="用户ID" clearable style="width:160px" @keyup.enter="onSearch" />
      <el-button type="primary" @click="onSearch">查询</el-button>
      <el-button @click="onReset">重置</el-button>
      <el-button plain @click="loadData">刷新</el-button>
    </div>

    <el-table :data="list" v-loading="loading" border stripe>
      <el-table-column type="index" label="#" width="55" />
      <el-table-column label="头像" width="80" align="center">
        <template #default="{ row }">
          <el-image
            v-if="row.photo"
            :src="row.photo"
            fit="cover"
            style="width:42px;height:42px;border-radius:8px"
            :preview-src-list="[row.photo]"
            preview-teleported
          />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="petName" label="名称" min-width="120" />
      <el-table-column prop="petType" label="类型" min-width="100" />
      <el-table-column prop="breed" label="品种" min-width="120" />
      <el-table-column label="性别" width="80" align="center">
        <template #default="{ row }">{{ genderText(row.gender) }}</template>
      </el-table-column>
      <el-table-column prop="birthDate" label="出生日期" min-width="130" />
      <el-table-column prop="userUsername" label="所属用户" min-width="130" />
      <el-table-column prop="createdAt" label="创建时间" min-width="170" />
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button size="small" type="primary" @click="openDialog(row)">编辑</el-button>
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

    <!-- 编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑宠物' : '新增宠物'" width="520px" destroy-on-close>
      <el-form :model="form" label-width="90px">
        <el-form-item label="宠物名称">
          <el-input v-model="form.petName" placeholder="请输入名称" />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="form.petType" placeholder="请选择类型" style="width:100%">
            <el-option v-for="o in petTypes" :key="o" :label="o" :value="o" />
          </el-select>
        </el-form-item>
        <el-form-item label="品种">
          <el-input v-model="form.breed" placeholder="如金毛、布偶" />
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.gender">
            <el-radio :value="0">母</el-radio>
            <el-radio :value="1">公</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="出生日期">
          <el-date-picker v-model="form.birthDate" type="date" value-format="YYYY-MM-DD" style="width:100%" />
        </el-form-item>
        <el-form-item label="主人ID">
          <el-input-number v-model="form.userId" :min="1" />
        </el-form-item>
        <el-form-item label="头像URL">
          <el-input v-model="form.photo" placeholder="图片链接（可选）" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="2" placeholder="简介（可选）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { petPage, updatePet, deletePet } from '@/api/admin/pet'

const petTypes = ['狗', '猫', '兔子', '仓鼠', '金鱼', '鸟', '乌龟', '其他']

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ current: 1, size: 10, keyword: '', userId: '' })

const dialogVisible = ref(false)
const saving = ref(false)
const editingId = ref(null)
const form = reactive({
  userId: 1, petName: '', petType: '狗', breed: '',
  gender: 1, birthDate: '', photo: '', description: ''
})

async function loadData() {
  loading.value = true
  try {
    const params = { ...query }
    if (!params.userId) delete params.userId
    const res = await petPage(params)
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
  query.userId = ''
  onSearch()
}

function genderText(g) {
  if (g === 0 || g === '0') return '母'
  if (g === 1 || g === '1') return '公'
  return '-'
}

function openDialog(row) {
  editingId.value = row ? row.id : null
  if (row) {
    Object.assign(form, {
      userId: row.userId || 1,
      petName: row.petName || '',
      petType: row.petType || '狗',
      breed: row.breed || '',
      gender: row.gender ?? 1,
      birthDate: row.birthDate || '',
      photo: row.photo || '',
      description: row.description || ''
    })
  } else {
    Object.assign(form, { userId: 1, petName: '', petType: '狗', breed: '', gender: 1, birthDate: '', photo: '', description: '' })
  }
  dialogVisible.value = true
}

async function save() {
  if (!form.petName) return ElMessage.warning('请输入宠物名称')
  if (!editingId.value) return ElMessage.warning('当前仅支持编辑，新增请从用户端添加')
  saving.value = true
  try {
    await updatePet(editingId.value, { ...form })
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadData()
  } catch (e) {
    // 忽略
  } finally {
    saving.value = false
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确定删除宠物「${row.petName}」？删除后不可恢复`, '提示', { type: 'warning' })
  } catch (e) { return }
  try {
    await deletePet(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) {
    // 忽略
  }
}

onMounted(loadData)
</script>

<style scoped>
.admin-page { padding: 0; }
.search-bar { margin-bottom: 16px; display: flex; gap: 10px; flex-wrap: wrap; }
</style>
