<template>
  <div class="user-container home">
    <!-- 顶部 banner -->
    <div class="banner">
      <!-- 图片位置：秋天大树、人与宠物、彩虹的治愈插画 -->
      <div class="banner-bg">
        <div class="banner-overlay">
          <div class="banner-title">温润告别<br />伴爱归途</div>
          <div class="banner-sub">让每一份陪伴都有温柔的归程</div>
        </div>
      </div>
    </div>

    <!-- 4 圆形图标功能入口 -->
    <div class="entry-grid">
      <div class="entry-item" @click="goAppointment">
        <div class="entry-circle yellow"><el-icon><Calendar /></el-icon></div>
        <span>预约服务</span>
      </div>
      <div class="entry-item" @click="goGuide">
        <div class="entry-circle blue"><el-icon><Reading /></el-icon></div>
        <span>善后指南</span>
      </div>
      <div class="entry-item" @click="goPrice">
        <div class="entry-circle green"><el-icon><Wallet /></el-icon></div>
        <span>服务价格</span>
      </div>
      <div class="entry-item" @click="goContact">
        <div class="entry-circle pink"><el-icon><Phone /></el-icon></div>
        <span>联系我们</span>
      </div>
    </div>

    <!-- 一键预约表单卡片 -->
    <div class="quick-form card">
      <div class="quick-tag">24H SERVICE</div>
      <div class="quick-title">一键预约</div>
      <div class="quick-sub">填写信息，专属顾问尽快联系您</div>
      <div class="form-row">
        <input v-model="form.address" class="field-input" placeholder="接宠地址" />
      </div>
      <div class="form-row">
        <input v-model="form.phone" class="field-input" placeholder="联系电话" />
      </div>
      <div class="form-row">
        <input v-model="form.weight" class="field-input" placeholder="宠物重量 (kg)" />
      </div>
      <button class="btn-primary" @click="handleQuickSubmit">立即预约服务</button>
    </div>

    <!-- 核心服务模块 -->
    <div ref="coreRef" class="section-title">
      <div class="cn">核心服务</div>
      <div class="en">CORE SERVICES</div>
    </div>
    <div class="core-list">
      <div v-for="item in coreServices" :key="item.title" class="core-item card" @click="goServices">
        <div class="core-icon" :style="{ background: item.bg }">
          <el-icon><component :is="item.icon" /></el-icon>
        </div>
        <div class="core-text">
          <div class="core-title">{{ item.title }}</div>
          <div class="core-desc">{{ item.desc }}</div>
        </div>
        <el-icon class="core-arrow"><ArrowRight /></el-icon>
      </div>
    </div>

    <!-- 热门服务展示 -->
    <div class="section-title">
      <div class="cn">热门服务</div>
      <div class="en">HOT SERVICES</div>
    </div>
    <div class="hot-list">
      <div v-for="svc in services" :key="svc.id" class="hot-item card" @click="goService(svc.id)">
        <!-- 图片位置：服务封面 -->
        <div class="hot-img" :style="{ background: svc.color }">
          <el-icon :size="32"><component :is="svc.iconName" /></el-icon>
        </div>
        <div class="hot-info">
          <div class="hot-name">{{ svc.serviceName || svc.name }}</div>
          <div class="hot-desc">{{ svc.description }}</div>
          <div class="hot-price">¥{{ svc.price }}</div>
        </div>
      </div>
    </div>

    <!-- 评价模块 -->
    <div class="section-title">
      <div class="cn">暖心评价</div>
      <div class="en">CLIENT TESTIMONIALS</div>
    </div>
    <div class="review-list">
      <div v-for="(rv, i) in reviews" :key="i" class="review-item card">
        <div class="review-head">
          <div class="review-avatar">{{ rv.user[0] }}</div>
          <div class="review-user">
            <div class="review-name">{{ rv.user }}</div>
            <div class="review-store">{{ rv.store }}</div>
          </div>
          <div class="review-stars">
            <el-icon v-for="n in 5" :key="n" :style="{ color: n <= rv.rating ? '#d4a028' : '#dddddd' }">
              <Star />
            </el-icon>
          </div>
        </div>
        <div class="review-text">"{{ rv.content }}"</div>
      </div>
    </div>

    <div class="footer-tip">—— 每一份陪伴都值得被温柔对待 ——</div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Calendar, Reading, Wallet, Phone, ArrowRight, Star,
  Sunset, Goods, Present, Service, Moon
} from '@element-plus/icons-vue'
import { serviceList } from '@/api/service'

const router = useRouter()
const coreRef = ref(null)

const form = ref({ address: '', phone: '', weight: '' })

const coreServices = [
  { title: '安详告别', desc: '温柔仪式，体面送别', icon: Sunset, bg: '#fff4d6' },
  { title: '纪念花园', desc: '安葬于一隅静谧', icon: Present, bg: '#d6eaff' },
  { title: '爪印纪念品', desc: '留存专属印记', icon: Goods, bg: '#d6f0e0' },
  { title: '哀伤支持', desc: '心理疏导陪伴', icon: Moon, bg: '#ffe0ec' }
]

const services = ref([])
const colorPool = ['#fff4d6', '#d6eaff', '#d6f0e0', '#ffe0ec']
const iconPool = ['Service', 'Goods', 'Present', 'Sunset']

async function loadServices() {
  try {
    const res = await serviceList()
    const list = res.data || []
    services.value = (list.slice(0, 4)).map((s, i) => ({
      ...s,
      color: colorPool[i % colorPool.length],
      iconName: iconPool[i % iconPool.length]
    }))
  } catch (e) {
    // 静默
  }
}

const reviews = [
  { user: '林女士', store: '云朵告别馆', rating: 5, content: '整个告别过程温柔得体，让我和毛孩子好好说了再见，谢谢你们。' },
  { user: '陈先生', store: '彩虹桥服务', rating: 5, content: '从接宠到火化都很细致，纪念品也很精致，强烈推荐。' },
  { user: '王女士', store: '安桥纪念园', rating: 4, content: '环境很安静，工作人员态度亲切，让悲伤的告别变得温暖。' }
]

function goAppointment() {
  if (!localStorage.getItem('pf_token')) {
    router.push({ path: '/login', query: { redirect: '/quick-appointment' } })
  } else {
    router.push('/quick-appointment')
  }
}
function goServices() { router.push('/services') }
function goGuide() { router.push('/guide') }
function goPrice() { router.push('/price') }
function goContact() { router.push('/contact') }
function goService(id) { router.push(`/services/${id}`) }

function handleQuickSubmit() {
  if (!form.value.address || !form.value.phone) {
    ElMessage.warning('请填写地址和联系电话')
    return
  }
  ElMessage.success('预约已提交，专属顾问将尽快与您联系')
  form.value = { address: '', phone: '', weight: '' }
}

onMounted(loadServices)
</script>

<style scoped>
.home { padding-bottom: 16px; }

.banner { padding: 0; }
.banner-bg {
  height: 220px;
  background: linear-gradient(135deg, #ffd98a 0%, #f5c97a 50%, #e8b25a 100%);
  position: relative;
  overflow: hidden;
}
.banner-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, rgba(35,48,71,0.15) 0%, rgba(35,48,71,0.55) 100%);
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 0 22px;
  color: #ffffff;
}
.banner-title {
  font-size: 26px;
  font-weight: 800;
  line-height: 1.3;
  text-shadow: 0 2px 8px rgba(0,0,0,0.2);
}
.banner-sub {
  font-size: 13px;
  margin-top: 10px;
  opacity: 0.92;
}

.entry-grid {
  display: flex;
  padding: 18px 12px 4px;
  background: #ffffff;
  margin: -16px 12px 0;
  border-radius: 20px;
  box-shadow: 0 4px 16px rgba(0,0,0,0.06);
  position: relative;
  z-index: 2;
}
.entry-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}
.entry-circle {
  width: 52px;
  height: 52px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  color: #233047;
}
.entry-circle.yellow { background: #fff4d6; }
.entry-circle.blue { background: #d6eaff; }
.entry-circle.green { background: #d6f0e0; }
.entry-circle.pink { background: #ffe0ec; }
.entry-item span { font-size: 12px; color: #666666; }

.quick-form {
  margin: 16px 12px;
  position: relative;
  padding-top: 28px;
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
.quick-sub { font-size: 12px; color: #888888; margin-top: 4px; margin-bottom: 14px; }
.form-row { margin-bottom: 10px; }

.core-list, .hot-list, .review-list { padding: 0 12px; }

.core-item {
  display: flex;
  align-items: center;
  gap: 14px;
  cursor: pointer;
}
.core-icon {
  width: 46px;
  height: 46px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  color: #233047;
  flex-shrink: 0;
}
.core-text { flex: 1; }
.core-title { font-size: 15px; font-weight: 600; color: #222222; }
.core-desc { font-size: 12px; color: #888888; margin-top: 3px; }
.core-arrow { color: #cccccc; font-size: 16px; }

.hot-item {
  display: flex;
  gap: 12px;
  cursor: pointer;
}
.hot-img {
  width: 76px;
  height: 76px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #233047;
  flex-shrink: 0;
}
.hot-info { flex: 1; display: flex; flex-direction: column; justify-content: center; }
.hot-name { font-size: 15px; font-weight: 600; color: #222222; }
.hot-desc {
  font-size: 12px;
  color: #888888;
  margin-top: 4px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.hot-price { color: #d4a028; font-weight: 700; margin-top: 6px; }

.review-item { padding: 16px; }
.review-head { display: flex; align-items: center; gap: 10px; }
.review-avatar {
  width: 38px;
  height: 38px;
  border-radius: 50%;
  background: #d4a028;
  color: #ffffff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  flex-shrink: 0;
}
.review-user { flex: 1; }
.review-name { font-size: 14px; font-weight: 600; color: #222222; }
.review-store { font-size: 11px; color: #888888; margin-top: 2px; }
.review-stars { display: flex; gap: 2px; }
.review-text {
  font-size: 13px;
  color: #666666;
  line-height: 1.6;
  margin-top: 10px;
}

.footer-tip {
  text-align: center;
  color: #aaaaaa;
  font-size: 12px;
  padding: 24px 0 8px;
}
</style>
