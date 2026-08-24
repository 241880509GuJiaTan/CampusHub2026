<template>
  <div class="list-container">
    <!-- Page header -->
    <div class="page-header">
      <div>
        <h2>互助需求</h2>
        <p class="page-desc">浏览校园内的互助需求，找到你能帮忙的</p>
      </div>
    </div>

    <!-- Filter bar -->
    <div class="filter-bar">
      <el-select v-model="selectedCategory" placeholder="全部分类" clearable @change="handleCategoryChange" size="large">
        <el-option label="快递代取" value="快递代取">
          <span class="cat-opt">📦 快递代取</span>
        </el-option>
        <el-option label="学习辅导" value="学习辅导">
          <span class="cat-opt">📚 学习辅导</span>
        </el-option>
        <el-option label="二手交易" value="二手交易">
          <span class="cat-opt">🔄 二手交易</span>
        </el-option>
        <el-option label="活动组队" value="活动组队">
          <span class="cat-opt">🎯 活动组队</span>
        </el-option>
        <el-option label="其他" value="其他">
          <span class="cat-opt">📋 其他</span>
        </el-option>
      </el-select>
    </div>

    <el-card class="table-card">
      <!-- Table -->
      <el-table :data="requirements" stripe v-loading="loading" style="width: 100%" :header-cell-style="{ fontWeight: 700 }">
        <el-table-column prop="title" label="标题" min-width="200">
          <template #default="{ row }">
            <span class="req-title" @click="showDetail(row)">{{ row.title }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="category" label="分类" width="120">
          <template #default="{ row }">
            <span class="category-badge">{{ row.category }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="location" label="地点" width="130">
          <template #default="{ row }">
            <span class="location-cell" v-if="row.location">
              <svg viewBox="0 0 20 20" fill="currentColor" width="14" height="14">
                <path fill-rule="evenodd" d="M5.05 4.05a7 7 0 119.9 9.9L10 18.9l-4.95-4.95a7 7 0 010-9.9zM10 11a2 2 0 100-4 2 2 0 000 4z" clip-rule="evenodd"/>
              </svg>
              {{ row.location }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="reward" label="报酬" width="120">
          <template #default="{ row }">
            <span class="reward-cell" v-if="row.reward">{{ row.reward }}</span>
            <span v-else class="text-muted">面议</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="110">
          <template #default="{ row }">
            <span :class="['status-dot', statusDotClass(row.status)]"></span>
            <el-tag :type="statusTagType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="showDetail(row)">
              <svg viewBox="0 0 20 20" fill="currentColor" width="16" height="16"><path d="M10 12a2 2 0 100-4 2 2 0 000 4z"/><path fill-rule="evenodd" d="M.458 10C1.732 5.943 5.522 3 10 3s8.268 2.943 9.542 7c-1.274 4.057-5.064 7-9.542 7S1.732 14.057.458 10zM14 10a4 4 0 11-8 0 4 4 0 018 0z" clip-rule="evenodd"/></svg>
              详情
            </el-button>
            <el-button
              v-if="row.status === 'open' && userStore.userId && row.publisherId !== userStore.userId"
              link type="success"
              @click="handleAccept(row.id)">
              <svg viewBox="0 0 20 20" fill="currentColor" width="16" height="16"><path fill-rule="evenodd" d="M16.707 5.293a1 1 0 010 1.414l-8 8a1 1 0 01-1.414 0l-4-4a1 1 0 011.414-1.414L8 12.586l7.293-7.293a1 1 0 011.414 0z" clip-rule="evenodd"/></svg>
              接单
            </el-button>
            <el-button
              v-if="row.status === 'open' && userStore.userId && row.publisherId === userStore.userId"
              link type="danger"
              @click="handleCancel(row.id)">
              <svg viewBox="0 0 20 20" fill="currentColor" width="16" height="16"><path fill-rule="evenodd" d="M4.293 4.293a1 1 0 011.414 0L10 8.586l4.293-4.293a1 1 0 111.414 1.414L11.414 10l4.293 4.293a1 1 0 01-1.414 1.414L10 11.414l-4.293 4.293a1 1 0 01-1.414-1.414L8.586 10 4.293 5.707a1 1 0 010-1.414z" clip-rule="evenodd"/></svg>
              取消
            </el-button>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="暂无需求，快去发布一个吧！">
            <el-button type="primary" @click="$router.push('/publish')">发布需求</el-button>
          </el-empty>
        </template>
      </el-table>

      <!-- Pagination -->
      <div class="pagination" v-if="totalElements > 0">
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

    <!-- Detail dialog -->
    <el-dialog v-model="detailVisible" title="需求详情" width="560px" class="detail-dialog">
      <div v-if="currentDetail" class="detail-body">
        <div class="detail-section">
          <div class="detail-title-row">
            <span :class="['status-dot', 'dot-lg', statusDotClass(currentDetail.status)]"></span>
            <h3>{{ currentDetail.title }}</h3>
            <el-tag :type="statusTagType(currentDetail.status)" size="small">{{ statusText(currentDetail.status) }}</el-tag>
          </div>
          <p class="detail-desc">{{ currentDetail.description }}</p>

          <div class="detail-meta">
            <div class="meta-item">
              <span class="meta-label">分类</span>
              <span class="meta-value">{{ currentDetail.category }}</span>
            </div>
            <div class="meta-item">
              <span class="meta-label">地点</span>
              <span class="meta-value">{{ currentDetail.location || '不限' }}</span>
            </div>
            <div class="meta-item">
              <span class="meta-label">期望时间</span>
              <span class="meta-value">{{ currentDetail.expectedTime || '不限' }}</span>
            </div>
            <div class="meta-item">
              <span class="meta-label">报酬</span>
              <span class="meta-value reward-highlight">{{ currentDetail.reward || '面议' }}</span>
            </div>
          </div>
        </div>

        <el-divider />

        <div class="detail-section">
          <h4>发布者信息</h4>
          <div v-if="publisherInfo" class="user-info-card">
            <div class="user-avatar">{{ publisherInfo.nickname?.charAt(0) || '?' }}</div>
            <div class="user-details">
              <span class="user-name">{{ publisherInfo.nickname }}</span>
              <span class="user-college">{{ publisherInfo.college || '未填写学院' }}</span>
              <span class="user-credit">
                信用分 <strong>{{ publisherInfo.creditScore }}</strong>
                <el-tag :type="getCreditTagType(publisherInfo.creditScore)" size="small" class="credit-tag">
                  {{ getCreditLevel(publisherInfo.creditScore) }}
                </el-tag>
              </span>
            </div>
            <el-button
              v-if="userStore.userId !== currentDetail.publisherId"
              type="primary" size="small" class="chat-btn"
              @click="openChat(publisherInfo.id, publisherInfo.nickname)">
              私聊
            </el-button>
          </div>
          <div v-else class="loading-text">加载发布者信息中...</div>
        </div>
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
const loading = ref(false)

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

const statusDotClass = (status) => {
  switch (status) {
    case 'open': return 'dot-success'
    case 'in_progress': return 'dot-warning'
    case 'completed': return 'dot-info'
    case 'cancelled': return 'dot-danger'
    default: return 'dot-info'
  }
}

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

const loadRequirements = async () => {
  loading.value = true
  try {
    const res = await getRequirements(currentPage.value - 1, pageSize.value, selectedCategory.value)
    requirements.value = res.data.content
    totalElements.value = res.data.totalElements
  } catch {
    ElMessage.error('加载需求列表失败')
  } finally {
    loading.value = false
  }
}

const handleCategoryChange = () => {
  currentPage.value = 1
  loadRequirements()
}

const showDetail = async (row) => {
  currentDetail.value = row
  publisherInfo.value = null
  detailVisible.value = true
  try {
    const res = await getUser(row.publisherId)
    publisherInfo.value = res.data
  } catch {
    publisherInfo.value = null
  }
}

const handleAccept = async (id) => {
  if (!userStore.userId) { ElMessage.warning('请先登录'); return }
  try {
    await createOrder(id, userStore.userId)
    ElMessage.success('接单成功')
    loadRequirements()
  } catch (err) {
    ElMessage.error(err.response?.data?.error || '接单失败')
  }
}

const handleCancel = async (id) => {
  try {
    await ElMessageBox.confirm('确定取消该需求吗？', '提示', { type: 'warning' })
    await cancelRequirement(id, userStore.userId)
    ElMessage.success('已取消')
    loadRequirements()
  } catch (err) {
    if (err !== 'cancel') ElMessage.error(err.response?.data?.message || '取消失败')
  }
}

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
    if (err !== 'cancel') ElMessage.error('发送失败')
  }
}

onMounted(() => loadRequirements())
</script>

<style scoped>
.list-container { max-width: 1200px; margin: 0 auto; }

/* Page header */
.page-header {
  display: flex; justify-content: space-between; align-items: flex-start;
  margin-bottom: 24px;
}
.page-header h2 {
  font-size: 26px; font-weight: 800; margin: 0;
  letter-spacing: -0.02em; color: var(--text-primary);
}
.page-desc { color: var(--text-muted); margin: 4px 0 0; font-size: 14px; }

/* Filter bar */
.filter-bar { margin-bottom: 20px; }

/* Table card */
.table-card { padding: 0; }
.table-card :deep(.el-card__body) { padding: 0; }

/* Title link */
.req-title {
  color: var(--text-primary); font-weight: 600; cursor: pointer;
  transition: color 0.15s;
}
.req-title:hover { color: var(--primary); }

/* Category badge */
.category-badge {
  display: inline-block;
  padding: 2px 10px; border-radius: 6px; font-size: 12px; font-weight: 600;
  background: var(--primary-bg); color: var(--primary);
}

/* Location & reward */
.location-cell {
  display: flex; align-items: center; gap: 4px;
  color: var(--text-secondary); font-size: 13px;
}
.reward-cell { font-weight: 700; color: var(--accent); }
.text-muted { color: var(--text-muted); font-size: 13px; }

/* Status dot */
.status-dot {
  display: inline-block; width: 8px; height: 8px; border-radius: 50%;
  margin-right: 6px; vertical-align: middle;
}
.dot-lg { width: 10px; height: 10px; margin-right: 8px; }
.dot-success { background: #4caf7d; box-shadow: 0 0 6px rgba(76, 175, 125, 0.5); }
.dot-warning { background: #e6a23c; box-shadow: 0 0 6px rgba(230, 162, 60, 0.5); }
.dot-info { background: #7b8ae0; box-shadow: 0 0 6px rgba(123, 138, 224, 0.5); }
.dot-danger { background: #e85d5d; box-shadow: 0 0 6px rgba(232, 93, 93, 0.5); }

.pagination { margin-top: 24px; display: flex; justify-content: flex-end; padding: 0 20px 16px; }

/* === Detail Dialog === */
.detail-body { padding: 0; }

.detail-title-row {
  display: flex; align-items: center; gap: 10px; margin-bottom: 12px;
}
.detail-title-row h3 {
  font-size: 18px; font-weight: 700; margin: 0; flex: 1; color: var(--text-primary);
}
.detail-desc {
  color: var(--text-secondary); line-height: 1.7; margin: 0 0 20px;
  white-space: pre-wrap;
}

.detail-meta {
  display: grid; grid-template-columns: 1fr 1fr; gap: 12px;
  background: var(--bg-page); border-radius: 12px; padding: 16px;
}
.meta-item { display: flex; flex-direction: column; gap: 2px; }
.meta-label { font-size: 11px; font-weight: 600; color: var(--text-muted); text-transform: uppercase; letter-spacing: 0.05em; }
.meta-value { font-size: 14px; font-weight: 600; color: var(--text-primary); }
.reward-highlight { color: var(--accent); font-size: 16px; }

/* User info card */
.detail-section h4 {
  font-size: 14px; font-weight: 700; color: var(--text-secondary);
  margin: 0 0 12px;
}
.user-info-card {
  display: flex; align-items: center; gap: 14px;
  background: var(--bg-page); border-radius: 12px; padding: 14px 16px;
}
.user-avatar {
  width: 44px; height: 44px; border-radius: 50%;
  background: linear-gradient(135deg, var(--primary), var(--primary-light));
  color: white; display: flex; align-items: center; justify-content: center;
  font-size: 18px; font-weight: 700; flex-shrink: 0;
}
.user-details { flex: 1; display: flex; flex-direction: column; gap: 2px; }
.user-name { font-weight: 700; font-size: 15px; }
.user-college { font-size: 13px; color: var(--text-muted); }
.user-credit { font-size: 13px; color: var(--text-secondary); }
.user-credit strong { color: var(--text-primary); }
.credit-tag { margin-left: 6px; }
.chat-btn { flex-shrink: 0; }
.loading-text { font-size: 13px; color: var(--text-muted); padding: 8px 0; }
</style>
