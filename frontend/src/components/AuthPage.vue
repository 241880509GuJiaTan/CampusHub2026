<template>
  <div class="auth-container">
    <div class="bg-gradient"></div>

    <div class="auth-card-wrapper">
      <!-- Branding side -->
      <div class="brand-panel">
        <div class="brand-content">
          <h2>欢迎来到</h2>
          <h1>CampusHub</h1>
          <p>南京大学苏州校区互助平台</p>
          <div class="brand-features">
            <span>发布需求</span>
            <span class="dot">·</span>
            <span>快速接单</span>
            <span class="dot">·</span>
            <span>信用积分</span>
          </div>
        </div>
        <div class="brand-circles">
          <div class="circle c1"></div>
          <div class="circle c2"></div>
          <div class="circle c3"></div>
        </div>
      </div>

      <!-- Form side -->
      <div class="form-panel">
        <div class="form-header">
          <div class="tabs">
            <button :class="['tab-btn', { active: isLogin }]" @click="isLogin = true">登录</button>
            <button :class="['tab-btn', { active: !isLogin }]" @click="isLogin = false">注册</button>
          </div>
          <el-link class="back-link" @click="$router.push('/')">
            <svg viewBox="0 0 20 20" fill="currentColor" width="16" height="16">
              <path fill-rule="evenodd" d="M17 10a.75.75 0 01-.75.75H5.612l4.158 3.96a.75.75 0 11-1.04 1.08l-5.5-5.25a.75.75 0 010-1.08l5.5-5.25a.75.75 0 111.04 1.08L5.612 9.25H16.25A.75.75 0 0117 10z" clip-rule="evenodd"/>
            </svg>
            返回首页
          </el-link>
        </div>

        <!-- Login form -->
        <div v-if="isLogin" class="form-body">
          <div class="form-icon">
            <svg viewBox="0 0 24 24" fill="none" width="40" height="40">
              <circle cx="12" cy="8" r="4" stroke="currentColor" stroke-width="2"/>
              <path d="M4 20c0-4.418 3.582-8 8-8s8 3.582 8 8" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
            </svg>
          </div>
          <el-form :model="loginForm">
            <el-form-item>
              <el-input v-model="loginForm.account" placeholder="请输入账号" size="large" :prefix-icon="UserIcon">
                <template #prefix>
                  <svg viewBox="0 0 20 20" fill="currentColor" width="18" height="18">
                    <path d="M10 8a3 3 0 100-6 3 3 0 000 6zM3.465 14.493a1.23 1.23 0 00.41 1.412A9.957 9.957 0 0010 18c2.31 0 4.438-.784 6.131-2.1.43-.333.604-.903.408-1.41a7.002 7.002 0 00-13.074.003z"/>
                  </svg>
                </template>
              </el-input>
            </el-form-item>
            <el-form-item>
              <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" size="large" show-password>
                <template #prefix>
                  <svg viewBox="0 0 20 20" fill="currentColor" width="18" height="18">
                    <path fill-rule="evenodd" d="M10 1a4.5 4.5 0 00-4.5 4.5V9H5a2 2 0 00-2 2v6a2 2 0 002 2h10a2 2 0 002-2v-6a2 2 0 00-2-2h-.5V5.5A4.5 4.5 0 0010 1zm3 8V5.5a3 3 0 10-6 0V9h6z" clip-rule="evenodd"/>
                  </svg>
                </template>
              </el-input>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" size="large" class="submit-btn" @click="handleLogin">
                登 录
              </el-button>
            </el-form-item>
          </el-form>
        </div>

        <!-- Register form -->
        <div v-else class="form-body">
          <div class="form-icon">
            <svg viewBox="0 0 24 24" fill="none" width="40" height="40">
              <circle cx="12" cy="8" r="4" stroke="currentColor" stroke-width="2"/>
              <path d="M4 20c0-4.418 3.582-8 8-8s8 3.582 8 8" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
              <line x1="12" y1="2" x2="12" y2="5" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
            </svg>
          </div>
          <el-form :model="registerForm">
            <el-form-item>
              <el-input v-model="registerForm.account" placeholder="请输入账号" size="large" />
            </el-form-item>
            <el-form-item>
              <el-input v-model="registerForm.password" type="password" placeholder="请输入密码" size="large" show-password />
            </el-form-item>
            <el-form-item>
              <el-input v-model="registerForm.nickname" placeholder="请输入昵称" size="large" />
            </el-form-item>
            <el-form-item>
              <el-input v-model="registerForm.college" placeholder="请输入学院" size="large" />
            </el-form-item>
            <el-form-item>
              <el-input v-model="registerForm.phone" placeholder="请输入手机号" size="large" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" size="large" class="submit-btn" @click="handleRegister">
                注 册
              </el-button>
            </el-form-item>
          </el-form>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { register, login } from '../api/user'
import { useUserStore } from '../stores/user'

const router = useRouter()
const isLogin = ref(true)
const loginForm = ref({ account: '', password: '' })
const registerForm = ref({ account: '', password: '', nickname: '', college: '', phone: '' })
const userStore = useUserStore()

const handleLogin = async () => {
  try {
    const res = await login(loginForm.value)
    const { userId, nickname } = res.data
    userStore.setUser({ id: userId, nickname })
    ElMessage.success('登录成功')
    router.push('/requirements')
  } catch (err) {
    ElMessage.error(err.response?.data?.error || '登录失败')
  }
}

const handleRegister = async () => {
  try {
    await register(registerForm.value)
    ElMessage.success('注册成功，请登录')
    isLogin.value = true
    loginForm.value.account = registerForm.value.account
  } catch (err) {
    ElMessage.error(err.response?.data?.error || '注册失败')
  }
}
</script>

<style scoped>
.auth-container {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  position: relative;
  overflow: hidden;
}

.bg-gradient {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, #f0f2f8 0%, #e8ecf8 30%, #dfe4f5 60%, #f0f2f8 100%);
  z-index: 0;
}

/* Card wrapper: two-panel layout */
.auth-card-wrapper {
  position: relative;
  z-index: 1;
  display: flex;
  width: 900px;
  max-width: 95vw;
  min-height: 560px;
  background: white;
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 20px 60px rgba(30, 33, 48, 0.12), 0 0 0 1px rgba(0, 0, 0, 0.04);
}

/* Left brand panel */
.brand-panel {
  flex: 0 0 40%;
  background: linear-gradient(160deg, #2d3a8c 0%, #4a5cc4 40%, #5b6abf 70%, #7b8ae0 100%);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}
.brand-content {
  text-align: center;
  padding: 40px 32px;
  position: relative;
  z-index: 1;
}
.brand-content h2 {
  font-size: 18px;
  font-weight: 500;
  opacity: 0.85;
  margin: 0 0 4px;
  color: white;
}
.brand-content h1 {
  font-size: 36px;
  font-weight: 800;
  margin: 0 0 8px;
  color: white;
  letter-spacing: -0.02em;
}
.brand-content > p {
  font-size: 14px;
  opacity: 0.75;
  margin: 0 0 24px;
}
.brand-features {
  font-size: 13px;
  opacity: 0.7;
  display: flex;
  justify-content: center;
  gap: 6px;
  flex-wrap: wrap;
}
.dot { opacity: 0.5; }

/* Decorative circles */
.brand-circles .circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.08);
}
.c1 { width: 200px; height: 200px; top: -60px; right: -60px; }
.c2 { width: 140px; height: 140px; bottom: -40px; left: -40px; }
.c3 { width: 80px; height: 80px; top: 50%; right: 20px; }

/* Right form panel */
.form-panel {
  flex: 1;
  padding: 40px 36px;
  display: flex;
  flex-direction: column;
}

.form-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32px;
}

.tabs {
  display: flex;
  background: #f0f2f8;
  border-radius: 10px;
  padding: 3px;
  gap: 2px;
}
.tab-btn {
  border: none;
  background: transparent;
  padding: 8px 20px;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 600;
  color: var(--text-muted);
  cursor: pointer;
  transition: all 0.2s ease;
}
.tab-btn.active {
  background: white;
  color: var(--primary);
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.back-link {
  font-size: 13px !important;
  color: var(--text-muted) !important;
  display: flex !important;
  align-items: center;
  gap: 4px;
  transition: color 0.2s !important;
}
.back-link:hover { color: var(--primary) !important; }

.form-body {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.form-icon {
  margin: 0 auto 20px;
  color: var(--primary);
  opacity: 0.7;
}

.submit-btn {
  width: 100%;
  height: 46px !important;
  font-size: 16px !important;
  letter-spacing: 0.08em;
  border-radius: 10px !important;
}

@media (max-width: 768px) {
  .auth-card-wrapper { flex-direction: column; width: 95vw; min-height: auto; }
  .brand-panel { flex: none; padding: 32px 24px; }
  .brand-content h1 { font-size: 28px; }
  .brand-features { display: none; }
  .brand-circles { display: none; }
  .form-panel { padding: 28px 20px; }
}
</style>
