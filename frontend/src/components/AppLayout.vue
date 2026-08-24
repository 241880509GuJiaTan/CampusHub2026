<template>
  <div class="layout">
    <!-- Navigation -->
    <header class="nav-bar">
      <div class="nav-inner">
        <div class="logo" @click="$router.push('/requirements')">
          <svg viewBox="0 0 36 36" fill="none" class="logo-icon-svg">
            <rect x="3" y="6" width="30" height="24" rx="4" fill="white" opacity="0.95"/>
            <path d="M10 15h16M10 20h13M10 25h10" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"/>
          </svg>
          <span class="logo-text">CampusHub</span>
        </div>

        <nav class="nav-links">
          <router-link to="/requirements" class="nav-item" active-class="active">
            <svg viewBox="0 0 20 20" fill="currentColor" width="18" height="18">
              <path d="M7 3a1 1 0 000 2h6a1 1 0 100-2H7zM4 7a1 1 0 011-1h10a1 1 0 110 2H5a1 1 0 01-1-1zM2 11a2 2 0 012-2h12a2 2 0 012 2v4a2 2 0 01-2 2H4a2 2 0 01-2-2v-4z"/>
            </svg>
            需求大厅
          </router-link>
          <router-link to="/my-orders" class="nav-item" active-class="active">
            <svg viewBox="0 0 20 20" fill="currentColor" width="18" height="18">
              <path fill-rule="evenodd" d="M4 4a2 2 0 012-2h4.586A2 2 0 0112 2.586L15.414 6A2 2 0 0116 7.414V16a2 2 0 01-2 2H6a2 2 0 01-2-2V4zm2 6a1 1 0 011-1h6a1 1 0 110 2H7a1 1 0 01-1-1zm1 3a1 1 0 100 2h6a1 1 0 100-2H7z" clip-rule="evenodd"/>
            </svg>
            我的订单
          </router-link>
          <router-link to="/publish" class="nav-item publish-nav" active-class="active">
            <svg viewBox="0 0 20 20" fill="currentColor" width="18" height="18">
              <path fill-rule="evenodd" d="M10 3a1 1 0 011 1v5h5a1 1 0 110 2h-5v5a1 1 0 11-2 0v-5H4a1 1 0 110-2h5V4a1 1 0 011-1z" clip-rule="evenodd"/>
            </svg>
            发布新单
          </router-link>
          <router-link to="/profile" class="nav-item" active-class="active">
            <svg viewBox="0 0 20 20" fill="currentColor" width="18" height="18">
              <path fill-rule="evenodd" d="M10 9a3 3 0 100-6 3 3 0 000 6zm-7 9a7 7 0 1114 0H3z" clip-rule="evenodd"/>
            </svg>
            个人资料
          </router-link>
          <router-link to="/messages" class="nav-item" active-class="active">
            <svg viewBox="0 0 20 20" fill="currentColor" width="18" height="18">
              <path fill-rule="evenodd" d="M18 10c0 3.866-3.582 7-8 7a8.841 8.841 0 01-4.083-.98L2 17l1.338-3.123C2.493 12.767 2 11.434 2 10c0-3.866 3.582-7 8-7s8 3.134 8 7zM7 9H5v2h2V9zm4 0H9v2h2V9zm2 0h2v2h-2V9z" clip-rule="evenodd"/>
            </svg>
            消息通知
            <span v-if="unreadCount > 0" class="badge">{{ unreadCount > 99 ? '99+' : unreadCount }}</span>
          </router-link>
          <button class="nav-item logout-btn" @click="logout">
            <svg viewBox="0 0 20 20" fill="currentColor" width="18" height="18">
              <path fill-rule="evenodd" d="M3 3a1 1 0 00-1 1v12a1 1 0 102 0V4a1 1 0 00-1-1zm10.293 9.293a1 1 0 001.414 1.414l3-3a1 1 0 000-1.414l-3-3a1 1 0 10-1.414 1.414L14.586 9H7a1 1 0 100 2h7.586l-1.293 1.293z" clip-rule="evenodd"/>
            </svg>
            退出
          </button>
        </nav>
      </div>
    </header>

    <!-- Page content -->
    <main class="content">
      <router-view v-slot="{ Component }">
        <transition name="page" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'
import { getUnreadCount } from '../api/message'

const router = useRouter()
const userStore = useUserStore()
const unreadCount = ref(0)

const loadUnreadCount = async () => {
  if (!userStore.userId) return
  try {
    const res = await getUnreadCount(userStore.userId)
    unreadCount.value = res.data
  } catch { /* ignore */ }
}

const logout = () => {
  userStore.clearUser()
  ElMessage.success('已退出登录')
  router.push('/')
}

const handleMessageRead = () => loadUnreadCount()

onMounted(() => {
  loadUnreadCount()
  window.addEventListener('message-read', handleMessageRead)
  const interval = setInterval(loadUnreadCount, 5000)
  onBeforeUnmount(() => {
    window.removeEventListener('message-read', handleMessageRead)
    clearInterval(interval)
  })
})
</script>

<style scoped>
/* Import Inter font */
@import url('https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700;800&display=swap');

.layout {
  min-height: 100vh;
  background: var(--bg-page);
}

/* === Navigation Bar === */
.nav-bar {
  position: sticky;
  top: 0;
  z-index: 100;
  background: rgba(255, 255, 255, 0.82);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border-bottom: 1px solid rgba(0, 0, 0, 0.06);
  box-shadow: 0 1px 8px rgba(0, 0, 0, 0.04);
}

.nav-inner {
  max-width: 1280px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  height: 60px;
}

/* Logo */
.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: var(--primary);
  transition: opacity 0.2s;
}
.logo:hover { opacity: 0.8; }
.logo-icon-svg {
  width: 30px; height: 30px;
}
.logo-text {
  font-size: 20px;
  font-weight: 800;
  letter-spacing: -0.02em;
  color: var(--text-primary);
}

/* Nav links */
.nav-links {
  display: flex;
  align-items: center;
  gap: 4px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 14px;
  border-radius: 10px;
  font-size: 14px;
  font-weight: 600;
  color: var(--text-secondary);
  text-decoration: none;
  border: none;
  background: transparent;
  cursor: pointer;
  transition: all 0.2s ease;
  position: relative;
  white-space: nowrap;
}
.nav-item:hover {
  color: var(--primary);
  background: var(--primary-bg);
}
.nav-item.active {
  color: var(--primary);
  background: var(--primary-bg);
}

/* Publish button special style */
.publish-nav {
  color: var(--primary) !important;
  border: 1.5px solid var(--primary-border);
}
.publish-nav:hover {
  background: var(--primary-bg) !important;
  border-color: var(--primary);
}
.publish-nav.active {
  background: var(--primary-bg) !important;
  border-color: var(--primary);
}

/* Logout button */
.logout-btn {
  color: var(--text-muted) !important;
  margin-left: 8px;
  padding-left: 12px;
  border-left: 1px solid var(--border-light);
  border-radius: 0 10px 10px 0;
}
.logout-btn:hover {
  color: var(--danger) !important;
  background: rgba(232, 93, 93, 0.08) !important;
}

/* Badge */
.badge {
  position: absolute;
  top: 2px;
  right: 2px;
  background: linear-gradient(135deg, #e85d5d, #f07070);
  color: white;
  font-size: 10px;
  font-weight: 700;
  min-width: 18px;
  height: 18px;
  line-height: 18px;
  text-align: center;
  border-radius: 9px;
  padding: 0 5px;
  box-shadow: 0 2px 6px rgba(232, 93, 93, 0.4);
}

/* === Content === */
.content {
  max-width: 1280px;
  margin: 0 auto;
  padding: 24px;
}

/* === Page transitions === */
.page-enter-active,
.page-leave-active {
  transition: opacity 0.2s ease, transform 0.2s ease;
}
.page-enter-from {
  opacity: 0;
  transform: translateY(6px);
}
.page-leave-to {
  opacity: 0;
  transform: translateY(-6px);
}

@media (max-width: 900px) {
  .nav-inner {
    flex-direction: column;
    height: auto;
    padding: 12px 16px;
    gap: 12px;
  }
  .nav-links {
    flex-wrap: wrap;
    justify-content: center;
  }
  .nav-item { font-size: 13px; padding: 6px 10px; }
  .logout-btn { border-left: none; margin-left: 0; padding-left: 10px; }
  .content { padding: 16px; }
}
</style>
