<template>
  <div class="profile-container">
    <el-card>
      <template #header>
        <span style="font-size: 18px; font-weight: bold;">个人资料</span>
      </template>
      <el-form :model="userInfo" label-width="80px">
        <el-form-item label="账号">
          <el-input v-model="userInfo.account" disabled></el-input>
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="userInfo.nickname"></el-input>
        </el-form-item>
        <el-form-item label="学院">
          <el-input v-model="userInfo.college"></el-input>
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="userInfo.phone"></el-input>
        </el-form-item>
        <el-form-item label="信用分">
          <el-input v-model="userInfo.creditScore" disabled>
            <template #append>
              <el-tag :type="getCreditTagType(userInfo.creditScore)" size="small">
                {{ getCreditLevel(userInfo.creditScore) }}
              </el-tag>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="updateProfile">保存修改</el-button>
          <el-button @click="logout">退出登录</el-button>
        </el-form-item>
      </el-form>
    </el-card>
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
const getCreditTagType = (score) => {
  if (score >= 160) return 'success'
  if (score >= 120) return 'primary'
  if (score >= 80) return 'warning'
  return 'danger'
}

onMounted(async () => {
  if (!userStore.userId) {
    router.push('/')
    return
  }
  try {
    const res = await getUser(userStore.userId)
    userInfo.value = res.data
  } catch {
    ElMessage.error('获取用户信息失败')
  }
})

const updateProfile = async () => {
  try {
    const { nickname, avatar, college, phone } = userInfo.value
    await updateUser(userStore.userId, { nickname, avatar, college, phone })
    ElMessage.success('更新成功')
  } catch {
    ElMessage.error('更新失败')
  }
}

const logout = () => {
  userStore.clearUser()
  router.push('/')
}
</script>

<style scoped>
.profile-container {
  max-width: 600px;
  margin: 50px auto;
}
</style>