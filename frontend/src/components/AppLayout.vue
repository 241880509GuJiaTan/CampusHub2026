<template>
  <div class="layout">
    <el-menu mode="horizontal" router class="nav-menu" :default-active="activeMenu">
      <div class="logo">CampusHub</div>
      <div class="nav-links">
        <el-menu-item index="/requirements">需求大厅</el-menu-item>
        <el-menu-item index="/my-orders">我的订单</el-menu-item>
        <el-menu-item index="/publish">发布新单</el-menu-item>
        <el-menu-item index="/profile">个人资料</el-menu-item>
        <el-menu-item index="/messages">
          <el-badge :value="unreadCount" :hidden="unreadCount === 0">
            消息通知
          </el-badge>
        </el-menu-item>
        <el-menu-item @click="logout" class="logout-btn">退出登录</el-menu-item>
      </div>
    </el-menu>
    <div class="content">
      <router-view />
    </div>
  </div>
</template>

<script setup>
import { computed, ref, onMounted, onBeforeUnmount } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'
import { getUnreadCount } from '../api/message'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const unreadCount = ref(0)

const activeMenu = computed(() => route.path)

const loadUnreadCount = async () => {
  if (!userStore.userId) return
  try {
    const res = await getUnreadCount(userStore.userId)
    unreadCount.value = res.data
  } catch (err) {
  // 忽略错误，不影响主流程
  console.error('获取未读消息数失败', err);
}
}

const logout = () => {
  userStore.clearUser()
  ElMessage.success('已退出登录')
  router.push('/')
}

const handleMessageRead = () => {
  loadUnreadCount()
}

onMounted(() => {
  loadUnreadCount()
  window.addEventListener('message-read', handleMessageRead)
  // 可选轮询作为后备
  const interval = setInterval(() => {
    loadUnreadCount()
  }, 5000)
  
  onBeforeUnmount(() => {
    window.removeEventListener('message-read', handleMessageRead)
    clearInterval(interval)
  })
})
</script>

<style scoped>
/* 样式不变 */
.layout {
  min-height: 100vh;
  background-color: #f5f7fa;
}
.nav-menu {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 30px;
  background-color: #fff;
  border-bottom: 1px solid #e6e6e6;
}
.logo {
  font-size: 20px;
  font-weight: bold;
  color: #409eff;
}
.nav-links {
  display: flex;
  align-items: center;
}
.logout-btn {
  color: #f56c6c;
  margin-left: 20px;
}
.content {
  padding: 20px;
}
</style>