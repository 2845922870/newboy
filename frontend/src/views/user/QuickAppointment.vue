<template>
  <div class="user-container quick-page">
    <div class="section-title">
      <div class="cn">一键预约</div>
      <div class="en">QUICK BOOKING</div>
    </div>

    <!-- 预约对象展示（从套餐/服务页面跳转过来时显示） -->
    <div v-if="bookingTarget" class="target-card card">
      <div class="target-label">
        <el-tag v-if="bookingType === 'package'" type="warning" size="small">套餐</el-tag>
        <el-tag v-else type="primary" size="small">服务</el-tag>
      </div>
      <div class="target-info">
        <div class="target-name">{{ bookingTarget.name }}</div>
        <div class="target-desc">{{ bookingTarget.desc }}</div>
        <div class="target-price">¥{{ bookingTarget.price }}</div>
      </div>
    </div>

    <div class="quick-form card">
      <div class="quick-tag">24H SERVICE</div>
      <div class="quick-title">一键预约</div>
      <div class="quick-sub">填写信息，专属顾问尽快联系您</div>

      <div class="form-row">
        <label class="field-label">接宠地址</label>
        <input v-model="form.address" class="field-input" placeholder="请输入详细地址" />
      </div>
      <div class="form-row">
        <label class="field-label">联系电话</label>
        <input v-model="form.phone" class="field-input" placeholder="请输入手机号" maxlength="11" />
      </div>
      <div v-if="!bookingTarget" class="form-row">
        <label class="field-label">宠物重量</label>
        <input v-model="form.weight" class="field-input" placeholder="请输入重量 (kg)" type="number" />
      </div>

      <button class="btn-primary" :disabled="submitting" @click="handleSubmit">
        {{ submitting ? '提交中...' : '立即预约服务' }}
      </button>
    </div>

    <div class="quick-tip">
      <p>· 提交后专属顾问将在 30 分钟内与您联系</p>
      <p>· 如需更详细的预约，可前往 <router-link to="/appointment">完整预约页</router-link></p>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createAppointment } from '@/api/appointment'
import { createOrder } from '@/api/order'
import { packageDetail } from '@/api/package'
import { serviceDetail } from '@/api/service'

const route = useRoute()
const router = useRouter()
const submitting = ref(false)

const form = ref({ address: '', phone: '', weight: '' })

// 预约对象：从路由参数 packageId / serviceId 识别
const bookingType = ref('')    // 'package' | 'service' | ''
const bookingTarget = ref(null) // { name, desc, price, id }

/** 根据重量匹配默认套餐价（无指定对象时使用） */
function priceByWeight(weightKg) {
  const w = parseFloat(String(weightKg).trim()) || 0
  if (w <= 5) return 980
  if (w <= 10) return 1580
  if (w <= 20) return 2280
  return 3280
}

async function loadBookingTarget() {
  const packageId = route.query.packageId
  const serviceId = route.query.serviceId

  if (packageId) {
    try {
      const res = await packageDetail(packageId)
      const p = res.data
      bookingType.value = 'package'
      bookingTarget.value = {
        id: p.id,
        name: p.packageName,
        desc: p.description || '',
        price: Number(p.totalPrice).toFixed(0)
      }
    } catch (e) {
      console.warn('加载套餐详情失败', e)
    }
  } else if (serviceId) {
    try {
      const res = await serviceDetail(serviceId)
      const s = res.data
      bookingType.value = 'service'
      bookingTarget.value = {
        id: s.id,
        name: s.serviceName || s.name,
        desc: s.description || '',
        price: Number(s.price || 0).toFixed(0)
      }
    } catch (e) {
      console.warn('加载服务详情失败', e)
    }
  }
}

async function handleSubmit() {
  if (!form.value.address) { ElMessage.warning('请填写接宠地址'); return }
  if (!form.value.phone) { ElMessage.warning('请填写联系电话'); return }
  if (!bookingTarget.value && !form.value.weight) { ElMessage.warning('请填写宠物重量'); return }

  submitting.value = true
  try {
    const today = new Date().toISOString().slice(0, 10)

    // 1) 创建预约记录
    const appointmentPayload = {
      address: form.value.address,
      contactPhone: form.value.phone,
      appointmentDate: today,
      appointmentTime: '14:00:00',
      remark: ''
    }
    if (bookingType.value === 'package') {
      appointmentPayload.remark = `套餐预约: ${bookingTarget.value.name}`
    } else if (bookingType.value === 'service') {
      appointmentPayload.serviceId = bookingTarget.value.id
      appointmentPayload.remark = `服务预约: ${bookingTarget.value.name}`
    } else {
      appointmentPayload.remark = `宠物重量: ${form.value.weight}kg（默认套餐）`
    }
    await createAppointment(appointmentPayload)

    // 2) 同步创建待付款订单
    let totalAmount
    let orderPayload = {
      serviceAddress: form.value.address,
      contactPhone: form.value.phone,
      serviceTime: today + ' 14:00:00',
      remark: appointmentPayload.remark
    }

    if (bookingType.value === 'package') {
      // 套餐订单 —— 后端会根据 packageId 生成订单明细
      totalAmount = Number(bookingTarget.value.price)
      orderPayload.packageId = bookingTarget.value.id
      orderPayload.totalAmount = totalAmount
      orderPayload.payAmount = totalAmount
    } else if (bookingType.value === 'service') {
      // 单个服务订单
      totalAmount = Number(bookingTarget.value.price)
      orderPayload.serviceIds = [bookingTarget.value.id]
      orderPayload.totalAmount = totalAmount
      orderPayload.payAmount = totalAmount
    } else {
      // 一键预约默认套餐
      totalAmount = priceByWeight(form.value.weight)
      orderPayload.totalAmount = totalAmount
      orderPayload.payAmount = totalAmount
    }

    try {
      await createOrder(orderPayload)
      ElMessage.success('预约成功，已生成待付款订单')
    } catch (orderErr) {
      console.warn('订单创建失败', orderErr)
      ElMessage.warning('预约已创建，但订单生成失败，请稍后前往"我的订单"或联系客服')
    }
    router.push('/orders')
  } catch (e) {
    const msg = e?.response?.data?.message || '预约失败，请稍后重试'
    ElMessage.error(msg)
  } finally {
    submitting.value = false
  }
}

onMounted(loadBookingTarget)
</script>

<style scoped>
.quick-page { padding-bottom: 24px; }

.target-card {
  margin: 0 12px 12px;
  padding: 16px 18px;
  border-left: 3px solid #d4a028;
}
.target-label { margin-bottom: 8px; }
.target-name { font-size: 16px; font-weight: 700; color: #222222; }
.target-desc { font-size: 12px; color: #888888; margin-top: 4px; line-height: 1.6; }
.target-price { font-size: 18px; color: #d4a028; font-weight: 700; margin-top: 8px; }

.quick-form {
  margin: 0 12px;
  padding: 24px 18px 18px;
  position: relative;
}
.quick-tag {
  position: absolute;
  top: 14px;
  right: 14px;
  background: #233047;
  color: #ffd98a;
  font-size: 10px;
  letter-spacing: 1px;
  padding: 4px 10px;
  border-radius: 10px;
}
.quick-title { font-size: 19px; font-weight: 700; color: #233047; }
.quick-sub { font-size: 12px; color: #888888; margin-top: 4px; margin-bottom: 18px; }

.form-row { margin-bottom: 14px; }
.field-label {
  display: block;
  font-size: 13px;
  font-weight: 600;
  color: #233047;
  margin-bottom: 6px;
}

.quick-tip {
  margin: 20px 12px 0;
  padding: 14px 16px;
  background: #fffaf0;
  border-radius: 16px;
  font-size: 12px;
  color: #888888;
  line-height: 1.9;
}
.quick-tip a { color: #d4a028; font-weight: 600; }
</style>
