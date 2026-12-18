<template>
  <div class="admin-page">
    <!-- 顶部统计卡片 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :xs="12" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background:#e8f4fd;color:#409eff">
            <el-icon><User /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ overview.totalUsers ?? 0 }}</div>
            <div class="stat-label">用户总数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background:#fdf0e8;color:#e6a23c">
            <el-icon><List /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ overview.totalOrders ?? 0 }}</div>
            <div class="stat-label">订单总数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background:#e8f8ee;color:#67c23a">
            <el-icon><Calendar /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ overview.todayOrders ?? 0 }}</div>
            <div class="stat-label">今日订单</div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background:#fbf0f3;color:#f56c6c">
            <el-icon><Money /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">¥{{ formatMoney(overview.totalRevenue) }}</div>
            <div class="stat-label">总收入</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 次级统计 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :span="12">
        <el-card shadow="hover" class="mini-card">
          <div class="mini-info">
            <div class="mini-value">{{ overview.totalPets ?? 0 }}</div>
            <div class="mini-label">宠物总数</div>
          </div>
          <el-icon class="mini-icon"><Brush /></el-icon>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover" class="mini-card">
          <div class="mini-info">
            <div class="mini-value">{{ overview.totalMemorials ?? 0 }}</div>
            <div class="mini-label">纪念馆总数</div>
          </div>
          <el-icon class="mini-icon"><Sunrise /></el-icon>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区 -->
    <el-row :gutter="16">
      <el-col :xs="24" :md="12">
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <span class="chart-title">订单趋势</span>
          </template>
          <div ref="orderChartRef" class="chart-box"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="12">
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <span class="chart-title">收入趋势</span>
          </template>
          <div ref="revenueChartRef" class="chart-box"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { User, List, Calendar, Money, Brush, Sunrise } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { overview as fetchOverview, ordersStatistics, revenueStatistics } from '@/api/admin/statistics'

const overview = reactive({
  totalUsers: 0,
  totalOrders: 0,
  totalRevenue: 0,
  todayOrders: 0,
  totalPets: 0,
  totalMemorials: 0
})

const orderChartRef = ref(null)
const revenueChartRef = ref(null)
let orderChart = null
let revenueChart = null

function formatMoney(val) {
  const num = Number(val || 0)
  return num.toLocaleString('zh-CN', { minimumFractionDigits: 0, maximumFractionDigits: 2 })
}

async function loadOverview() {
  try {
    const res = await fetchOverview()
    Object.assign(overview, res.data || {})
  } catch (e) {
    // 忽略，统计为 0
  }
}

async function loadCharts() {
  try {
    const [orderRes, revenueRes] = await Promise.all([
      ordersStatistics(),
      revenueStatistics()
    ])
    const orderList = orderRes.data || []
    const revenueList = revenueRes.data || []

    await nextTick()
    renderOrderChart(orderList)
    renderRevenueChart(revenueList)
  } catch (e) {
    // 忽略
  }
}

function renderOrderChart(list) {
  if (!orderChartRef.value) return
  if (!orderChart) orderChart = echarts.init(orderChartRef.value)
  orderChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 40, right: 20, top: 30, bottom: 30 },
    xAxis: { type: 'category', data: list.map((i) => i.date), boundaryGap: false },
    yAxis: { type: 'value', minInterval: 1 },
    series: [
      {
        name: '订单量',
        type: 'line',
        smooth: true,
        data: list.map((i) => i.count),
        itemStyle: { color: '#d4a028' },
        areaStyle: { color: 'rgba(212,160,40,0.15)' }
      }
    ]
  })
}

function renderRevenueChart(list) {
  if (!revenueChartRef.value) return
  if (!revenueChart) revenueChart = echarts.init(revenueChartRef.value)
  revenueChart.setOption({
    tooltip: { trigger: 'axis', valueFormatter: (v) => '¥' + formatMoney(v) },
    grid: { left: 50, right: 20, top: 30, bottom: 30 },
    xAxis: { type: 'category', data: list.map((i) => i.date), boundaryGap: false },
    yAxis: { type: 'value' },
    series: [
      {
        name: '收入',
        type: 'line',
        smooth: true,
        data: list.map((i) => i.amount),
        itemStyle: { color: '#409eff' },
        areaStyle: { color: 'rgba(64,158,255,0.15)' }
      }
    ]
  })
}

function handleResize() {
  orderChart && orderChart.resize()
  revenueChart && revenueChart.resize()
}

onMounted(async () => {
  await Promise.all([loadOverview(), loadCharts()])
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  orderChart && orderChart.dispose()
  revenueChart && revenueChart.dispose()
})
</script>

<style scoped>
.admin-page {
  padding: 0;
}

.stat-row {
  margin-bottom: 16px;
}

.stat-card {
  border-radius: 10px;
}

.stat-card :deep(.el-card__body) {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 18px 20px;
}

.stat-icon {
  width: 52px;
  height: 52px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 26px;
  flex-shrink: 0;
}

.stat-value {
  font-size: 26px;
  font-weight: 700;
  color: #233047;
  line-height: 1.2;
}

.stat-label {
  font-size: 13px;
  color: #909399;
  margin-top: 4px;
}

.mini-card :deep(.el-card__body) {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
}

.mini-value {
  font-size: 22px;
  font-weight: 700;
  color: #233047;
}

.mini-label {
  font-size: 13px;
  color: #909399;
  margin-top: 4px;
}

.mini-icon {
  font-size: 32px;
  color: #d4a028;
}

.chart-card {
  border-radius: 10px;
}

.chart-title {
  font-size: 15px;
  font-weight: 600;
  color: #233047;
}

.chart-box {
  width: 100%;
  height: 320px;
}
</style>
