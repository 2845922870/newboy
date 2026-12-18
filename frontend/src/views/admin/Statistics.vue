<template>
  <div class="admin-page">
    <!-- 概览卡片 -->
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

    <!-- 日期筛选 -->
    <el-card shadow="hover" class="filter-card">
      <div class="filter-bar">
        <span class="filter-label">日期范围：</span>
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          value-format="YYYY-MM-DD"
          style="width:340px"
        />
        <el-button type="primary" :loading="chartLoading" @click="loadCharts">刷新图表</el-button>
      </div>
    </el-card>

    <!-- 图表 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :xs="24" :md="12">
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <span class="chart-title">订单量趋势(柱状图)</span>
          </template>
          <div ref="orderChartRef" class="chart-box"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="12">
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <span class="chart-title">收入趋势(折线图)</span>
          </template>
          <div ref="revenueChartRef" class="chart-box"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <el-col :span="24">
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <span class="chart-title">服务类型占比(饼图)</span>
          </template>
          <div ref="pieChartRef" class="chart-box"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { User, List, Calendar, Money } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import {
  overview as fetchOverview,
  ordersStatistics,
  revenueStatistics
} from '@/api/admin/statistics'
import { serviceCategories } from '@/api/admin/category'

const overview = reactive({
  totalUsers: 0,
  totalOrders: 0,
  totalRevenue: 0,
  todayOrders: 0,
  totalPets: 0,
  totalMemorials: 0
})

const dateRange = ref([])
const chartLoading = ref(false)

const orderChartRef = ref(null)
const revenueChartRef = ref(null)
const pieChartRef = ref(null)
let orderChart = null
let revenueChart = null
let pieChart = null

function formatMoney(val) {
  const num = Number(val || 0)
  return num.toLocaleString('zh-CN', { minimumFractionDigits: 0, maximumFractionDigits: 2 })
}

function buildParams() {
  const params = {}
  if (dateRange.value && dateRange.value.length === 2) {
    params.startDate = dateRange.value[0]
    params.endDate = dateRange.value[1]
  }
  return params
}

async function loadOverview() {
  try {
    const res = await fetchOverview()
    Object.assign(overview, res.data || {})
  } catch (e) {
    // 忽略
  }
}

async function loadCharts() {
  chartLoading.value = true
  const params = buildParams()
  try {
    const [orderRes, revenueRes, catRes] = await Promise.all([
      ordersStatistics(params),
      revenueStatistics(params),
      serviceCategories()
    ])
    const orderList = orderRes.data || []
    const revenueList = revenueRes.data || []
    const cats = catRes.data || []

    await nextTick()
    renderOrderChart(orderList)
    renderRevenueChart(revenueList)
    renderPieChart(cats)
  } catch (e) {
    // 忽略
  } finally {
    chartLoading.value = false
  }
}

function renderOrderChart(list) {
  if (!orderChartRef.value) return
  if (!orderChart) orderChart = echarts.init(orderChartRef.value)
  orderChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 40, right: 20, top: 30, bottom: 30 },
    xAxis: { type: 'category', data: list.map((i) => i.date) },
    yAxis: { type: 'value', minInterval: 1 },
    series: [
      {
        name: '订单量',
        type: 'bar',
        data: list.map((i) => i.count),
        itemStyle: { color: '#d4a028', borderRadius: [4, 4, 0, 0] }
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

function renderPieChart(cats) {
  if (!pieChartRef.value) return
  if (!pieChart) pieChart = echarts.init(pieChartRef.value)
  const data = cats.map((c) => ({ name: c.categoryName, value: c.sort ?? 1 }))
  pieChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { bottom: 0 },
    series: [
      {
        name: '服务类型',
        type: 'pie',
        radius: ['40%', '65%'],
        avoidLabelOverlap: true,
        itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
        label: { show: false, position: 'center' },
        emphasis: { label: { show: true, fontSize: 16, fontWeight: 'bold' } },
        labelLine: { show: false },
        data: data.length ? data : [{ name: '暂无数据', value: 1 }]
      }
    ]
  })
}

function handleResize() {
  orderChart && orderChart.resize()
  revenueChart && revenueChart.resize()
  pieChart && pieChart.resize()
}

onMounted(async () => {
  await Promise.all([loadOverview(), loadCharts()])
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  orderChart && orderChart.dispose()
  revenueChart && revenueChart.dispose()
  pieChart && pieChart.dispose()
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

.filter-card {
  border-radius: 10px;
  margin-bottom: 16px;
}

.filter-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.filter-label {
  font-size: 14px;
  color: #606266;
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
