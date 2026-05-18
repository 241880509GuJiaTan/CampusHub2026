<template>
  <div class="list-container">
    <el-card>
      <template #header>
        <span style="font-size: 20px; font-weight: bold;">互助需求</span>
      </template>

      <!-- 筛选栏 -->
      <div class="filter-bar">
        <el-select v-model="selectedCategory" placeholder="全部分类" clearable @change="handleCategoryChange">
          <el-option label="快递代取" value="快递代取"></el-option>
          <el-option label="学习辅导" value="学习辅导"></el-option>
          <el-option label="二手交易" value="二手交易"></el-option>
          <el-option label="活动组队" value="活动组队"></el-option>
          <el-option label="其他" value="其他"></el-option>
        </el-select>
      </div>

      <!-- 需求列表 -->
      <el-table :data="requirements" stripe style="width: 100%">
        <el-table-column prop="title" label="标题" min-width="180"></el-table-column>
        <el-table-column prop="category" label="分类" width="100"></el-table-column>
        <el-table-column prop="location" label="地点" width="120"></el-table-column>
        <el-table-column prop="reward" label="报酬" width="100"></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button link type="primary" @click="showDetail(row)">详情</el-button>
            <el-button
              v-if="row.status === 'open' && userStore.userId && row.publisherId !== userStore.userId"
              link
              type="success"
              @click="handleAccept(row.id)">接单</el-button>
            <el-button
              v-if="row.status === 'open' && userStore.userId && row.publisherId === userStore.userId"
              link
              type="danger"
              @click="handleCancel(row.id)">取消</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="totalElements"
          :page-sizes="[5, 10, 20]"
          layout="total, sizes, prev, pager, next"
          @size-change="loadRequirements"
          @current-change="loadRequirements"
        />
      </div>
    </el-card>

    <!-- 详情对话框（包含发布者信用分及私聊按钮） -->
    <el-dialog v-model="detailVisible" title="需求详情" width="550px">
      <div v-if="currentDetail">
        <p><strong>标题：</strong> {{ currentDetail.title }}</p>
        <p><strong>描述：</strong> {{ currentDetail.description }}</p>
        <p><strong>分类：</strong> {{ currentDetail.category }}</p>
        <p><strong>地点：</strong> {{ currentDetail.location || '无' }}</p>
        <p><strong>期望完成时间：</strong> {{ currentDetail.expectedTime || '不限' }}</p>
        <p><strong>报酬：</strong> {{ currentDetail.reward || '无' }}</p>
        <p><strong>状态：</strong> {{ statusText(currentDetail.status) }}</p>

        <el-divider content-position="left">发布者信息</el-divider>
        <div v-if="publisherInfo">
          <p><strong>昵称：</strong> {{ publisherInfo.nickname }}</p>
          <p><strong>学院：</strong> {{ publisherInfo.college || '未填写' }}</p>
          <p><strong>信用分：</strong> {{ publisherInfo.creditScore }}
            <el-tag :type="getCreditTagType(publisherInfo.creditScore)" size="small">
              {{ getCreditLevel(publisherInfo.creditScore) }}
            </el-tag>
          </p>
          <el-button 
            v-if="userStore.userId !== currentDetail.publisherId" 
            type="primary" 
            size="small" 
            @click="openChat(publisherInfo.id, publisherInfo.nickname)">
            私聊发布者
          </el-button>
        </div>
        <div v-else>
          <p>加载发布者信息失败</p>
        </div>

        <p><strong>接单者ID：</strong> {{ currentDetail.takerId || '暂无' }}</p>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getRequirements, cancelRequirement } from '../api/requirement'
import { getUser } from '../api/user'
import { createOrder } from '../api/order'
import { sendPrivateMessage } from '../api/message'
import { useUserStore } from '../stores/user'

const userStore = useUserStore()
const requirements = ref([])
const totalElements = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const selectedCategory = ref('')
const detailVisible = ref(false)
const currentDetail = ref(null)
const publisherInfo = ref(null)

// 状态样式
const statusTagType = (status) => {
  switch (status) {
    case 'open': return 'success'
    case 'in_progress': return 'warning'
    case 'completed': return 'info'
    case 'cancelled': return 'danger'
    default: return 'info'
  }
}

const statusText = (status) => {
  switch (status) {
    case 'open': return '待接单'
    case 'in_progress': return '进行中'
    case 'completed': return '已完成'
    case 'cancelled': return '已取消'
    default: return status
  }
}

// 信用分辅助函数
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

// 加载需求列表
const loadRequirements = async () => {
  try {
    const res = await getRequirements(currentPage.value - 1, pageSize.value, selectedCategory.value)
    requirements.value = res.data.content
    totalElements.value = res.data.totalElements
  } catch {
    ElMessage.error('加载需求列表失败')
  }
}

const handleCategoryChange = () => {
  currentPage.value = 1
  loadRequirements()
}

// 显示详情（并获取发布者信用分）
const showDetail = async (row) => {
  currentDetail.value = row
  try {
    const res = await getUser(row.publisherId)
    publisherInfo.value = res.data
  } catch {
    publisherInfo.value = null
    ElMessage.error('获取发布者信息失败')
  }
  detailVisible.value = true
}

// 一键接单
const handleAccept = async (id) => {
  if (!userStore.userId) {
    ElMessage.warning('请先登录')
    return
  }
  try {
    await createOrder(id, userStore.userId)
    ElMessage.success('接单成功')
    loadRequirements()
  } catch (err) {
    ElMessage.error(err.response?.data?.error || '接单失败')
  }
}

// 取消需求
const handleCancel = async (id) => {
  try {
    await ElMessageBox.confirm('确定取消该需求吗？', '提示', { type: 'warning' })
    await cancelRequirement(id, userStore.userId)
    ElMessage.success('已取消')
    loadRequirements()
  } catch (err) {
    if (err !== 'cancel') {
      ElMessage.error(err.response?.data?.message || '取消失败')
    }
  }
}

// 私聊发布者
const openChat = async (targetUserId, targetNickname) => {
  try {
    const { value: content } = await ElMessageBox.prompt('请输入消息内容', `私聊 ${targetNickname}`, {
      confirmButtonText: '发送',
      cancelButtonText: '取消',
      inputType: 'textarea',
      inputPlaceholder: '输入你想说的话...'
    })
    if (content && content.trim()) {
      await sendPrivateMessage(userStore.userId, targetUserId, content.trim())
      ElMessage.success('消息发送成功')
    }
  } catch (err) {
    if (err !== 'cancel') {
      ElMessage.error('发送失败')
    }
  }
}

onMounted(() => {
  loadRequirements()
})
</script>

<style scoped>
.list-container {
  max-width: 1200px;
  margin: 20px auto;
  padding: 0 20px;
}
.filter-bar {
  margin-bottom: 20px;
}
.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>