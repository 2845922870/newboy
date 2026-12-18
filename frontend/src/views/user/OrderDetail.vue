<template>
  <div class="user-container">
    <div class="top-back" @click="router.back()">
      <el-icon><ArrowLeft /></el-icon>
      <span>订单详情</span>
    </div>

    <div v-loading="loading">
      <template v-if="order">
        <div class="section-title">
          <div class="cn">订单 {{ order.orderNo }}</div>
          <div class="en">ORDER DETAIL</div>
        </div>

        <div class="card status-card" :class="'status-' + (order.status ?? order.orderStatus)">
          <el-tag :type="statusType(order.status ?? order.orderStatus)" effect="light">
            {{ statusText(order.status ?? order.orderStatus) }}
          </el-tag>
          <div class="status-amount">
            <span class="amount-label">实付金额</span>
            <span class="amount-value">¥{{ order.payAmount }}</span>
            <span v-if="order.totalAmount != null && Number(order.totalAmount) !== Number(order.payAmount)" class="amount-origin">¥{{ order.totalAmount }}</span>
          </div>
        </div>

        <div class="card">
          <div class="block-title">订单项目</div>
          <div v-for="(item, idx) in order.items" :key="idx" class="item-row">
            <div class="item-name">{{ item.serviceName }}</div>
            <div class="item-meta">
              <span class="item-qty">×{{ item.quantity }}</span>
              <span class="item-price">¥{{ item.price }}</span>
            </div>
          </div>
          <div v-if="!order.items || order.items.length === 0" class="empty-tip">暂无项目信息</div>
        </div>

        <!-- 评价区域 -->
        <div v-if="(order.status ?? order.orderStatus) === 3" class="card review-card">
          <div class="block-title">服务评价</div>

          <div v-if="existingReview" class="existing-review">
            <el-rate v-model="existingReview.rating" disabled />
            <div class="review-content">{{ existingReview.content }}</div>
          </div>

          <div v-else class="review-form">
            <div class="field">
              <label class="field-label">评分</label>
              <el-rate v-model="review.rating" />
            </div>
            <div class="field">
              <label class="field-label">评价内容</label>
              <textarea
                class="field-input textarea"
                v-model="review.content"
                rows="3"
                placeholder="说说您的感受，给其他用户一些参考"
              ></textarea>
            </div>
            <button class="btn-primary" :disabled="submitting" @click="handleSubmitReview">提交评价</button>
          </div>
        </div>
      </template>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useRoute, useRouter } from 'vue-router'
import { orderDetail } from '@/api/order'
import { addReview, getReviewByOrder } from '@/api/review'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const submitting = ref(false)
const order = ref(null)
const existingReview = ref(null)
const review = ref({ rating: 5, content: '' })

const statusMap = {
  0: { text: '待付款', type: 'warning' },
  1: { text: '已付款', type: 'primary' },
  2: { text: '服务中', type: 'success' },
  3: { text: '已完成', type: 'success' },
  4: { text: '已取消', type: 'info' }
}

function statusText(s) {
  return (statusMap[s] || { text: '未知' }).text
}
function statusType(s) {
  return (statusMap[s] || { type: 'info' }).type
}

async function loadDetail() {
  loading.value = true
  try {
    const res = await orderDetail(route.params.id)
    order.value = res.data
    const s = res.data?.status ?? res.data?.orderStatus
    if (s === 3) {
      loadExistingReview()
    }
  } finally {
    loading.value = false
  }
}

async function loadExistingReview() {
  try {
    const res = await getReviewByOrder(route.params.id)
    if (res.data) {
      existingReview.value = res.data
    }
  } catch (e) {
    // 暂无评价
  }
}

async function handleSubmitReview() {
  if (!review.value.rating) return ElMessage.warning('请选择评分')
  if (!review.value.content) return ElMessage.warning('请填写评价内容')

  submitting.value = true
  try {
    await addReview({
      orderId: route.params.id,
      rating: review.value.rating,
      content: review.value.content
    })
    ElMessage.success('评价提交成功')
    await loadExistingReview()
  } finally {
    submitting.value = false
  }
}

onMounted(loadDetail)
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
.status-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.status-amount {
  display: flex;
  align-items: baseline;
  gap: 6px;
}
.amount-label {
  font-size: 12px;
  color: #888888;
}
.amount-value {
  font-size: 20px;
  font-weight: 700;
  color: #d4a028;
}
.amount-origin {
  font-size: 12px;
  color: #aaaaaa;
  text-decoration: line-through;
}
.block-title {
  font-size: 15px;
  font-weight: 700;
  color: #233047;
  margin-bottom: 12px;
}
.item-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 0;
  border-bottom: 1px dashed #f0f0f0;
}
.item-row:last-child {
  border-bottom: none;
}
.item-name {
  font-size: 14px;
  color: #222222;
  flex: 1;
}
.item-meta {
  display: flex;
  align-items: center;
  gap: 12px;
}
.item-qty {
  font-size: 13px;
  color: #888888;
}
.item-price {
  font-size: 14px;
  font-weight: 600;
  color: #233047;
}
.empty-tip {
  text-align: center;
  font-size: 13px;
  color: #888888;
  padding: 12px 0;
}
.field {
  margin-bottom: 14px;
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
}
.existing-review {
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.review-content {
  font-size: 14px;
  color: #444444;
  line-height: 22px;
  background: #fafbfc;
  border-radius: 14px;
  padding: 12px 14px;
}
:deep(.el-tag) {
  border-radius: 12px;
}
</style>
