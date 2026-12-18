<template>
  <div class="user-container">
    <div class="section-title">
      <div class="cn">宠物管理</div>
      <div class="en">MY PETS</div>
    </div>

    <div class="card toolbar-card">
      <button class="btn-primary" @click="openDialog(null)">+ 新增宠物</button>
    </div>

    <div class="card table-card" v-loading="loading">
      <el-table :data="petList" style="width: 100%" :empty-text="'还没有添加宠物'">
        <el-table-column label="宠物" min-width="180">
          <template #default="{ row }">
            <div class="cell-pet">
              <!-- 图片位置：宠物照片 -->
              <div class="photo-box">
                <el-image v-if="row.photo" :src="row.photo" fit="cover" class="photo-img" />
                <el-icon v-else class="photo-icon"><Picture /></el-icon>
              </div>
              <div class="cell-info">
                <div class="cell-name">{{ row.petName }}</div>
                <div class="cell-sub">{{ row.petType || '未填写品种' }} · {{ row.breed || '' }} · {{ genderText(row.gender) }}</div>
                <div class="cell-sub">{{ row.birthDate || '出生未填写' }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="130" align="center">
          <template #default="{ row }">
            <div class="table-actions">
              <button class="mini-btn mini-ghost" @click="openDialog(row)">编辑</button>
              <button class="mini-btn mini-danger" @click="handleDelete(row)">删除</button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 新增 / 编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑宠物' : '新增宠物'" width="90%">
      <el-form :model="form" label-position="top" class="pet-form">
        <el-form-item label="宠物名">
          <input class="field-input" v-model="form.petName" placeholder="请输入宠物名" />
        </el-form-item>
        <el-form-item label="宠物类型">
          <input class="field-input" v-model="form.petType" placeholder="如 猫/狗/鸟" />
        </el-form-item>
        <el-form-item label="品种">
          <input class="field-input" v-model="form.breed" placeholder="请输入品种，如 金毛" />
        </el-form-item>
        <el-form-item label="性别">
          <el-select v-model="form.gender" placeholder="请选择性别" style="width: 100%">
            <el-option label="未知" :value="0" />
            <el-option label="公" :value="1" />
            <el-option label="母" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="出生日期">
          <el-date-picker
            v-model="form.birthDate"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="选择出生日期"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="宠物照片">
          <el-upload :show-file-list="false" :http-request="handleUpload" accept="image/*">
            <!-- 图片位置：宠物照片上传 -->
            <div class="photo-box upload-box">
              <el-image v-if="form.photo" :src="form.photo" fit="cover" class="photo-img" />
              <template v-else>
                <el-icon class="photo-icon"><Camera /></el-icon>
                <div class="upload-text">点击上传照片</div>
              </template>
            </div>
          </el-upload>
        </el-form-item>
        <el-form-item label="简介">
          <textarea class="field-input textarea" v-model="form.description" rows="3" placeholder="简单介绍一下你的宠物"></textarea>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <button class="btn-ghost" @click="dialogVisible = false">取消</button>
          <button class="btn-primary" :disabled="submitting" @click="handleSubmit">
            {{ isEdit ? '保存修改' : '确认新增' }}
          </button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { myPets, addPet, updatePet, deletePet } from '@/api/pet'
import { uploadFile } from '@/api/upload'

const loading = ref(false)
const submitting = ref(false)
const petList = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const form = ref(emptyForm())

function emptyForm() {
  return { petName: '', petType: '', breed: '', gender: 0, birthDate: '', photo: '', description: '' }
}

function genderText(g) {
  return g === 1 ? '公' : g === 2 ? '母' : '未知'
}

async function loadList() {
  loading.value = true
  try {
    const res = await myPets()
    petList.value = res.data || []
  } finally {
    loading.value = false
  }
}

function openDialog(pet) {
  if (pet) {
    isEdit.value = true
    form.value = { ...pet }
  } else {
    isEdit.value = false
    form.value = emptyForm()
  }
  dialogVisible.value = true
}

async function handleUpload(option) {
  try {
    const res = await uploadFile(option.file)
    form.value.photo = res.data.url
    ElMessage.success('上传成功')
  } catch (e) {
    // 错误已由请求拦截器统一提示
  }
}

async function handleSubmit() {
  if (!form.value.petName) {
    ElMessage.warning('请输入宠物名')
    return
  }
  submitting.value = true
  try {
    if (isEdit.value) {
      await updatePet(form.value.id, form.value)
      ElMessage.success('修改成功')
    } else {
      await addPet(form.value)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    await loadList()
  } finally {
    submitting.value = false
  }
}

async function handleDelete(pet) {
  try {
    await ElMessageBox.confirm(`确定删除「${pet.petName}」吗？`, '提示', { type: 'warning' })
    await deletePet(pet.id)
    ElMessage.success('删除成功')
    await loadList()
  } catch (e) {
    // 用户取消或删除失败
  }
}

onMounted(loadList)
</script>

<style scoped>
.toolbar-card {
  display: flex;
  margin-bottom: 16px;
}
.table-card {
  padding: 8px 4px;
}
.cell-pet {
  display: flex;
  align-items: center;
  gap: 12px;
}
.photo-box {
  width: 52px;
  height: 52px;
  border-radius: 16px;
  overflow: hidden;
  background: #f3f1ea;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  position: relative;
}
.photo-img {
  width: 100%;
  height: 100%;
}
.photo-icon {
  font-size: 24px;
  color: #b8a98a;
}
.cell-info {
  flex: 1;
  min-width: 0;
}
.cell-name {
  font-size: 15px;
  font-weight: 700;
  color: #222222;
  margin-bottom: 4px;
}
.cell-sub {
  font-size: 12px;
  color: #888888;
  line-height: 18px;
}
.table-actions {
  display: flex;
  gap: 8px;
  justify-content: center;
}
.mini-btn {
  padding: 6px 14px;
  border-radius: 18px;
  font-size: 12px;
  font-weight: 600;
  border: none;
  cursor: pointer;
}
.mini-ghost {
  background: #ffffff;
  color: #233047;
  border: 1px solid #ececec;
}
.mini-danger {
  background: #fff1f0;
  color: #d9534f;
  border: 1px solid #ffd9d6;
}
.upload-box {
  width: 100%;
  height: 120px;
  flex-direction: column;
  gap: 6px;
}
.upload-text {
  font-size: 12px;
  color: #888888;
}
.textarea {
  resize: none;
  font-family: inherit;
}
.dialog-footer {
  display: flex;
  gap: 10px;
}
.dialog-footer .btn-primary,
.dialog-footer .btn-ghost {
  flex: 1;
  width: auto;
}
:deep(.el-dialog) {
  border-radius: 22px;
}
:deep(.el-dialog__body) {
  padding: 8px 20px 4px;
}
:deep(.el-form-item__label) {
  padding-bottom: 4px;
  font-weight: 600;
  color: #233047;
}
:deep(.el-table) {
  border-radius: 18px;
}
:deep(.el-table th.el-table__cell) {
  background: #fafbfc;
  color: #666666;
  font-weight: 600;
}
:deep(.el-input__wrapper) {
  border-radius: 14px;
}
</style>
