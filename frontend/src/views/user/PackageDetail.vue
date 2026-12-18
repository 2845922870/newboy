<template>
  <div class="user-container" v-loading="loading">
    <div v-if="pkg" class="detail-wrap">
      <!-- 顶部信息 -->
      <div class="pkg-header card">
        <div class="pkg-badge">{{ pkg.packageCode || 'PACKAGE' }}</div>
        <div class="pkg-title">{{ pkg.packageName }}</div>
        <div class="pkg-desc">{{ pkg.description || '精选套餐，温柔告别' }}</div>
        <div class="pkg-price-row">
          <div class="pkg-total">
            <span class="label">套餐价</span>
            <span class="val">¥{{ formatPrice(pkg.totalPrice) }}</span>
          </div>
          <div v-if="pkg.discount && Number(pkg.discount) < 1" class="pkg-discount">
            <el-tag type="warning" size="small">折扣 {{ Number(pkg.discount * 10).toFixed(1) }}折</el-tag>
          </div>
        </div>
      </div>

      <!-- 套餐包含的服务 -->
      <div class="section-title">
        <div class="cn">套餐包含服务</div>
        <div class="en">SERVICES INCLUDED</div>
      </div>
      <div class="svc-list">
        <div v-for="(s, i) in pkg.services" :key="s.serviceId || i" class="svc-item card" @click="goService(s.serviceId)">
          <div class="svc-icon-wrap" :style="{ background: pickColor(i) }">
            <el-icon :size="24"><Goods /></el-icon>
          </div>
          <div class="svc-info">
            <div class="svc-name">{{ s.serviceName }}</div>
            <div class="svc-desc">单价 ¥{{ formatPrice(s.price) }}{{ s.duration ? ' · ' + s.duration + '分钟' : '' }}</div>
          </div>
          <div class="svc-qty">×{{ s.quantity || 1 }}</div>
        </div>
        <div v-if="!pkg.services || !pkg.services.length" class="empty-mini">暂无服务</div>
      </div>

      <!-- 底部操作 -->
      <div class="bottom-bar">
        <button class="btn-primary" @click="goAppointment">立即预约</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Goods } from '@element-plus/icons-vue'
import { packageDetail } from '@/api/package'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const pkg = ref(null)

const colors = ['#fff4d6', '#d6eaff', '#d6f0e0', '#ffe0ec']
function pickColor(i) {
  return colors[(i || 0) % colors.length]
}

function formatPrice(v) {
  if (v == null) return '0'
  return Number(v).toFixed(0)
}

async function load() {
  const id = route.params.id
  loading.value = true
  try {
    const res = await packageDetail(id)
    pkg.value = res.data
  } finally {
    loading.value = false
  }
}

function goService(id) {
  router.push(`/services/${id}`)
}

function goAppointment() {
  router.push({ path: '/quick-appointment', query: { packageId: route.params.id } })
}

onMounted(load)
</script>

<style scoped>
.detail-wrap { padding: 12px 12px 90px; }

.pkg-header { padding: 20px 18px; }
.pkg-badge {
  display: inline-block;
  font-size: 11px;
  letter-spacing: 1px;
  color: #d4a028;
  background: #fff4d6;
  padding: 3px 10px;
  border-radius: 10px;
  margin-bottom: 10px;
}
.pkg-title { font-size: 20px; font-weight: 700; color: #222222; }
.pkg-desc { font-size: 13px; color: #666666; line-height: 1.7; margin-top: 8px; }
.pkg-price-row { display: flex; align-items: center; gap: 12px; margin-top: 14px; }
.pkg-total .label { font-size: 12px; color: #888888; margin-right: 6px; }
.pkg-total .val { font-size: 22px; color: #d4a028; font-weight: 700; }

.svc-list { padding: 0; }
.svc-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 16px;
  cursor: pointer;
  transition: background .15s;
}
.svc-item:active { background: #fafafa; }
.svc-icon-wrap {
  width: 44px; height: 44px;
  border-radius: 12px;
  display: flex; align-items: center; justify-content: center;
  color: #233047;
  flex-shrink: 0;
}
.svc-info { flex: 1; min-width: 0; }
.svc-name { font-size: 14px; font-weight: 600; color: #222222; }
.svc-desc { font-size: 12px; color: #888888; margin-top: 3px; }
.svc-qty { color: #d4a028; font-weight: 600; font-size: 14px; flex-shrink: 0; }

.empty-mini { text-align: center; color: #aaa; font-size: 12px; padding: 20px; }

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
