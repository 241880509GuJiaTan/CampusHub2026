<template>
  <div class="publish-container">
    <div class="page-header">
      <h2>发布新需求</h2>
      <p class="page-desc">填写需求信息，让校园伙伴来帮你</p>
    </div>

    <el-card class="publish-card">
      <template #header>
        <div class="card-header-content">
          <svg viewBox="0 0 20 20" fill="currentColor" width="20" height="20"><path fill-rule="evenodd" d="M10 3a1 1 0 011 1v5h5a1 1 0 110 2h-5v5a1 1 0 11-2 0v-5H4a1 1 0 110-2h5V4a1 1 0 011-1z" clip-rule="evenodd"/></svg>
          <span>需求信息</span>
        </div>
      </template>
      <el-form :model="form" :rules="rules" ref="formRef" label-position="top" class="publish-form">
        <div class="form-row-2col">
          <el-form-item label="标题" prop="title">
            <el-input v-model="form.title" placeholder="简单描述你的需求（最多100字）" maxlength="100" show-word-limit size="large" />
          </el-form-item>
          <el-form-item label="分类" prop="category">
            <el-select v-model="form.category" placeholder="选择分类" size="large" style="width: 100%">
              <el-option label="📦  快递代取" value="快递代取" />
              <el-option label="📚  学习辅导" value="学习辅导" />
              <el-option label="🔄  二手交易" value="二手交易" />
              <el-option label="🎯  活动组队" value="活动组队" />
              <el-option label="📋  其他" value="其他" />
            </el-select>
          </el-form-item>
        </div>

        <el-form-item label="详细描述" prop="description">
          <el-input type="textarea" v-model="form.description" rows="4" placeholder="请详细描述你的需求，方便他人了解..." size="large" />
        </el-form-item>

        <div class="form-row-3col">
          <el-form-item label="地点" prop="location">
            <el-input v-model="form.location" placeholder="例如：菜鸟驿站" size="large">
              <template #prefix>
                <svg viewBox="0 0 20 20" fill="currentColor" width="16" height="16"><path fill-rule="evenodd" d="M5.05 4.05a7 7 0 119.9 9.9L10 18.9l-4.95-4.95a7 7 0 010-9.9zM10 11a2 2 0 100-4 2 2 0 000 4z" clip-rule="evenodd"/></svg>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item label="期望完成时间" prop="expectedTime">
            <el-date-picker
              v-model="form.expectedTime" type="datetime" placeholder="选择时间"
              value-format="YYYY-MM-DDTHH:mm:ss" size="large" style="width: 100%"
            />
          </el-form-item>
          <el-form-item label="报酬" prop="reward">
            <el-input v-model="form.reward" placeholder="例如：5元" size="large">
              <template #prefix>
                <svg viewBox="0 0 20 20" fill="currentColor" width="16" height="16"><path fill-rule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zM7 9a1 1 0 000 2h2.382l-.724 3.447a1 1 0 001.94.486L11.618 11H13a1 1 0 000-2h-1.382l.724-3.447a1 1 0 10-1.94-.486L10.382 9H7z" clip-rule="evenodd"/></svg>
              </template>
            </el-input>
          </el-form-item>
        </div>

        <div class="form-actions">
          <el-button type="primary" size="large" @click="submitPublish" :loading="loading" class="submit-publish-btn">
            <svg viewBox="0 0 20 20" fill="currentColor" width="18" height="18"><path fill-rule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zm3.707-9.293a1 1 0 00-1.414-1.414L9 10.586 7.707 9.293a1 1 0 00-1.414 1.414l2 2a1 1 0 001.414 0l4-4z" clip-rule="evenodd"/></svg>
            立即发布
          </el-button>
          <el-button size="large" @click="resetForm" class="reset-btn">
            <svg viewBox="0 0 20 20" fill="currentColor" width="16" height="16"><path fill-rule="evenodd" d="M4 2a1 1 0 011 1v2.101a7.002 7.002 0 0111.601 2.566 1 1 0 11-1.885.666A5.002 5.002 0 005.999 7H9a1 1 0 010 2H4a1 1 0 01-1-1V3a1 1 0 011-1z" clip-rule="evenodd"/></svg>
            重置
          </el-button>
        </div>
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
  title: '', description: '', category: '', location: '', expectedTime: '', reward: ''
})

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  description: [{ required: true, message: '请输入描述', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }]
}

const loading = ref(false)

const submitPublish = async () => {
  if (!userStore.userId) { ElMessage.error('请先登录'); router.push('/'); return }
  await formRef.value.validate()
  loading.value = true
  try {
    const data = { ...form }
    if (!data.expectedTime) data.expectedTime = null
    const res = await publishRequirement(data, userStore.userId)
    ElMessage.success(`发布成功，需求ID: ${res.data.id}`)
    router.push('/requirements')
  } catch (err) {
    ElMessage.error(err.response?.data?.message || '发布失败')
  } finally { loading.value = false }
}

const resetForm = () => { formRef.value.resetFields() }
</script>

<style scoped>
.publish-container { max-width: 800px; margin: 0 auto; }

.page-header { margin-bottom: 24px; }
.page-header h2 { font-size: 26px; font-weight: 800; margin: 0; letter-spacing: -0.02em; }
.page-desc { color: var(--text-muted); margin: 4px 0 0; font-size: 14px; }

.publish-card { box-shadow: var(--shadow-md) !important; }
.card-header-content { display: flex; align-items: center; gap: 8px; color: var(--primary); font-weight: 700; font-size: 16px; }

.publish-form { padding: 8px 0; }

.form-row-2col { display: grid; grid-template-columns: 1fr 1fr; gap: 0 24px; }
.form-row-3col { display: grid; grid-template-columns: 1fr 1fr 1fr; gap: 0 20px; }

.form-actions {
  display: flex; gap: 12px; margin-top: 28px; padding-top: 20px;
  border-top: 1px solid var(--border-light);
}
.submit-publish-btn { display: flex; align-items: center; gap: 6px; padding: 12px 28px !important; font-size: 15px !important; }
.reset-btn { color: var(--text-muted); display: flex; align-items: center; gap: 6px; }

@media (max-width: 768px) {
  .form-row-2col, .form-row-3col { grid-template-columns: 1fr; gap: 0; }
}
</style>
