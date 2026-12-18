<template>
  <div class="user-container">
    <div class="section-title">
      <div class="cn">服务大厅</div>
      <div class="en">ALL SERVICES</div>
    </div>

    <!-- 搜索 -->
    <div class="search-bar">
      <input v-model="keyword" class="field-input" placeholder="搜索服务名称" @input="onSearch" />
    </div>

    <!-- 分类筛选 -->
    <div class="category-chips">
      <span class="chip" :class="{ on: !selectedCat }" @click="selectCat(null)">全部</span>
      <span v-for="c in categories" :key="c.id" class="chip" :class="{ on: selectedCat === c.id }" @click="selectCat(c.id)">
        {{ c.categoryName || c.name }}
      </span>
    </div>

    <!-- 服务列表 -->
    <div class="svc-list">
      <div v-for="s in filtered" :key="s.id" class="svc-item card" @click="goDetail(s)">
        <!-- 图片位置：三层降级，见 resolveImg(s) -->
        <div v-if="resolveImg(s)" class="svc-img-wrap">
          <img :src="resolveImg(s)" class="svc-img-real" :alt="s.packageName"
               @error="onImgError($event, s)" />
        </div>
        <div v-else class="svc-img" :style="{ background: pickColor(s.id) }">
          <el-icon :size="30"><Goods /></el-icon>
        </div>
        <div class="svc-info">
          <div class="svc-name">{{ s.packageName || s.name }}</div>
          <div class="svc-desc">{{ s.description || '温柔体面的告别服务' }}</div>
          <div class="svc-price">
            <span v-if="s.discount != null && s.discount < 1 && s.discountPrice" class="price-sale">¥{{ s.discountPrice }}</span>
            <span class="price-base" :class="{ 'price-strike': s.discount != null && s.discount < 1 }">¥{{ s.totalPrice }}</span>
          </div>
        </div>
        <el-icon class="svc-arrow"><ArrowRight /></el-icon>
      </div>
      <div v-if="!filtered.length && !loading" class="empty-tip">
        <el-icon :size="40"><Box /></el-icon>
        <div>暂无服务</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { packageList } from '@/api/package'
import { serviceCategories } from '@/api/service'
import { getPackageImage, getServiceImage } from '@/constants/serviceImages'

// 三层降级：尝试过的图片层
const tried = reactive({})

// 获取用于图片映射的 serviceId（优先用 sourceServiceId，否则用 package 的 id）
function imgKey(s) {
  return s.sourceServiceId || s.id
}

function resolveImg(s) {
  const id = imgKey(s)
  const state = tried[s.id]
  if (!state) {
    const pkg = getPackageImage(id)
    if (pkg) return pkg
    const def = getServiceImage(id)
    if (def) { tried[s.id] = 'service'; return def }
    tried[s.id] = 'none'; return null
  }
  if (state === 'package') {
    const def = getServiceImage(id)
    if (def) { tried[s.id] = 'service'; return def }
    tried[s.id] = 'none'; return null
  }
  if (state === 'service') return null
  return null
}

function onImgError(e, s) {
  const state = tried[s.id]
  if (!state) {
    const pkg = getPackageImage(imgKey(s))
    if (pkg && e.target.src.endsWith(pkg)) {
      tried[s.id] = 'package'
    } else {
      tried[s.id] = 'service'
    }
  } else if (state === 'package') {
    tried[s.id] = 'service'
  } else if (state === 'service') {
    tried[s.id] = 'none'
  }
  const next = resolveImg(s)
  if (next) {
    e.target.removeAttribute('onerror')
    e.target.src = next
  } else {
    tried[s.id] = 'none'
  }
}

const router = useRouter()
const keyword = ref('')
const selectedCat = ref(null)
const categories = ref([])
const services = ref([])
const loading = ref(false)

const colors = ['#fff4d6', '#d6eaff', '#d6f0e0', '#ffe0ec']
function pickColor(id) {
  return colors[(id || 0) % colors.length]
}

const filtered = ref([])
function applyFilter() {
  let arr = services.value
  if (selectedCat.value) arr = arr.filter(s => s.categoryId === selectedCat.value)
  if (keyword.value.trim()) {
    const kw = keyword.value.trim().toLowerCase()
    arr = arr.filter(s => ((s.packageName || s.name) || '').toLowerCase().includes(kw))
  }
  filtered.value = arr
}

let searchTimer = null
function onSearch() {
  clearTimeout(searchTimer)
  searchTimer = setTimeout(applyFilter, 200)
}

function selectCat(id) {
  selectedCat.value = id
  applyFilter()
}

function goDetail(s) {
  // 有 sourceServiceId 说明是单个服务，跳转服务详情；否则跳转套餐详情
  if (s.sourceServiceId) {
    router.push(`/services/${s.sourceServiceId}`)
  } else {
    router.push(`/packages/${s.id}`)
  }
}

async function loadData() {
  loading.value = true
  try {
    const [catRes, pkgRes] = await Promise.all([serviceCategories(), packageList()])
    categories.value = catRes.data || []
    // 套餐列表包含所有上架的套餐（3个组合 + 12个服务）
    services.value = pkgRes.data || []
    applyFilter()
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>

<style scoped>
.search-bar { padding: 0 12px 10px; }
.category-chips {
  display: flex;
  gap: 8px;
  padding: 0 12px 14px;
  overflow-x: auto;
  flex-wrap: nowrap;
  -webkit-overflow-scrolling: touch;
}
.category-chips::-webkit-scrollbar { display: none; }
.chip {
  flex-shrink: 0;
  padding: 6px 14px;
  background: #ffffff;
  border-radius: 18px;
  font-size: 13px;
  color: #666666;
  cursor: pointer;
  border: 1px solid #ececec;
}
.chip.on { background: #d4a028; color: #ffffff; border-color: #d4a028; }

.svc-list { padding: 0 12px; }
.svc-item {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
}
.svc-img {
  width: 72px;
  height: 72px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #233047;
  flex-shrink: 0;
}
.svc-img-wrap {
  width: 72px;
  height: 72px;
  border-radius: 16px;
  overflow: hidden;
  flex-shrink: 0;
}
.svc-img-real {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}
.svc-info { flex: 1; min-width: 0; }
.svc-name { font-size: 15px; font-weight: 600; color: #222222; }
.svc-cat { font-size: 11px; color: #888888; margin-top: 2px; }
.svc-desc {
  font-size: 12px;
  color: #888888;
  margin-top: 4px;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.svc-price { color: #d4a028; font-weight: 700; margin-top: 6px; display: flex; align-items: center; gap: 6px; }
.price-sale { font-size: 16px; }
.price-base { font-size: 13px; color: #d4a028; }
.price-strike { text-decoration: line-through; color: #bbb; font-size: 12px; }
.svc-arrow { color: #cccccc; flex-shrink: 0; }

.empty-tip {
  text-align: center;
  color: #aaaaaa;
  padding: 40px 0;
  font-size: 13px;
}
.empty-tip .el-icon { margin-bottom: 8px; }
</style>
