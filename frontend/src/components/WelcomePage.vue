<template>
  <div class="welcome-container">
    <div class="hero">
      <h1 class="title">CampusHub</h1>
      <p class="subtitle">南京大学苏州校区互助平台</p>
      <div class="features">
        <div class="feature-card">
          <el-icon><ShoppingCart /></el-icon>
          <span>二手交易</span>
        </div>
        <div class="feature-card">
          <el-icon><Van /></el-icon>
          <span>快速代取</span>
        </div>
        <div class="feature-card">
          <el-icon><HelpFilled /></el-icon>
          <span>互帮互助</span>
        </div>
        <div class="feature-card">
          <el-icon><Goods /></el-icon>
          <span>闲置流转</span>
        </div>
      </div>
      <el-button type="primary" size="large" class="start-btn" @click="goToAuth">
        开启校园互助之旅
      </el-button>
      <div class="campus-address">
        太湖大道1520号
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { ShoppingCart, Van, HelpFilled, Goods } from '@element-plus/icons-vue'

const router = useRouter()
const goToAuth = () => {
  router.push('/auth')
}
</script>

<style scoped>
.welcome-container {
  height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  text-align: center;
}
.hero {
  max-width: 800px;
  padding: 20px;
}
.title {
  font-size: 64px;
  margin-bottom: 16px;
  letter-spacing: 2px;
  font-weight: bold;
}
.subtitle {
  font-size: 24px;
  margin-bottom: 48px;
  opacity: 0.9;
}
.features {
  display: flex;
  justify-content: center;
  gap: 40px;
  margin-bottom: 60px;
  flex-wrap: wrap;
}
.feature-card {
  background: rgba(255,255,255,0.2);
  backdrop-filter: blur(4px);
  border-radius: 20px;
  padding: 16px 24px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  min-width: 100px;
  font-size: 18px;
}
.feature-card .el-icon {
  font-size: 32px;
}
.start-btn {
  font-size: 20px;
  padding: 14px 48px;
  margin-bottom: 60px;
  background-color: white;
  color: #667eea;
  border: none;
}
.start-btn:hover {
  transform: scale(1.05);
  background-color: #f0f0f0;
}
.campus-places {
  display: flex;
  justify-content: center;
  gap: 30px;
  font-size: 18px;
  opacity: 0.8;
}
.campus-places span {
  cursor: default;
}
@media (max-width: 600px) {
  .title { font-size: 40px; }
  .subtitle { font-size: 18px; }
  .features { gap: 20px; }
  .feature-card { padding: 12px 16px; min-width: 70px; font-size: 14px; }
  .start-btn { font-size: 16px; padding: 10px 30px; }
  .campus-places { font-size: 14px; gap: 20px; }
}
</style>