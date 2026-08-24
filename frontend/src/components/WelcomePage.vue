<template>
  <div class="welcome">

    <!-- ===== 第一段：Hero ===== -->
    <section class="sec sec-hero">
      <div class="bg-deco-hero">
        <div class="deco-circle dc-1"></div>
        <div class="deco-circle dc-2"></div>
        <div class="deco-circle dc-3"></div>
      </div>

      <div class="sec-inner">
        <div class="hero-badge">
          <svg viewBox="0 0 24 24" fill="none" width="18" height="18" stroke="currentColor" stroke-width="2.5">
            <path d="M5 3l14 9-14 9V3z" fill="currentColor"/>
          </svg>
          校园互助平台
        </div>

        <h1 class="hero-title">
          <span class="ht-word ht-w1">Camp</span><span class="ht-word ht-w2">usHub</span>
        </h1>

        <p class="hero-sub">南京大学苏州校区 · 连接每一份需要与帮助</p>

        <p class="hero-desc">
          发布需求、快速接单、信用积分——让校园生活更便捷
        </p>

        <div class="hero-tags">
          <span class="h-tag">📦 二手交易</span>
          <span class="h-tag">🏃 快递代取</span>
          <span class="h-tag">📚 学习辅导</span>
          <span class="h-tag">🎯 活动组队</span>
        </div>

        <button class="cta-btn" @click="goToAuth">
          开启互助之旅
          <svg viewBox="0 0 20 20" fill="currentColor" width="18" height="18">
            <path fill-rule="evenodd" d="M7.21 14.77a.75.75 0 01.02-1.06L11.168 10 7.23 6.29a.75.75 0 111.04-1.08l4.5 4.25a.75.75 0 010 1.08l-4.5 4.25a.75.75 0 01-1.06-.02z" clip-rule="evenodd"/>
          </svg>
        </button>

        <div class="scroll-tip" @click="scrollDown">
          <span>了解更多</span>
          <svg viewBox="0 0 20 20" fill="currentColor" width="16" height="16" class="chevron">
            <path fill-rule="evenodd" d="M5.23 7.21a.75.75 0 011.06.02L10 11.168l3.71-3.938a.75.75 0 111.08 1.04l-4.25 4.5a.75.75 0 01-1.08 0l-4.25-4.5a.75.75 0 01.02-1.06z" clip-rule="evenodd"/>
          </svg>
        </div>
      </div>
    </section>

    <!-- ===== 第二段：优势 ===== -->
    <section class="sec sec-advantages" ref="advRef">
      <div class="sec-inner">
        <div class="sec-label-wrap">
          <span class="sec-label">WHY CAMPUSHUB</span>
        </div>
        <h2 class="sec-title">更安全 · 更高效 · 更温暖</h2>
        <p class="sec-sub">专为南大苏州校区师生打造的可信互助平台</p>

        <div class="cards-grid">
          <div class="adv-card" v-for="a in advantages" :key="a.title">
            <div class="ac-icon">
              <span class="ac-emoji">{{ a.emoji }}</span>
            </div>
            <h3 class="ac-title">{{ a.title }}</h3>
            <p class="ac-desc">{{ a.desc }}</p>
          </div>
        </div>

        <div class="stats-bar">
          <div class="stat-item" v-for="s in stats" :key="s.label">
            <span class="si-num">{{ s.num }}</span>
            <span class="si-label">{{ s.label }}</span>
          </div>
        </div>
      </div>
    </section>

    <!-- ===== 第三段：信息与页脚 ===== -->
    <section class="sec sec-footer">
      <div class="sec-inner">
        <div class="footer-card">
          <div class="foot-col">
            <div class="foot-icon-circle">
              <svg viewBox="0 0 24 24" fill="none" width="24" height="24" stroke="currentColor" stroke-width="2">
                <path stroke-linecap="round" stroke-linejoin="round" d="M17.657 16.657L13.414 20.9a2 2 0 01-2.828 0l-4.243-4.243a8 8 0 1111.314 0z"/>
                <circle cx="12" cy="10" r="3"/>
              </svg>
            </div>
            <h3>南京大学苏州校区</h3>
            <p>苏州市高新区太湖大道 1520 号</p>
            <span class="foot-note">立足苏州 · 服务南大</span>
          </div>

          <div class="foot-divider"></div>

          <div class="foot-col">
            <div class="foot-icon-circle">
              <svg viewBox="0 0 24 24" fill="none" width="24" height="24" stroke="currentColor" stroke-width="2">
                <path stroke-linecap="round" stroke-linejoin="round" d="M10 20l4-16m4 4l4 4-4 4M6 16l-4-4 4-4"/>
              </svg>
            </div>
            <h3>技术架构</h3>
            <div class="tech-badges">
              <span>Vue 3</span>
              <span>Element Plus</span>
              <span>Spring Boot</span>
              <span>MySQL</span>
              <span>JWT</span>
            </div>
            <span class="foot-note">前后端分离 · 高性能 · 安全可靠</span>
          </div>
        </div>

        <p class="copyright">CampusHub &copy; 2026 Nanjing University</p>
      </div>
    </section>

  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const advRef = ref(null)

const goToAuth = () => router.push('/auth')
const scrollDown = () => {
  if (advRef.value) advRef.value.scrollIntoView({ behavior: 'smooth' })
}

const advantages = [
  {
    emoji: '🛡️', title: '实名信用体系',
    desc: '每位用户拥有信用积分，完成订单积累信用。高分者更受信赖，低分行为受约束，共建安全交易环境。'
  },
  {
    emoji: '⚡', title: '高效需求对接',
    desc: '一键发布需求，系统智能分类展示。接单者快速响应，双方实时沟通，从发布到完成全程无阻。'
  },
  {
    emoji: '💬', title: '站内即时通讯',
    desc: '无需跳转第三方，平台内置私聊系统。对话自动关联订单，沟通记录可追溯，保护双方隐私。'
  },
  {
    emoji: '🎯', title: '精准校园定位',
    desc: '专为南大苏州校区定制，需求围绕真实校园场景：快递、学习、活动、二手——身边人帮你搞定。'
  },
]

const stats = [
  { num: '100%', label: '校内实名用户' },
  { num: '信用制', label: '积分安全保障' },
  { num: '即时', label: '消息实时触达' },
  { num: '全流程', label: '平台闭环管控' },
]
</script>

<style scoped>
/* ==================== 全局 ==================== */
.welcome {
  width: 100%;
  font-family: 'Inter', system-ui, -apple-system, 'Segoe UI', Roboto, sans-serif;
  color: #2d3048;
  line-height: 1.6;
  -webkit-font-smoothing: antialiased;
  background: #f8f9fc;
}

/* ==================== 段通用 ==================== */
.sec {
  position: relative;
  width: 100%;
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.sec-inner {
  position: relative;
  z-index: 2;
  width: 100%;
  max-width: 1100px;
  margin: 0 auto;
  padding: 80px 32px;
  text-align: center;
}

/* ==================== 第一段：Hero ==================== */
.sec-hero {
  background: linear-gradient(165deg, #f8f9fc 0%, #f0f2fa 30%, #eef0f8 50%, #f4f5fb 80%, #f8f9fc 100%);
}

/* 装饰圆 */
.bg-deco-hero {
  position: absolute;
  inset: 0;
  z-index: 0;
  pointer-events: none;
}
.deco-circle {
  position: absolute;
  border-radius: 50%;
}
.dc-1 {
  width: 520px; height: 520px;
  background: radial-gradient(circle, rgba(91,106,191,0.08) 0%, transparent 70%);
  top: -18%; left: -12%;
}
.dc-2 {
  width: 380px; height: 380px;
  background: radial-gradient(circle, rgba(123,79,216,0.06) 0%, transparent 70%);
  bottom: -14%; right: -8%;
}
.dc-3 {
  width: 240px; height: 240px;
  background: radial-gradient(circle, rgba(58,111,216,0.07) 0%, transparent 70%);
  top: 45%; left: 55%;
}

/* Hero badge */
.hero-badge {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  padding: 6px 18px;
  border-radius: 24px;
  font-size: 12px;
  font-weight: 700;
  color: #5b6abf;
  background: rgba(91,106,191,0.08);
  border: 1px solid rgba(91,106,191,0.15);
  margin-bottom: 28px;
  letter-spacing: 0.03em;
}

/* 标题 */
.hero-title {
  margin: 0 0 16px;
  font-size: 72px;
  font-weight: 800;
  letter-spacing: -0.04em;
  line-height: 1.1;
}
.ht-word { display: inline; }
.ht-w1 {
  color: #2d3048;
}
.ht-w2 {
  background: linear-gradient(135deg, #5b6abf 0%, #7b4fd8 100%);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
}

/* 副标题 */
.hero-sub {
  font-size: 17px;
  color: #7a7d98;
  margin: 0 0 12px;
  font-weight: 500;
}
.hero-desc {
  font-size: 15px;
  color: #999bb5;
  margin: 0 0 36px;
}

/* 标签 */
.hero-tags {
  display: flex;
  justify-content: center;
  gap: 12px;
  flex-wrap: wrap;
  margin-bottom: 44px;
}
.h-tag {
  padding: 8px 20px;
  border-radius: 24px;
  font-size: 13px;
  font-weight: 600;
  color: #5b5f80;
  background: white;
  border: 1px solid #e4e7f0;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
  transition: all 0.25s;
}
.h-tag:hover {
  border-color: #c8cdf0;
  box-shadow: 0 4px 14px rgba(0,0,0,0.06);
  transform: translateY(-1px);
}

/* CTA */
.cta-btn {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 15px 44px;
  font-size: 17px;
  font-weight: 700;
  letter-spacing: 0.03em;
  color: white;
  background: linear-gradient(135deg, #5b6abf 0%, #7b4fd8 100%);
  border: none;
  border-radius: 50px;
  cursor: pointer;
  box-shadow: 0 8px 32px rgba(91,106,191,0.3);
  transition: all 0.3s ease;
}
.cta-btn:hover {
  transform: translateY(-3px);
  box-shadow: 0 14px 40px rgba(91,106,191,0.45);
}
.cta-btn:active { transform: translateY(0); }
.cta-btn svg { transition: transform 0.3s; }
.cta-btn:hover svg { transform: translateX(3px); }

/* 滚动提示 */
.scroll-tip {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
  margin-top: 56px;
  font-size: 12px;
  color: #b0b3c8;
  cursor: pointer;
  background: none;
  border: none;
  width: 100%;
  transition: color 0.3s;
}
.scroll-tip:hover { color: #5b6abf; }
.chevron {
  animation: bounce 1.6s ease-in-out infinite;
}
@keyframes bounce {
  0%,100% { transform: translateY(0); }
  50% { transform: translateY(5px); }
}

/* ==================== 第二段：优势 ==================== */
.sec-advantages {
  background: linear-gradient(170deg, #ffffff 0%, #f9fafd 50%, #f5f6fb 100%);
  border-top: 1px solid #eef0f5;
}

.sec-label-wrap { margin-bottom: 16px; }
.sec-label {
  display: inline-block;
  padding: 5px 16px;
  border-radius: 20px;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.07em;
  color: #5b6abf;
  background: rgba(91,106,191,0.07);
  border: 1px solid rgba(91,106,191,0.14);
}

.sec-title {
  font-size: 34px;
  font-weight: 800;
  letter-spacing: -0.02em;
  color: #2d3048;
  margin: 0 0 10px;
}
.sec-sub {
  font-size: 15px;
  color: #999bb5;
  margin: 0 auto 52px;
  max-width: 440px;
}

/* 卡片 */
.cards-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 18px;
  margin-bottom: 56px;
}

.adv-card {
  background: white;
  border: 1px solid #eef0f6;
  border-radius: 20px;
  padding: 34px 22px;
  text-align: center;
  box-shadow: 0 2px 12px rgba(0,0,0,0.03);
  transition: all 0.35s ease;
}
.adv-card:hover {
  border-color: #d8dcf0;
  box-shadow: 0 8px 28px rgba(0,0,0,0.07);
  transform: translateY(-4px);
}

.ac-icon {
  width: 54px; height: 54px;
  border-radius: 14px;
  background: #f5f6fc;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 16px;
}
.ac-emoji { font-size: 26px; line-height: 1; }

.ac-title {
  font-size: 16px;
  font-weight: 700;
  color: #2d3048;
  margin: 0 0 8px;
}
.ac-desc {
  font-size: 13px;
  color: #8b8ea8;
  line-height: 1.7;
  margin: 0;
}

/* 统计 */
.stats-bar {
  display: flex;
  justify-content: center;
  gap: 56px;
  flex-wrap: wrap;
}
.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}
.si-num {
  font-size: 30px;
  font-weight: 800;
  background: linear-gradient(135deg, #5b6abf, #8b6fd8);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
}
.si-label {
  font-size: 12px;
  color: #a8abc0;
}

/* ==================== 第三段：页脚 ==================== */
.sec-footer {
  background: linear-gradient(170deg, #f5f6fb 0%, #f0f2f8 50%, #edeff5 100%);
  border-top: 1px solid #eef0f5;
  min-height: auto;
}

.footer-card {
  display: flex;
  align-items: stretch;
  background: white;
  border: 1px solid #eef0f6;
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0,0,0,0.03);
  margin-bottom: 32px;
}

.foot-col {
  flex: 1;
  padding: 40px 28px;
  text-align: center;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.foot-divider {
  width: 1px;
  background: linear-gradient(180deg, transparent 0%, #e4e7f0 30%, #e4e7f0 70%, transparent 100%);
}

.foot-icon-circle {
  width: 52px; height: 52px;
  border-radius: 50%;
  background: #f5f6fc;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 14px;
  color: #5b6abf;
}
.foot-col h3 {
  font-size: 16px;
  font-weight: 700;
  color: #2d3048;
  margin: 0 0 6px;
}
.foot-col p {
  font-size: 14px;
  color: #8b8ea8;
  margin: 0;
}
.foot-note {
  font-size: 11px;
  color: #b8bbd0;
  margin-top: 8px;
}

.tech-badges {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 7px;
  margin-bottom: 6px;
}
.tech-badges span {
  padding: 4px 12px;
  border-radius: 14px;
  font-size: 11px;
  font-weight: 600;
  color: #6b6f90;
  background: #f5f6fb;
  border: 1px solid #eef0f5;
}

.copyright {
  font-size: 12px;
  color: #b8bbd0;
  margin: 0;
}

/* ==================== 响应式 ==================== */
@media (max-width: 900px) {
  .sec-inner { padding: 60px 24px; }

  .hero-title { font-size: 46px; }
  .cards-grid { grid-template-columns: 1fr 1fr; gap: 14px; }
  .adv-card { padding: 24px 16px; }

  .footer-card { flex-direction: column; }
  .foot-divider { width: auto; height: 1px; }

  .sec-title { font-size: 26px; }
  .stats-bar { gap: 32px; }
}

@media (max-width: 520px) {
  .hero-title { font-size: 34px; }
  .cards-grid { grid-template-columns: 1fr; }
  .sec-inner { padding: 48px 16px; }
}
</style>
