<template>
  <div class="auth-container">
    <el-card class="auth-card">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center;">
          <div class="tabs">
            <el-button :type="isLogin ? 'primary' : 'default'" @click="isLogin = true">登录</el-button>
            <el-button :type="!isLogin ? 'primary' : 'default'" @click="isLogin = false">注册</el-button>
          </div>
          <el-link type="info" @click="$router.push('/')">返回首页</el-link>
        </div>
      </template>

      <!-- 登录表单 -->
      <el-form v-if="isLogin" :model="loginForm" label-width="80px">
        <el-form-item label="账号">
          <el-input v-model="loginForm.account" placeholder="请输入账号"></el-input>
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="loginForm.password" type="password" placeholder="请输入密码"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleLogin">登录</el-button>
        </el-form-item>
      </el-form>

      <!-- 注册表单 -->
      <el-form v-else :model="registerForm" label-width="80px">
        <el-form-item label="账号">
          <el-input v-model="registerForm.account" placeholder="请输入账号"></el-input>
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="registerForm.password" type="password" placeholder="请输入密码"></el-input>
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="registerForm.nickname" placeholder="请输入昵称"></el-input>
        </el-form-item>
        <el-form-item label="学院">
          <el-input v-model="registerForm.college" placeholder="请输入学院"></el-input>
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="registerForm.phone" placeholder="请输入手机号"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleRegister">注册</el-button>
        </el-form-item>
      </el-form>
    </el-card>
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
  justify-content: center;
  align-items: center;
  height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}
.auth-card {
  width: 450px;
  background-color: rgba(255, 255, 255, 0.95);
  border-radius: 16px;
}
.tabs {
  text-align: center;
}
</style>