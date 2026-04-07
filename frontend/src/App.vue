<template>
  <div class="container">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>CampusHub 后端连接测试</span>
        </div>
      </template>
      <el-button type="primary" @click="checkBackend">检查后端状态</el-button>
      <el-divider />
      <div v-if="message" class="message">
        <el-alert :title="message" :type="messageType" show-icon />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'

const message = ref('')
const messageType = ref('info')

const checkBackend = async () => {
  try {
    // 注意：这里使用 /api 前缀，Vite 代理会转发到后端 8080 端口
    const response = await fetch('/api/health')
    const data = await response.json()
    message.value = `后端响应: ${JSON.stringify(data)}`
    messageType.value = 'success'
  } catch (error) {
    message.value = `连接失败: ${error.message}。请确保后端已启动（端口8080）`
    messageType.value = 'error'
  }
}
</script>

<style scoped>
.container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
}
.box-card {
  width: 500px;
}
.card-header {
  font-weight: bold;
  font-size: 18px;
}
.message {
  margin-top: 20px;
}
</style>
