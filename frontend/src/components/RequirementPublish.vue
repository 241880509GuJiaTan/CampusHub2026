<template>
  <div class="publish-container">
    <el-card class="publish-card">
      <template #header>
        <span style="font-size: 20px; font-weight: bold;">发布新需求</span>
      </template>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入标题（最多100字）" maxlength="100" show-word-limit></el-input>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input type="textarea" v-model="form.description" rows="4" placeholder="请详细描述需求"></el-input>
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="form.category" placeholder="请选择分类">
            <el-option label="快递代取" value="快递代取"></el-option>
            <el-option label="学习辅导" value="学习辅导"></el-option>
            <el-option label="二手交易" value="二手交易"></el-option>
            <el-option label="活动组队" value="活动组队"></el-option>
            <el-option label="其他" value="其他"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="地点" prop="location">
          <el-input v-model="form.location" placeholder="例如：菜鸟驿站、图书馆"></el-input>
        </el-form-item>
        <el-form-item label="期望完成时间" prop="expectedTime">
          <el-date-picker
            v-model="form.expectedTime"
            type="datetime"
            placeholder="选择日期时间"
            value-format="YYYY-MM-DDTHH:mm:ss">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="报酬/条件" prop="reward">
          <el-input v-model="form.reward" placeholder="例如：5元、一杯奶茶"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="submitPublish" :loading="loading">立即发布</el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { publishRequirement } from '../api/requirement'
import { useUserStore } from '../stores/user'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref(null)

const form = reactive({
  title: '',
  description: '',
  category: '',
  location: '',
  expectedTime: '',
  reward: ''
})

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  description: [{ required: true, message: '请输入描述', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }]
}

const loading = ref(false)

const submitPublish = async () => {
  if (!userStore.userId) {
    ElMessage.error('请先登录')
    router.push('/')
    return
  }
  await formRef.value.validate()
  loading.value = true
  try {
    const data = { ...form }
    // 如果期望时间为空，后端可能期望 null，但传空字符串也可以，后端会解析为 null
    if (!data.expectedTime) data.expectedTime = null
    const res = await publishRequirement(data, userStore.userId)
    ElMessage.success(`发布成功，需求ID: ${res.data.id}`)
    router.push('/requirements')
  } catch (err) {
    ElMessage.error(err.response?.data?.message || '发布失败')
  } finally {
    loading.value = false
  }
}

const resetForm = () => {
  formRef.value.resetFields()
}
</script>

<style scoped>
.publish-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background-color: #f5f7fa;
  padding: 20px;
}
.publish-card {
  width: 800px;
  max-width: 100%;
}
</style>