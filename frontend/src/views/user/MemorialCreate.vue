<template>
  <div class="user-container">
    <div class="top-back" @click="router.back()">
      <el-icon><ArrowLeft /></el-icon>
      <span>创建纪念馆</span>
    </div>

    <div class="section-title">
      <div class="cn">为它建一座纪念馆</div>
      <div class="en">CREATE MEMORIAL</div>
    </div>

    <div class="card form-card">
      <div class="field">
        <label class="field-label">选择宠物</label>
        <el-select v-model="form.petId" placeholder="请选择宠物" style="width: 100%">
          <el-option v-for="p in pets" :key="p.id" :label="p.petName" :value="p.id" />
        </el-select>
        <div v-if="pets.length === 0 && !loadingOpts" class="field-tip">
          还没有宠物，请先到「宠物管理」添加
        </div>
      </div>

      <div class="field">
        <label class="field-label">纪念馆名称</label>
        <input class="field-input" v-model="form.hallName" placeholder="给纪念馆起个名字" />
      </div>

      <div class="field">
        <label class="field-label">简介</label>
        <textarea
          class="field-input textarea"
          v-model="form.description"
          rows="4"
          placeholder="写下它陪伴你的故事"
        ></textarea>
      </div>

      <div class="field">
        <label class="field-label">封面图片</label>
        <el-upload :show-file-list="false" :http-request="handleUpload" accept="image/*">
          <!-- 图片位置：纪念馆封面上传 -->
          <div class="cover-upload-box">
            <el-image v-if="form.coverImage" :src="form.coverImage" fit="cover" class="cover-img" />
            <template v-else>
              <el-icon class="upload-icon"><Camera /></el-icon>
              <div class="upload-text">点击上传封面</div>
            </template>
          </div>
        </el-upload>
      </div>

      <button class="btn-primary submit-btn" :disabled="submitting" @click="handleSubmit">创建纪念馆</button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { myPets } from '@/api/pet'
import { uploadFile } from '@/api/upload'
import { createMemorial } from '@/api/memorial'

const router = useRouter()
const loadingOpts = ref(false)
const submitting = ref(false)
const pets = ref([])
const form = ref({ petId: null, hallName: '', description: '', coverImage: '' })

async function loadPets() {
  loadingOpts.value = true
  try {
    const res = await myPets()
    pets.value = res.data || []
  } finally {
    loadingOpts.value = false
  }
}

async function handleUpload(option) {
  try {
    const res = await uploadFile(option.file)
    form.value.coverImage = res.data.url
    ElMessage.success('上传成功')
  } catch (e) {
    // 错误已统一提示
  }
}

async function handleSubmit() {
  if (!form.value.petId) return ElMessage.warning('请选择宠物')
  if (!form.value.hallName) return ElMessage.warning('请填写纪念馆名称')

  submitting.value = true
  try {
    await createMemorial(form.value)
    ElMessage.success('创建成功')
    router.push('/memorials')
  } finally {
    submitting.value = false
  }
}

onMounted(loadPets)
</script>

<style scoped>
.top-back {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 14px 16px 4px;
  font-size: 15px;
  font-weight: 600;
  color: #233047;
  cursor: pointer;
}
.form-card {
  padding: 20px 18px;
}
.field {
  margin-bottom: 16px;
}
.field-label {
  display: block;
  font-size: 13px;
  font-weight: 600;
  color: #233047;
  margin-bottom: 8px;
}
.field-tip {
  font-size: 12px;
  color: #d4a028;
  margin-top: 6px;
}
.cover-upload-box {
  width: 100%;
  height: 160px;
  border-radius: 18px;
  overflow: hidden;
  background: #f3f1ea;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 6px;
}
.cover-img {
  width: 100%;
  height: 100%;
}
.upload-icon {
  font-size: 34px;
  color: #b8a98a;
}
.upload-text {
  font-size: 12px;
  color: #888888;
}
.textarea {
  resize: none;
  font-family: inherit;
}
.submit-btn {
  margin-top: 8px;
}
:deep(.el-input__wrapper) {
  border-radius: 14px;
}
</style>
