<template>
  <div class="user-container">
    <div class="section-title">
      <div class="cn">纪念馆</div>
      <div class="en">MEMORIAL HALLS</div>
    </div>

    <div class="card toolbar-card">
      <button class="btn-primary" @click="router.push('/memorials/create')">+ 创建纪念馆</button>
    </div>

    <div v-loading="loading">
      <div v-if="list.length === 0 && !loading" class="card empty-card">
        <el-icon class="empty-icon"><Star /></el-icon>
        <div class="empty-text">还没有纪念馆</div>
      </div>

      <div v-for="m in list" :key="m.id" class="card memorial-card" @click="goDetail(m.id)">
        <!-- 图片位置：纪念馆封面 -->
        <div class="cover-box">
          <el-image v-if="m.coverImage" :src="m.coverImage" fit="cover" class="cover-img" />
          <el-icon v-else class="cover-icon"><Star /></el-icon>
        </div>
        <div class="memorial-info">
          <div class="memorial-name">{{ m.hallName }}</div>
          <div class="memorial-owner">主人 {{ m.ownerName || '匿名' }}</div>
          <div class="memorial-meta">
            <span><el-icon><View /></el-icon> {{ m.viewCount || 0 }}</span>
            <span class="dot">·</span>
            <span>{{ m.createdAt }}</span>
          </div>
        </div>
      </div>

      <div v-if="list.length > 0 && hasMore" class="load-more">
        <button class="btn-ghost" :disabled="loading" @click="load(false)">加载更多</button>
      </div>
      <div v-if="list.length > 0 && !hasMore" class="no-more">没有更多了</div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { publicMemorials } from '@/api/memorial'

const router = useRouter()
const loading = ref(false)
const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = 10

const hasMore = computed(() => list.value.length < total.value)

async function load(reset) {
  if (reset) {
    page.value = 1
    list.value = []
  }
  loading.value = true
  try {
    const res = await publicMemorials({ current: page.value, size: pageSize })
    total.value = res.data?.total || 0
    list.value = list.value.concat(res.data?.records || [])
    page.value += 1
  } finally {
    loading.value = false
  }
}

function goDetail(id) {
  router.push(`/memorials/${id}`)
}

onMounted(() => load(true))
</script>

<style scoped>
.toolbar-card {
  display: flex;
  margin-bottom: 16px;
}
.empty-card {
  text-align: center;
  padding: 48px 18px;
}
.empty-icon {
  font-size: 48px;
  color: #d4a028;
}
.empty-text {
  margin-top: 12px;
  font-size: 14px;
  color: #888888;
}
.memorial-card {
  cursor: pointer;
  padding: 0;
  overflow: hidden;
}
.cover-box {
  width: 100%;
  height: 160px;
  background: linear-gradient(135deg, #f3f1ea, #e7e0d2);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
}
.cover-img {
  width: 100%;
  height: 100%;
}
.cover-icon {
  font-size: 44px;
  color: #b8a98a;
}
.memorial-info {
  padding: 14px 18px;
}
.memorial-name {
  font-size: 16px;
  font-weight: 700;
  color: #222222;
  margin-bottom: 4px;
}
.memorial-owner {
  font-size: 13px;
  color: #666666;
  margin-bottom: 8px;
}
.memorial-meta {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #888888;
}
.memorial-meta .el-icon {
  font-size: 14px;
}
.dot {
  color: #cccccc;
}
.load-more {
  padding: 4px 16px 16px;
}
.no-more {
  text-align: center;
  font-size: 12px;
  color: #aaaaaa;
  padding: 8px 0 16px;
}
</style>
