<template>
  <div class="user-container guide-page">
    <div class="section-title">
      <div class="cn">善后指南</div>
      <div class="en">AFTERCARE GUIDE</div>
    </div>

    <div class="guide-intro">
      失去爱宠令人心碎，我们整理了这份善后指南，陪您一起走过这段艰难时光。
    </div>

    <div class="step-list">
      <div v-for="(step, i) in steps" :key="i" class="step-card card">
        <div class="step-icon-wrap">
          <div class="step-icon" :style="{ background: step.bg }">
            <span class="step-emoji">{{ step.emoji }}</span>
          </div>
          <div class="step-num">{{ String(i + 1).padStart(2, '0') }}</div>
        </div>
        <div class="step-body">
          <div class="step-title">{{ step.title }}</div>
          <div class="step-desc">{{ step.desc }}</div>
        </div>
      </div>
    </div>

    <div class="guide-footer">
      <div class="gf-text">如果您需要立即帮助，请随时致电我们</div>
      <a href="tel:18537405522" class="gf-phone">185-3740-5522</a>
    </div>
  </div>
</template>

<script setup>
const steps = [
  {
    title: '保持冷静并陪伴',
    desc: '宠物刚离世时，请尽量保持冷静。花些时间静静地陪伴在它身边，这是告别的开始。如果环境允许，可以将它轻轻移至一个安静、凉爽的地方。',
    emoji: '○',
    bg: '#fff4d6'
  },
  {
    title: '联系专业机构',
    desc: '尽快联系像我们这样的专业宠物善后服务机构。我们会为您提供后续所有流程的指导，并可以安排上门接收。',
    emoji: '☎',
    bg: '#d6eaff'
  },
  {
    title: '考虑后续安排',
    desc: '思考您希望如何纪念您的爱宠。主要有两种方式：火化和土葬。火化分为单独火化和集体火化，您可以选择是否取回骨灰。',
    emoji: '☑',
    bg: '#d6f0e0'
  },
  {
    title: '进行告别仪式',
    desc: '一个简单的告别仪式可以帮助您和家人更好地处理悲伤。可以在家中进行，分享关于它的美好回忆，或者在专业的告别室进行。',
    emoji: '♡',
    bg: '#ffe0ec'
  },
  {
    title: '处理悲伤情绪',
    desc: '失去宠物是非常痛苦的。允许自己悲伤，与家人朋友倾诉，或者寻求专业的心理支持。不要独自承受这份痛苦。',
    emoji: '👤',
    bg: '#fff4d6'
  },
  {
    title: '纪念您的爱宠',
    desc: '有很多方式可以纪念它，例如制作爪印纪念品、保留一撮毛发、制作一个相册或种植一棵树。这些都能成为珍贵的念想。',
    emoji: '✓',
    bg: '#d6eaff'
  }
]
</script>

<style scoped>
.guide-page { padding-bottom: 24px; }
.guide-intro {
  padding: 0 16px 16px;
  font-size: 14px;
  color: #666666;
  line-height: 1.7;
}
.step-list { padding: 0 12px; }
.step-card {
  display: flex;
  gap: 14px;
  padding: 18px;
}
.step-icon-wrap {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  flex-shrink: 0;
}
.step-icon {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #233047;
}
.step-emoji { font-size: 22px; }
.step-num {
  font-size: 11px;
  color: #aaaaaa;
  letter-spacing: 1px;
  font-family: monospace;
}
.step-body { flex: 1; }
.step-title {
  font-size: 16px;
  font-weight: 700;
  color: #233047;
}
.step-desc {
  font-size: 14px;
  color: #666666;
  line-height: 1.8;
  margin-top: 6px;
}
.guide-footer {
  margin: 20px 12px;
  padding: 24px;
  background: #ffffff;
  border-radius: 20px;
  text-align: center;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.04);
}
.gf-text {
  font-size: 13px;
  color: #666666;
  margin-bottom: 12px;
}
.gf-phone {
  font-size: 22px;
  font-weight: 700;
  color: #d4a028;
  letter-spacing: 1px;
}
</style>
