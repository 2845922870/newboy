<template>
  <div class="user-container contact-page">
    <div class="section-title">
      <div class="cn">联系我们</div>
      <div class="en">CONTACT US</div>
    </div>

    <div class="hero card">
      <div class="hero-icon">🐾</div>
      <div class="hero-title">宠物殡葬 24h 服务</div>
      <div class="hero-sub">温暖陪伴，让告别不再孤单</div>
    </div>

    <div class="contact-list">
      <a href="tel:18537405522" class="contact-item card">
        <div class="c-icon phone"><el-icon :size="22"><Phone /></el-icon></div>
        <div class="c-info">
          <div class="c-label">24小时服务热线</div>
          <div class="c-value">185-3740-5522</div>
        </div>
        <el-icon class="c-arrow"><ArrowRight /></el-icon>
      </a>

      <a href="tel:4008880000" class="contact-item card">
        <div class="c-icon hotline"><el-icon :size="22"><Service /></el-icon></div>
        <div class="c-info">
          <div class="c-label">客服专线</div>
          <div class="c-value">400-888-0000</div>
        </div>
        <el-icon class="c-arrow"><ArrowRight /></el-icon>
      </a>

      <div class="contact-item card">
        <div class="c-icon address"><el-icon :size="22"><Location /></el-icon></div>
        <div class="c-info">
          <div class="c-label">服务地址</div>
          <div class="c-value">河南省郑州市 · 安桥纪念园</div>
        </div>
      </div>

      <div class="contact-item card">
        <div class="c-icon clock"><el-icon :size="22"><Clock /></el-icon></div>
        <div class="c-info">
          <div class="c-label">营业时间</div>
          <div class="c-value">全年无休 · 24小时服务</div>
        </div>
      </div>

      <a href="mailto:service@pet-funeral.com" class="contact-item card">
        <div class="c-icon mail"><el-icon :size="22"><Message /></el-icon></div>
        <div class="c-info">
          <div class="c-label">邮箱</div>
          <div class="c-value">service@pet-funeral.com</div>
        </div>
        <el-icon class="c-arrow"><ArrowRight /></el-icon>
      </a>
    </div>
  </div>
</template>

<script setup>
import { Phone, ArrowRight, Location, Clock, Message, Service } from '@element-plus/icons-vue'
</script>

<style scoped>
.contact-page { padding-bottom: 24px; }

.hero {
  margin: 0 12px 16px;
  background: linear-gradient(135deg, #233047 0%, #3a4a6b 100%);
  color: #ffffff;
  text-align: center;
  padding: 28px 18px;
}
.hero-icon { font-size: 36px; }
.hero-title {
  font-size: 18px;
  font-weight: 700;
  margin-top: 8px;
}
.hero-sub {
  font-size: 13px;
  opacity: 0.85;
  margin-top: 6px;
}

.contact-list { padding: 0 12px; }
.contact-item {
  display: flex;
  align-items: center;
  gap: 14px;
  text-decoration: none;
  color: inherit;
}
.c-icon {
  width: 44px;
  height: 44px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  color: #233047;
}
.c-icon.phone { background: #fff4d6; }
.c-icon.hotline { background: #d6eaff; }
.c-icon.address { background: #d6f0e0; }
.c-icon.clock { background: #ffe0ec; }
.c-icon.mail { background: #fff4d6; }

.c-info { flex: 1; }
.c-label {
  font-size: 12px;
  color: #888888;
}
.c-value {
  font-size: 15px;
  font-weight: 600;
  color: #222222;
  margin-top: 3px;
}
.c-arrow { color: #cccccc; flex-shrink: 0; }
</style>
