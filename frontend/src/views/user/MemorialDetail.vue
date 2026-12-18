<template>
  <div class="user-container">
    <div class="top-back" @click="router.back()">
      <el-icon><ArrowLeft /></el-icon>
      <span>纪念馆</span>
    </div>

    <div v-loading="loading">
      <template v-if="detail">
        <!-- 图片位置：纪念馆封面 -->
        <div class="cover-banner">
          <el-image v-if="detail.coverImage" :src="detail.coverImage" fit="cover" class="cover-img" />
          <el-icon v-else class="cover-icon"><Star /></el-icon>
        </div>

        <div class="card intro-card">
          <div class="pet-name">{{ detail.petName }}</div>
          <div class="intro-text">{{ detail.description || '暂无简介' }}</div>
          <div class="meta-grid">
            <div class="meta-item">
              <div class="meta-label">主人</div>
              <div class="meta-value">{{ detail.ownerName || '匿名' }}</div>
            </div>
            <div class="meta-item">
              <div class="meta-label">出生日期</div>
              <div class="meta-value">{{ detail.birthDate || '—' }}</div>
            </div>
            <div class="meta-item">
              <div class="meta-label">纪念日期</div>
              <div class="meta-value">{{ detail.memorialDate || '—' }}</div>
            </div>
          </div>
        </div>

        <!-- 宠物照片 -->
        <div class="section-title">
          <div class="cn">宠物照片</div>
          <div class="en">PET PHOTO</div>
        </div>
        <div class="card">
          <!-- 图片位置：宠物照片 -->
          <div class="pet-photo-box">
            <el-image v-if="detail.petPhoto" :src="detail.petPhoto" fit="cover" class="pet-photo-img" />
            <el-icon v-else class="photo-icon"><Picture /></el-icon>
          </div>
        </div>

        <!-- 纪念馆内容（照片墙 / 文字） -->
        <div v-if="detail.contents && detail.contents.length" class="section-title">
          <div class="cn">纪念墙</div>
          <div class="en">MEMORIES</div>
        </div>
        <div v-for="(c, idx) in detail.contents" :key="idx" class="card content-card">
          <!-- 图片位置：纪念馆内容图片 -->
          <div v-if="c.contentType === 0" class="content-image-box">
            <el-image v-if="c.content" :src="c.content" fit="cover" class="content-img" />
            <el-icon v-else class="photo-icon"><Picture /></el-icon>
          </div>
          <div v-else class="content-text">{{ c.content }}</div>
        </div>

        <!-- 留言板 -->
        <div class="section-title">
          <div class="cn">留言板</div>
          <div class="en">MESSAGES</div>
        </div>
        <div class="card message-card" v-loading="msgLoading">
          <div v-if="messages.length === 0 && !msgLoading" class="empty-tip">还没有留言，留下第一句祝福吧</div>
          <div v-for="(msg, idx) in messages" :key="idx" class="message-item">
            <div class="msg-author">{{ msg.nickname || msg.username || '匿名' }}</div>
            <div class="msg-content">{{ msg.message }}</div>
            <div class="msg-time">{{ msg.createdAt }}</div>
          </div>
        </div>

        <div class="card message-form">
          <div class="field-label">我要留言</div>
          <textarea
            class="field-input textarea"
            v-model="message.content"
            rows="3"
            placeholder="写下你想说的话"
          ></textarea>
          <button class="btn-primary" :disabled="msgSubmitting" @click="handleSendMessage">发送留言</button>
        </div>
      </template>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useRoute, useRouter } from 'vue-router'
import { memorialDetail, memorialMessages, addMemorialMessage } from '@/api/memorial'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const msgLoading = ref(false)
const msgSubmitting = ref(false)
const detail = ref(null)
const messages = ref([])
const message = ref({ content: '' })

async function loadDetail() {
  loading.value = true
  try {
    const res = await memorialDetail(route.params.id)
    detail.value = res.data
  } finally {
    loading.value = false
  }
}

async function loadMessages() {
  msgLoading.value = true
  try {
    const res = await memorialMessages(route.params.id)
    messages.value = res.data || []
  } finally {
    msgLoading.value = false
  }
}

async function handleSendMessage() {
  if (!message.value.content) return ElMessage.warning('请输入留言内容')
  msgSubmitting.value = true
  try {
    await addMemorialMessage(route.params.id, { message: message.value.content })
    ElMessage.success('留言成功')
    message.value.content = ''
    await loadMessages()
  } finally {
    msgSubmitting.value = false
  }
}

onMounted(() => {
  loadDetail()
  loadMessages()
})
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
.cover-banner {
  width: 100%;
  height: 180px;
  background: linear-gradient(135deg, #efe9df, #d9cdb6);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 16px;
}
.cover-img {
  width: 100%;
  height: 100%;
}
.cover-icon {
  font-size: 52px;
  color: #b8a98a;
}
.pet-name {
  font-size: 20px;
  font-weight: 700;
  color: #222222;
  margin-bottom: 8px;
}
.intro-text {
  font-size: 14px;
  color: #666666;
  line-height: 22px;
  margin-bottom: 14px;
}
.meta-grid {
  display: flex;
  gap: 12px;
  padding-top: 12px;
  border-top: 1px dashed #ececec;
}
.meta-item {
  flex: 1;
}
.meta-label {
  font-size: 11px;
  color: #888888;
  margin-bottom: 4px;
}
.meta-value {
  font-size: 13px;
  font-weight: 600;
  color: #233047;
}
.pet-photo-box {
  width: 100%;
  height: 200px;
  border-radius: 18px;
  overflow: hidden;
  background: #f3f1ea;
  display: flex;
  align-items: center;
  justify-content: center;
}
.pet-photo-img {
  width: 100%;
  height: 100%;
}
.photo-icon {
  font-size: 40px;
  color: #b8a98a;
}
.content-image-box {
  width: 100%;
  height: 180px;
  border-radius: 16px;
  overflow: hidden;
  background: #f3f1ea;
  display: flex;
  align-items: center;
  justify-content: center;
}
.content-img {
  width: 100%;
  height: 100%;
}
.content-text {
  font-size: 14px;
  color: #444444;
  line-height: 22px;
}
.empty-tip {
  text-align: center;
  font-size: 13px;
  color: #888888;
  padding: 12px 0;
}
.message-item {
  padding: 12px 0;
  border-bottom: 1px dashed #f0f0f0;
}
.message-item:last-child {
  border-bottom: none;
}
.msg-author {
  font-size: 13px;
  font-weight: 600;
  color: #233047;
  margin-bottom: 4px;
}
.msg-content {
  font-size: 14px;
  color: #222222;
  line-height: 22px;
}
.msg-time {
  font-size: 11px;
  color: #aaaaaa;
  margin-top: 4px;
}
.field-label {
  display: block;
  font-size: 13px;
  font-weight: 600;
  color: #233047;
  margin-bottom: 8px;
}
.textarea {
  resize: none;
  font-family: inherit;
  margin-bottom: 12px;
}
</style>
