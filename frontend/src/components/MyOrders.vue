<template>
  <div class="orders-container">
    <!-- Page header -->
    <div class="page-header">
      <h2>我的订单</h2>
      <p class="page-desc">管理你发布和接单的所有订单</p>
    </div>

    <el-card class="orders-card">
      <el-tabs v-model="activeTab" @tab-click="handleTabChange" class="orders-tabs">
        <!-- Published orders tab -->
        <el-tab-pane name="published">
          <template #label>
            <span class="tab-label">
              <svg viewBox="0 0 20 20" fill="currentColor" width="16" height="16"><path fill-rule="evenodd" d="M6 2a1 1 0 00-1 1v1H4a2 2 0 00-2 2v10a2 2 0 002 2h12a2 2 0 002-2V6a2 2 0 00-2-2h-1V3a1 1 0 10-2 0v1H7V3a1 1 0 00-1-1zm0 5a1 1 0 000 2h8a1 1 0 100-2H6z" clip-rule="evenodd"/></svg>
              我发布的
            </span>
          </template>
          <el-table :data="publishedOrders" stripe v-loading="loadingPublished">
            <el-table-column prop="id" label="订单ID" width="85" />
            <el-table-column prop="requirementId" label="需求ID" width="85" />
            <el-table-column label="状态" width="110">
              <template #default="{ row }">
                <span :class="['status-dot', statusDotClass(row.status)]"></span>
                <el-tag :type="statusTagType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="对方确认" width="110">
              <template #default="{ row }">
                <span :class="row.takerConfirmed ? 'confirmed' : 'pending-confirm'">
                  {{ row.takerConfirmed ? '✓ 已确认' : '○ 待确认' }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="我的确认" width="110">
              <template #default="{ row }">
                <span :class="row.publisherConfirmed ? 'confirmed' : 'pending-confirm'">
                  {{ row.publisherConfirmed ? '✓ 已确认' : '○ 待确认' }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="详情" width="80">
              <template #default="{ row }">
                <el-button link type="primary" @click="showDetail(row)">查看</el-button>
              </template>
            </el-table-column>
            <el-table-column label="操作" min-width="240">
              <template #default="{ row }">
                <div class="action-btns">
                  <el-button
                    v-if="(row.status === 'in_progress' || row.status === 'accepted') && !row.publisherConfirmed"
                    size="small" type="primary" @click="confirmAsPublisher(row.id)">
                    确认完成
                  </el-button>
                  <el-button
                    v-if="row.status === 'completed' && row.publisherRating === null"
                    size="small" type="success" @click="openRateDialog(row.id, 'publisher')">
                    评价
                  </el-button>
                  <span v-if="row.status === 'completed' && row.publisherRating !== null" class="rated-badge">已评价</span>
                  <el-button
                    v-if="(row.status === 'pending' || row.status === 'accepted' || row.status === 'in_progress')"
                    size="small" type="danger" plain @click="handleCancelOrder(row.id)">
                    取消订单
                  </el-button>
                </div>
              </template>
            </el-table-column>
            <template #empty><el-empty description="暂无发布的订单" /></template>
          </el-table>
          <div class="pagination" v-if="publishedTotal > 0">
            <el-pagination
              v-model:current-page="publishedPage" :page-size="pageSize" :total="publishedTotal"
              layout="prev, pager, next" @current-change="loadPublishedOrders"
            />
          </div>
        </el-tab-pane>

        <!-- Taken orders tab -->
        <el-tab-pane name="taken">
          <template #label>
            <span class="tab-label">
              <svg viewBox="0 0 20 20" fill="currentColor" width="16" height="16"><path fill-rule="evenodd" d="M16.707 5.293a1 1 0 010 1.414l-8 8a1 1 0 01-1.414 0l-4-4a1 1 0 011.414-1.414L8 12.586l7.293-7.293a1 1 0 011.414 0z" clip-rule="evenodd"/></svg>
              我接单的
            </span>
          </template>
          <el-table :data="takenOrders" stripe v-loading="loadingTaken">
            <el-table-column prop="id" label="订单ID" width="85" />
            <el-table-column prop="requirementId" label="需求ID" width="85" />
            <el-table-column label="状态" width="110">
              <template #default="{ row }">
                <span :class="['status-dot', statusDotClass(row.status)]"></span>
                <el-tag :type="statusTagType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="对方确认" width="110">
              <template #default="{ row }">
                <span :class="row.publisherConfirmed ? 'confirmed' : 'pending-confirm'">
                  {{ row.publisherConfirmed ? '✓ 已确认' : '○ 待确认' }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="我的确认" width="110">
              <template #default="{ row }">
                <span :class="row.takerConfirmed ? 'confirmed' : 'pending-confirm'">
                  {{ row.takerConfirmed ? '✓ 已确认' : '○ 待确认' }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="详情" width="80">
              <template #default="{ row }">
                <el-button link type="primary" @click="showDetail(row)">查看</el-button>
              </template>
            </el-table-column>
            <el-table-column label="操作" min-width="240">
              <template #default="{ row }">
                <div class="action-btns">
                  <el-button
                    v-if="(row.status === 'in_progress' || row.status === 'accepted') && !row.takerConfirmed"
                    size="small" type="primary" @click="confirmAsTaker(row.id)">
                    确认完成
                  </el-button>
                  <el-button
                    v-if="row.status === 'completed' && row.takerRating === null"
                    size="small" type="success" @click="openRateDialog(row.id, 'taker')">
                    评价
                  </el-button>
                  <span v-if="row.status === 'completed' && row.takerRating !== null" class="rated-badge">已评价</span>
                  <el-button
                    v-if="(row.status === 'pending' || row.status === 'accepted' || row.status === 'in_progress')"
                    size="small" type="danger" plain @click="handleCancelOrder(row.id)">
                    取消订单
                  </el-button>
                </div>
              </template>
            </el-table-column>
            <template #empty><el-empty description="暂无接单的订单" /></template>
          </el-table>
          <div class="pagination" v-if="takenTotal > 0">
            <el-pagination
              v-model:current-page="takenPage" :page-size="pageSize" :total="takenTotal"
              layout="prev, pager, next" @current-change="loadTakenOrders"
            />
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- Rating dialog -->
    <el-dialog v-model="rateDialogVisible" title="评价订单" width="440px" class="rate-dialog">
      <div class="rate-body">
        <p class="rate-prompt">请为本次合作打分</p>
        <el-rate v-model="rateForm.rating" :max="5" size="large" class="rate-stars" />
        <el-input
          type="textarea" v-model="rateForm.comment" rows="3"
          placeholder="写下你的评价（选填）..."
          class="rate-comment"
        />
      </div>
      <template #footer>
        <el-button @click="rateDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRating" :disabled="!rateForm.rating">提交评价</el-button>
      </template>
    </el-dialog>

    <!-- Order detail dialog -->
    <el-dialog v-model="detailVisible" title="订单详情" width="600px" class="detail-dialog">
      <div v-if="currentRequirement" class="order-detail">
        <div class="detail-section">
          <h4>需求信息</h4>
          <div class="detail-grid">
            <div class="d-item"><span class="d-label">标题</span><span class="d-value">{{ currentRequirement.title }}</span></div>
            <div class="d-item"><span class="d-label">描述</span><span class="d-value">{{ currentRequirement.description }}</span></div>
            <div class="d-item"><span class="d-label">分类</span><span class="d-value">{{ currentRequirement.category }}</span></div>
            <div class="d-item"><span class="d-label">地点</span><span class="d-value">{{ currentRequirement.location || '无' }}</span></div>
            <div class="d-item"><span class="d-label">期望时间</span><span class="d-value">{{ currentRequirement.expectedTime || '不限' }}</span></div>
            <div class="d-item"><span class="d-label">报酬</span><span class="d-value reward-val">{{ currentRequirement.reward || '无' }}</span></div>
            <div class="d-item"><span class="d-label">状态</span><span class="d-value">{{ requirementStatusText(currentRequirement.status) }}</span></div>
          </div>
        </div>

        <el-divider />

        <div class="detail-section">
          <h4>发布者</h4>
          <div v-if="publisherInfo" class="user-row">
            <div class="user-avatar-sm">{{ publisherInfo.nickname?.charAt(0) }}</div>
            <div class="user-info-text">
              <span class="uname">{{ publisherInfo.nickname }}</span>
              <span class="umeta">{{ publisherInfo.college || '未填写' }} · 信用 {{ publisherInfo.creditScore }}</span>
            </div>
            <el-button v-if="userStore.userId === currentRequirement.takerId && currentRequirement.takerId"
              type="primary" size="small" @click="openChat(publisherInfo.id, publisherInfo.nickname)">私聊</el-button>
          </div>
        </div>

        <el-divider />

        <div class="detail-section">
          <h4>接单者</h4>
          <div v-if="takerInfo" class="user-row">
            <div class="user-avatar-sm">{{ takerInfo.nickname?.charAt(0) }}</div>
            <div class="user-info-text">
              <span class="uname">{{ takerInfo.nickname }}</span>
              <span class="umeta">{{ takerInfo.college || '未填写' }} · 信用 {{ takerInfo.creditScore }}</span>
            </div>
            <el-button v-if="userStore.userId === currentRequirement.publisherId && currentRequirement.takerId"
              type="primary" size="small" @click="openChat(takerInfo.id, takerInfo.nickname)">私聊</el-button>
          </div>
          <div v-else class="no-data">暂无接单者</div>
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
import { getMyPublishedOrders, getMyTakenOrders, confirmByPublisher, confirmByTaker, rateOrder, cancelOrder } from '../api/order'
import { getRequirementDetail } from '../api/requirement'
import { getUser } from '../api/user'
import { sendPrivateMessage } from '../api/message'
import { useUserStore } from '../stores/user'

const userStore = useUserStore()
const activeTab = ref('published')

const publishedOrders = ref([])
const publishedTotal = ref(0)
const publishedPage = ref(1)
const loadingPublished = ref(false)

const takenOrders = ref([])
const takenTotal = ref(0)
const takenPage = ref(1)
const loadingTaken = ref(false)

const pageSize = 10

const rateDialogVisible = ref(false)
const rateForm = ref({ orderId: null, role: '', rating: 0, comment: '' })

const detailVisible = ref(false)
const currentRequirement = ref(null)
const publisherInfo = ref(null)
const takerInfo = ref(null)

const statusTagType = (s) => {
  const map = { pending: 'info', accepted: 'primary', in_progress: 'warning', completed: 'success', cancelled: 'danger' }
  return map[s] || 'info'
}
const statusText = (s) => {
  const map = { pending: '待接单', accepted: '已接单', in_progress: '进行中', completed: '已完成', cancelled: '已取消' }
  return map[s] || s
}
const statusDotClass = (s) => {
  const map = { pending: 'dot-info', accepted: 'dot-primary', in_progress: 'dot-warning', completed: 'dot-success', cancelled: 'dot-danger' }
  return map[s] || 'dot-info'
}
const requirementStatusText = (s) => {
  const map = { open: '待接单', in_progress: '进行中', completed: '已完成', cancelled: '已取消' }
  return map[s] || s
}

const loadPublishedOrders = async () => {
  if (!userStore.userId) return
  loadingPublished.value = true
  try {
    const res = await getMyPublishedOrders(userStore.userId, publishedPage.value - 1, pageSize)
    publishedOrders.value = res.data.content
    publishedTotal.value = res.data.totalElements
  } catch { ElMessage.error('加载发布的订单失败') }
  finally { loadingPublished.value = false }
}

const loadTakenOrders = async () => {
  if (!userStore.userId) return
  loadingTaken.value = true
  try {
    const res = await getMyTakenOrders(userStore.userId, takenPage.value - 1, pageSize)
    takenOrders.value = res.data.content
    takenTotal.value = res.data.totalElements
  } catch { ElMessage.error('加载接单的订单失败') }
  finally { loadingTaken.value = false }
}

const handleTabChange = () => {
  if (activeTab.value === 'published') { publishedPage.value = 1; loadPublishedOrders() }
  else { takenPage.value = 1; loadTakenOrders() }
}

const confirmAsPublisher = async (orderId) => {
  try {
    await confirmByPublisher(orderId, userStore.userId)
    ElMessage.success('已确认完成')
    loadPublishedOrders()
  } catch (err) { ElMessage.error(err.response?.data?.error || '操作失败') }
}

const confirmAsTaker = async (orderId) => {
  try {
    await confirmByTaker(orderId, userStore.userId)
    ElMessage.success('已确认完成')
    loadTakenOrders()
  } catch (err) { ElMessage.error(err.response?.data?.error || '操作失败') }
}

const openRateDialog = (orderId, role) => {
  rateForm.value = { orderId, role, rating: 0, comment: '' }
  rateDialogVisible.value = true
}

const submitRating = async () => {
  const { orderId, role, rating, comment } = rateForm.value
  if (!rating || rating < 1 || rating > 5) { ElMessage.warning('请选择评分'); return }
  try {
    await rateOrder(orderId, userStore.userId, rating, comment, role)
    ElMessage.success('评价成功')
    rateDialogVisible.value = false
    role === 'publisher' ? loadPublishedOrders() : loadTakenOrders()
  } catch (err) { ElMessage.error(err.response?.data?.error || '评价失败') }
}

const showDetail = async (row) => {
  try {
    const reqRes = await getRequirementDetail(row.requirementId)
    currentRequirement.value = reqRes.data
    const pubRes = await getUser(currentRequirement.value.publisherId)
    publisherInfo.value = pubRes.data
    if (currentRequirement.value.takerId) {
      const takRes = await getUser(currentRequirement.value.takerId)
      takerInfo.value = takRes.data
    } else { takerInfo.value = null }
    detailVisible.value = true
  } catch { ElMessage.error('获取订单详情失败') }
}

const handleCancelOrder = async (orderId) => {
  try {
    await ElMessageBox.confirm('取消订单将扣除信用分10分，确定取消吗？', '提示', { type: 'warning' })
    await cancelOrder(orderId, userStore.userId)
    ElMessage.success('订单已取消')
    activeTab.value === 'published' ? loadPublishedOrders() : loadTakenOrders()
  } catch (err) {
    if (err !== 'cancel') ElMessage.error(err.response?.data?.error || '取消失败')
  }
}

const openChat = async (targetUserId, targetNickname) => {
  try {
    const { value: content } = await ElMessageBox.prompt('请输入消息内容', `私聊 ${targetNickname}`, {
      confirmButtonText: '发送', cancelButtonText: '取消', inputType: 'textarea', inputPlaceholder: '输入你想说的话...'
    })
    if (content && content.trim()) {
      await sendPrivateMessage(userStore.userId, targetUserId, content.trim())
      ElMessage.success('消息发送成功')
    }
  } catch (err) {
    if (err !== 'cancel') ElMessage.error('发送失败')
  }
}

onMounted(() => { loadPublishedOrders(); loadTakenOrders() })
</script>

<style scoped>
.orders-container { max-width: 1200px; margin: 0 auto; }

.page-header { margin-bottom: 24px; }
.page-header h2 { font-size: 26px; font-weight: 800; margin: 0; letter-spacing: -0.02em; }
.page-desc { color: var(--text-muted); margin: 4px 0 0; font-size: 14px; }

.orders-card { padding: 0; }
.orders-card :deep(.el-card__body) { padding: 8px 0 0; }

.orders-tabs :deep(.el-tabs__header) { padding: 0 20px; margin: 0; }
.orders-tabs :deep(.el-tabs__content) { padding: 0; }

.tab-label { display: flex; align-items: center; gap: 6px; }

/* Status dots */
.status-dot { display: inline-block; width: 8px; height: 8px; border-radius: 50%; margin-right: 5px; vertical-align: middle; }
.dot-success { background: #4caf7d; box-shadow: 0 0 6px rgba(76, 175, 125, 0.5); }
.dot-warning { background: #e6a23c; box-shadow: 0 0 6px rgba(230, 162, 60, 0.5); }
.dot-info { background: #7b8ae0; box-shadow: 0 0 6px rgba(123, 138, 224, 0.5); }
.dot-danger { background: #e85d5d; box-shadow: 0 0 6px rgba(232, 93, 93, 0.5); }
.dot-primary { background: #5b6abf; box-shadow: 0 0 6px rgba(91, 106, 191, 0.5); }

/* Confirm status */
.confirmed { color: #4caf7d; font-weight: 600; font-size: 13px; }
.pending-confirm { color: var(--text-muted); font-size: 13px; }

.action-btns { display: flex; gap: 6px; flex-wrap: wrap; align-items: center; }
.rated-badge { font-size: 12px; color: var(--text-muted); font-weight: 600; padding: 4px 8px; background: var(--bg-page); border-radius: 6px; }

.pagination { margin-top: 20px; display: flex; justify-content: flex-end; padding: 0 20px 16px; }

/* Rate dialog */
.rate-body { text-align: center; padding: 12px 0; }
.rate-prompt { font-size: 15px; font-weight: 600; color: var(--text-primary); margin: 0 0 16px; }
.rate-stars { margin-bottom: 20px; justify-content: center; }
.rate-comment { margin-top: 8px; }

/* Order detail */
.order-detail { padding: 0; }
.detail-section h4 { font-size: 13px; font-weight: 700; color: var(--text-secondary); margin: 0 0 12px; text-transform: uppercase; letter-spacing: 0.04em; }

.detail-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 10px; }
.d-item { display: flex; flex-direction: column; gap: 2px; }
.d-label { font-size: 11px; font-weight: 600; color: var(--text-muted); text-transform: uppercase; letter-spacing: 0.04em; }
.d-value { font-size: 14px; font-weight: 600; color: var(--text-primary); word-break: break-word; }
.reward-val { color: var(--accent); }

.user-row {
  display: flex; align-items: center; gap: 12px;
  background: var(--bg-page); border-radius: 12px; padding: 12px 16px;
}
.user-avatar-sm {
  width: 38px; height: 38px; border-radius: 50%;
  background: linear-gradient(135deg, var(--primary), var(--primary-light));
  color: white; display: flex; align-items: center; justify-content: center;
  font-size: 16px; font-weight: 700; flex-shrink: 0;
}
.user-info-text { flex: 1; display: flex; flex-direction: column; gap: 2px; }
.uname { font-weight: 700; font-size: 14px; }
.umeta { font-size: 12px; color: var(--text-muted); }
.no-data { font-size: 13px; color: var(--text-muted); padding: 8px 0; }
</style>
