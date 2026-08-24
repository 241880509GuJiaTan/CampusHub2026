<template>
  <div class="profile-container">
    <!-- Page header -->
    <div class="page-header">
      <h2>个人资料</h2>
      <p class="page-desc">管理你的账户信息和信用积分</p>
    </div>

    <div class="profile-layout">
      <!-- Left: credit card -->
      <div class="credit-card">
        <div class="credit-card-inner">
          <div class="credit-header">
            <span class="credit-label">信用积分</span>
            <el-popover placement="bottom" :width="280" trigger="click">
              <template #reference>
                <span class="info-icon">?</span>
              </template>
              <div class="credit-rules-pop">
                <p><strong>积分规则</strong></p>
                <ul>
                  <li>基础信用分：<strong>100 分</strong></li>
                  <li>完成订单：5星 +5 / 4星 +3 / 3星 +1 / 2星 0 / 1星 -5</li>
                  <li>主动取消订单：<strong>-10 分</strong></li>
                  <li>信用分范围：0 ~ 200 分</li>
                </ul>
                <p class="credit-levels">
                  <span class="cl-tag cl-excellent">≥160 优秀</span>
                  <span class="cl-tag cl-good">120-159 良好</span>
                  <span class="cl-tag cl-normal">80-119 一般</span>
                  <span class="cl-tag cl-low">&lt;80 待提升</span>
                </p>
              </div>
            </el-popover>
          </div>

          <div class="credit-score-wrap">
            <div class="credit-ring">
              <svg viewBox="0 0 120 120" class="ring-svg">
                <circle cx="60" cy="60" r="52" fill="none" stroke="rgba(255,255,255,0.2)" stroke-width="8"/>
                <circle cx="60" cy="60" r="52" fill="none" stroke="white"
                  stroke-width="8" stroke-linecap="round"
                  :stroke-dasharray="`${(userInfo.creditScore || 0) / 200 * 327} 327`"
                  style="transition: stroke-dasharray 1s ease; transform: rotate(-90deg); transform-origin: center;"/>
              </svg>
              <div class="credit-score-text">
                <span class="score-num">{{ userInfo.creditScore || 0 }}</span>
                <span class="score-total">/ 200</span>
              </div>
            </div>
            <div class="credit-level-badge" :class="'level-' + getCreditLevelKey(userInfo.creditScore)">
              {{ getCreditLevel(userInfo.creditScore) }}
            </div>
          </div>
        </div>
      </div>

      <!-- Right: profile form -->
      <el-card class="profile-form-card">
        <template #header>
          <span class="card-title">账户信息</span>
        </template>
        <el-form :model="userInfo" label-position="top">
          <div class="form-row">
            <el-form-item label="账号">
              <el-input v-model="userInfo.account" disabled size="large" />
            </el-form-item>
            <el-form-item label="昵称">
              <el-input v-model="userInfo.nickname" size="large" placeholder="设置你的昵称" />
            </el-form-item>
          </div>
          <div class="form-row">
            <el-form-item label="学院">
              <el-input v-model="userInfo.college" size="large" placeholder="例如：智能科学与技术学院" />
            </el-form-item>
            <el-form-item label="手机号">
              <el-input v-model="userInfo.phone" size="large" placeholder="输入手机号" />
            </el-form-item>
          </div>
          <div class="form-actions">
            <el-button type="primary" size="large" @click="updateProfile">保存修改</el-button>
            <el-button size="large" @click="logout" class="logout-btn-plain">退出登录</el-button>
          </div>
        </el-form>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getUser, updateUser } from '../api/user'
import { useUserStore } from '../stores/user'

const router = useRouter()
const userStore = useUserStore()
const userInfo = ref({})

const getCreditLevel = (score) => {
  if (score >= 160) return '优秀'
  if (score >= 120) return '良好'
  if (score >= 80) return '一般'
  return '待提升'
}
const getCreditLevelKey = (score) => {
  if (score >= 160) return 'excellent'
  if (score >= 120) return 'good'
  if (score >= 80) return 'normal'
  return 'low'
}

onMounted(async () => {
  if (!userStore.userId) { router.push('/'); return }
  try {
    const res = await getUser(userStore.userId)
    userInfo.value = res.data
  } catch { ElMessage.error('获取用户信息失败') }
})

const updateProfile = async () => {
  try {
    const { nickname, avatar, college, phone } = userInfo.value
    await updateUser(userStore.userId, { nickname, avatar, college, phone })
    ElMessage.success('更新成功')
  } catch { ElMessage.error('更新失败') }
}

const logout = () => {
  userStore.clearUser()
  router.push('/')
}
</script>

<style scoped>
.profile-container { max-width: 900px; margin: 0 auto; }

.page-header { margin-bottom: 28px; }
.page-header h2 { font-size: 26px; font-weight: 800; margin: 0; letter-spacing: -0.02em; }
.page-desc { color: var(--text-muted); margin: 4px 0 0; font-size: 14px; }

.profile-layout { display: flex; gap: 24px; align-items: flex-start; }

/* Credit card */
.credit-card {
  flex: 0 0 300px;
  background: linear-gradient(145deg, #2d3a8c 0%, #4a5cc4 40%, #5b6abf 70%, #7b8ae0 100%);
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 12px 32px rgba(45, 58, 140, 0.3);
  position: sticky; top: 88px;
}
.credit-card-inner { padding: 28px 24px; color: white; }

.credit-header {
  display: flex; justify-content: space-between; align-items: center;
  margin-bottom: 20px;
}
.credit-label { font-size: 13px; font-weight: 600; opacity: 0.8; letter-spacing: 0.04em; text-transform: uppercase; }
.info-icon {
  width: 22px; height: 22px; border-radius: 50%;
  background: rgba(255,255,255,0.2); display: flex; align-items: center; justify-content: center;
  font-size: 12px; font-weight: 700; cursor: pointer; transition: background 0.2s;
}
.info-icon:hover { background: rgba(255,255,255,0.35); }

.credit-score-wrap { text-align: center; }
.credit-ring { position: relative; width: 140px; height: 140px; margin: 0 auto 16px; }
.ring-svg { width: 100%; height: 100%; }
.credit-score-text {
  position: absolute; inset: 0; display: flex; flex-direction: column;
  align-items: center; justify-content: center;
}
.score-num { font-size: 36px; font-weight: 800; line-height: 1; }
.score-total { font-size: 13px; opacity: 0.7; margin-top: 2px; }

.credit-level-badge {
  display: inline-block; padding: 6px 18px; border-radius: 20px;
  font-size: 13px; font-weight: 700; letter-spacing: 0.02em;
  backdrop-filter: blur(8px);
}
.level-excellent { background: rgba(255,255,255,0.25); }
.level-good { background: rgba(255,255,255,0.2); }
.level-normal { background: rgba(255,255,255,0.15); }
.level-low { background: rgba(255,255,255,0.15); }

/* Credit rules popover */
.credit-rules-pop ul { padding-left: 18px; margin: 8px 0; }
.credit-rules-pop li { font-size: 13px; margin-bottom: 4px; color: var(--text-secondary); }
.credit-levels { display: flex; flex-wrap: wrap; gap: 6px; margin-top: 10px; }
.cl-tag { font-size: 11px; font-weight: 700; padding: 3px 8px; border-radius: 4px; }
.cl-excellent { background: rgba(76,175,125,0.15); color: #3d9a66; }
.cl-good { background: rgba(91,106,191,0.15); color: var(--primary); }
.cl-normal { background: rgba(230,162,60,0.15); color: #c88a2a; }
.cl-low { background: rgba(232,93,93,0.15); color: #d04040; }

/* Profile form */
.profile-form-card { flex: 1; }
.card-title { font-size: 16px; font-weight: 700; }

.form-row { display: grid; grid-template-columns: 1fr 1fr; gap: 0 20px; }

.form-actions {
  display: flex; gap: 12px; margin-top: 24px; padding-top: 20px;
  border-top: 1px solid var(--border-light);
}
.logout-btn-plain { color: var(--text-muted); }

@media (max-width: 768px) {
  .profile-layout { flex-direction: column; }
  .credit-card { flex: none; width: 100%; position: static; }
  .form-row { grid-template-columns: 1fr; }
}
</style>
