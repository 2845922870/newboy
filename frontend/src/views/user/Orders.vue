<template>
  <div class="user-container">
    <div class="section-title">
      <div class="cn">我的订单</div>
      <div class="en">MY ORDERS</div>
    </div>

    <div v-loading="loading">
      <div v-if="orders.length === 0 && !loading" class="card empty-card">
        <el-icon class="empty-icon"><Tickets /></el-icon>
        <div class="empty-text">暂无订单</div>
      </div>

      <div v-for="o in orders" :key="o.id" class="card order-card" @click="goDetail(o)">
        <div class="order-head">
          <span class="order-no">订单号 {{ o.orderNo }}</span>
          <el-tag :type="statusType(o.orderStatus)" size="small" effect="light">
            {{ statusText(o.orderStatus) }}
          </el-tag>
        </div>

        <div class="order-body">
          <div class="order-row">
            <span class="label">服务时间</span>
            <span class="value">{{ o.serviceTime || '—' }}</span>
          </div>
          <div class="order-row">
            <span class="label">服务地址</span>
            <span class="value">{{ o.serviceAddress || '—' }}</span>
          </div>
          <div class="order-row">
            <span class="label">联系人</span>
            <span class="value">{{ o.contactName }} {{ o.contactPhone }}</span>
          </div>
          <div class="order-row">
            <span class="label">下单时间</span>
            <span class="value">{{ o.createdAt }}</span>
          </div>
        </div>

        <div class="order-foot">
          <div class="amount">
            <span class="amount-label">实付</span>
            <span class="amount-value">¥{{ o.payAmount }}</span>
            <span v-if="o.totalAmount != null && Number(o.totalAmount) !== Number(o.payAmount)" class="amount-origin">¥{{ o.totalAmount }}</span>
          </div>
          <div class="action-bar" @click.stop>
            <button v-if="o.orderStatus === 0" class="btn-ghost" @click="handleCancel(o)">取消</button>
            <button v-if="o.orderStatus === 0" class="btn-primary" @click="handlePay(o)">去支付</button>
            <button v-if="o.orderStatus === 3" class="btn-primary" @click="goDetail(o)">评价</button>
            <button v-if="[1, 2, 4].includes(o.orderStatus)" class="btn-ghost" @click="goDetail(o)">详情</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import { myOrders, payOrder, cancelOrder } from '@/api/order'

const router = useRouter()
const loading = ref(false)
const orders = ref([])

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

async function load() {
  loading.value = true
  try {
    const res = await myOrders()
    orders.value = res.data || []
  } finally {
    loading.value = false
  }
}

function goDetail(o) {
  router.push(`/orders/${o.id}`)
}

async function handlePay(o) {
  try {
    await payOrder(o.id, 1)
    ElMessage.success('支付成功')
    await load()
  } catch (e) {
    // 错误已统一提示
  }
}

async function handleCancel(o) {
  try {
    await ElMessageBox.confirm(`确定取消订单「${o.orderNo}」吗？`, '提示', { type: 'warning' })
    await cancelOrder(o.id)
    ElMessage.success('已取消')
    await load()
  } catch (e) {
    // 用户取消或取消失败
  }
}

onMounted(load)
</script>

<style scoped>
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
.order-card {
  cursor: pointer;
}
.order-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-bottom: 12px;
  border-bottom: 1px dashed #ececec;
}
.order-no {
  font-size: 13px;
  color: #666666;
  font-weight: 600;
}
.order-body {
  padding: 12px 0;
}
.order-row {
  display: flex;
  font-size: 13px;
  line-height: 22px;
  color: #222222;
}
.order-row .label {
  width: 76px;
  color: #888888;
  flex-shrink: 0;
}
.order-row .value {
  flex: 1;
  color: #222222;
  word-break: break-all;
}
.order-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding-top: 12px;
  border-top: 1px solid #f5f5f5;
}
.amount {
  display: flex;
  align-items: baseline;
  gap: 6px;
}
.amount-label {
  font-size: 12px;
  color: #888888;
}
.amount-value {
  font-size: 18px;
  font-weight: 700;
  color: #d4a028;
}
.amount-origin {
  font-size: 12px;
  color: #aaaaaa;
  text-decoration: line-through;
}
.action-bar {
  display: flex;
  gap: 10px;
}
.action-bar .btn-primary,
.action-bar .btn-ghost {
  width: auto;
  padding: 9px 18px;
  font-size: 13px;
}
:deep(.el-tag) {
  border-radius: 12px;
}
</style>
