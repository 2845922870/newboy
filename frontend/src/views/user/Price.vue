<template>
  <div class="user-container price-page">
    <div class="section-title">
      <div class="cn">服务价格</div>
      <div class="en">PRICING</div>
    </div>

    <div class="price-card card">
      <div class="pkg-title">默认套餐</div>
      <div class="pkg-desc">全国统一套餐</div>

      <table class="price-table">
        <thead>
          <tr>
            <th>体重</th>
            <th>价格（元）</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="(row, i) in priceRows" :key="i">
            <td>{{ row.weight }}</td>
            <td class="price-num">¥{{ row.price }}</td>
          </tr>
        </tbody>
      </table>

      <button class="btn-primary" @click="goQuickAppointment">立即预约</button>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()

const priceRows = [
  { weight: '0-5斤', price: 499 },
  { weight: '5-10斤', price: 599 },
  { weight: '10-20斤', price: 899 },
  { weight: '20-35斤', price: 1199 },
  { weight: '35-50斤', price: 1499 },
  { weight: '50-70斤', price: 1799 },
  { weight: '70-80斤', price: 2199 }
]

function goQuickAppointment() {
  router.push('/quick-appointment')
}
</script>

<style scoped>
.price-page { padding-bottom: 24px; }
.price-card { margin: 0 12px; }
.pkg-title {
  font-size: 18px;
  font-weight: 700;
  color: #233047;
}
.pkg-desc {
  font-size: 13px;
  color: #888888;
  margin-top: 4px;
}

.price-table {
  width: 100%;
  border-collapse: collapse;
  margin: 18px 0;
}
.price-table th,
.price-table td {
  padding: 12px 14px;
  text-align: center;
  border-bottom: 1px solid #f0f0f0;
  font-size: 14px;
}
.price-table thead th {
  background: #fafbfc;
  color: #888888;
  font-weight: 600;
  font-size: 13px;
}
.price-table tbody tr:nth-child(odd) {
  background: #fffaf0;
}
.price-table tbody tr:last-child td {
  border-bottom: none;
}
.price-num {
  color: #d4a028;
  font-weight: 700;
  font-size: 16px;
}
</style>
