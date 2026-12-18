<template>
  <div class="user-container" v-loading="loading">
    <div v-if="service" class="detail-wrap">
      <!-- 顶部封面 -->
      <div class="cover" :class="{ 'cover-img-wrap': coverImg }" :style="coverImg ? {} : { background: coverColor }">
        <img v-if="coverImg" :src="coverImg" class="cover-img-real" :alt="service.serviceName"
             @error="onCoverError" />
        <template v-else>
          <el-icon :size="56"><Goods /></el-icon>
        </template>
      </div>

      <div class="info-card card">
        <div class="d-name">{{ service.serviceName || service.name }}</div>
        <div class="d-price">¥{{ service.price }}</div>
        <div class="d-desc">{{ service.description || '温柔体面的告别服务，全程专人陪同，让告别不再孤单。' }}</div>
        <div class="d-tags">
          <span class="d-tag">专人陪同</span>
          <span class="d-tag">24h 服务</span>
          <span class="d-tag">全程透明</span>
        </div>
      </div>

      <!-- 推荐套餐（仅显示包含当前服务的套餐） -->
      <div class="section-title">
        <div class="cn">推荐套餐</div>
        <div class="en">PACKAGES</div>
      </div>
      <div class="pkg-list">
        <div v-for="p in packages" :key="p.id" class="pkg-item card" @click="goPackage(p.id)">
          <div class="pkg-info">
            <div class="pkg-name">{{ p.packageName || p.name }}</div>
            <div class="pkg-desc">{{ p.description }}</div>
          </div>
          <div class="pkg-price">¥{{ formatPrice(p) }}</div>
          <el-icon class="pkg-arrow"><ArrowRight /></el-icon>
        </div>
        <div v-if="!packages.length" class="empty-mini">暂无关联套餐</div>
      </div>

      <!-- 评价列表 -->
      <div class="section-title">
        <div class="cn">用户评价</div>
        <div class="en">REVIEWS</div>
      </div>
      <div class="review-list">
        <div v-for="rv in reviews" :key="rv.id" class="review-item card">
          <div class="rv-head">
            <div class="rv-avatar">{{ (rv.userNickname || 'U')[0] }}</div>
            <div class="rv-name">{{ rv.userNickname || '匿名用户' }}</div>
            <div class="rv-stars">
              <el-icon v-for="n in 5" :key="n" :style="{ color: n <= rv.rating ? '#d4a028' : '#ddd' }"><Star /></el-icon>
            </div>
          </div>
          <div class="rv-text">{{ rv.content }}</div>
        </div>
        <div v-if="!reviews.length" class="empty-mini">暂无评价</div>
      </div>

      <!-- 底部立即预约 -->
      <div class="bottom-bar">
        <button class="btn-primary" @click="goQuickAppointment">立即预约</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Goods, Star, ArrowRight } from '@element-plus/icons-vue'
import { serviceDetail } from '@/api/service'
import { packageListByService } from '@/api/package'
import { listReviewsByService } from '@/api/review'
import { getPackageImage, getServiceImage } from '@/constants/serviceImages'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const service = ref(null)
const packages = ref([])
const reviews = ref([])
const coverColor = ref('#fff4d6')

// 封面降级状态
const coverFailedLevel = ref('')

// 封面图：用户上传 → 默认服务图 → null
const coverImg = computed(() => {
  if (!service.value) return null
  const id = service.value.id
  const level = coverFailedLevel.value
  if (!level) {
    const pkg = getPackageImage(id)
    if (pkg) return pkg
    const def = getServiceImage(id)
    if (def) { coverFailedLevel.value = 'service'; return def }
    coverFailedLevel.value = 'none'; return null
  }
  if (level === 'package') {
    const def = getServiceImage(id)
    if (def) { coverFailedLevel.value = 'service'; return def }
    coverFailedLevel.value = 'none'; return null
  }
  return null
})

function onCoverError(e) {
  const id = service.value?.id
  if (!id) { coverFailedLevel.value = 'none'; return }
  const level = coverFailedLevel.value
  if (!level) {
    const pkg = getPackageImage(id)
    coverFailedLevel.value = (pkg && e.target.src.endsWith(pkg)) ? 'package' : 'service'
  } else if (level === 'package') {
    coverFailedLevel.value = 'service'
  } else if (level === 'service') {
    coverFailedLevel.value = 'none'
  }
  const next = coverImg.value
  if (next) {
    e.target.removeAttribute('onerror')
    e.target.src = next
  }
}

watch(() => route.params.id, () => {
  coverFailedLevel.value = ''
})

// 套餐价格格式化
function formatPrice(p) {
  const price = p.discountPrice || p.finalPrice || p.totalPrice || p.price
  if (price == null) return '0'
  return Number(price).toFixed(0)
}

async function load() {
  const id = route.params.id
  loading.value = true
  try {
    const [sRes, pRes, rRes] = await Promise.all([
      serviceDetail(id),
      packageListByService(id).catch(() => ({ data: [] })),
      listReviewsByService(id).catch(() => ({ data: [] }))
    ])
    service.value = sRes.data
    const colors = ['#fff4d6', '#d6eaff', '#d6f0e0', '#ffe0ec']
    coverColor.value = colors[(Number(id) || 0) % colors.length]
    packages.value = pRes.data || []
    reviews.value = rRes.data || []
  } finally {
    loading.value = false
  }
}

function goPackage(id) {
  router.push(`/packages/${id}`)
}

function goQuickAppointment() {
  router.push({ path: '/quick-appointment', query: { serviceId: route.params.id } })
}

onMounted(load)
</script>

<style scoped>
.detail-wrap { padding-bottom: 90px; }
.cover {
  height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #233047;
  background: linear-gradient(135deg, #ffd98a 0%, #f5c97a 100%);
}
.cover-img-wrap { padding: 0; align-items: stretch; justify-content: stretch; background: transparent; }
.cover-img-real { width: 100%; height: 100%; object-fit: cover; display: block; }
.info-card { margin: -16px 12px 0; position: relative; z-index: 2; }
.d-name { font-size: 20px; font-weight: 700; color: #222222; }
.d-price { font-size: 22px; color: #d4a028; font-weight: 700; margin-top: 10px; }
.d-desc { font-size: 13px; color: #666666; line-height: 1.7; margin-top: 10px; }
.d-tags { display: flex; gap: 8px; margin-top: 12px; flex-wrap: wrap; }
.d-tag { padding: 4px 10px; background: #fff4d6; color: #d4a028; font-size: 11px; border-radius: 12px; }

.pkg-list, .review-list { padding: 0 12px; }
.pkg-item { display: flex; align-items: center; gap: 12px; cursor: pointer; transition: background .15s; }
.pkg-item:active { background: #fafafa; }
.pkg-info { flex: 1; }
.pkg-name { font-size: 14px; font-weight: 600; color: #222222; }
.pkg-desc { font-size: 12px; color: #888888; margin-top: 4px; }
.pkg-price { color: #d4a028; font-weight: 700; font-size: 16px; flex-shrink: 0; }
.pkg-arrow { color: #cccccc; flex-shrink: 0; }

.review-item { padding: 14px 16px; }
.rv-head { display: flex; align-items: center; gap: 10px; }
.rv-avatar {
  width: 32px; height: 32px; border-radius: 50%;
  background: #d4a028; color: #fff;
  display: flex; align-items: center; justify-content: center;
  font-size: 13px; font-weight: 600;
}
.rv-name { flex: 1; font-size: 13px; color: #222222; font-weight: 600; }
.rv-stars { display: flex; gap: 2px; }
.rv-text { font-size: 13px; color: #666666; line-height: 1.6; margin-top: 8px; }

.empty-mini { text-align: center; color: #aaa; font-size: 12px; padding: 16px; }

.bottom-bar {
  position: fixed;
  bottom: 70px;
  left: 50%;
  transform: translateX(-50%);
  width: 100%;
  max-width: 480px;
  padding: 10px 16px;
  background: #ffffff;
  border-top: 1px solid #f0f0f0;
  box-shadow: 0 -2px 12px rgba(0,0,0,0.04);
  z-index: 100;
}
</style>
