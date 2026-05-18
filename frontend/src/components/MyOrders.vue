<template>
  <div class="orders-container">
    <el-card>
      <template #header>
        <span style="font-size: 20px; font-weight: bold;">我的订单</span>
      </template>
      <el-tabs v-model="activeTab" @tab-click="handleTabChange">
        <!-- 我发布的订单 -->
        <el-tab-pane label="我发布的订单" name="published">
          <el-table :data="publishedOrders" stripe v-loading="loadingPublished">
            <el-table-column prop="id" label="订单ID" width="80"></el-table-column>
            <el-table-column prop="requirementId" label="需求ID" width="80"></el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="statusTagType(row.status)">{{ statusText(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="对方确认" width="100">
              <template #default="{ row }">
                <span v-if="row.takerConfirmed">已确认</span>
                <span v-else class="pending">待确认</span>
              </template>
            </el-table-column>
            <el-table-column label="我的确认" width="100">
              <template #default="{ row }">
                <span v-if="row.publisherConfirmed">已确认</span>
                <span v-else class="pending">待确认</span>
              </template>
            </el-table-column>
            <el-table-column label="详情" width="80">
              <template #default="{ row }">
                <el-button link type="primary" @click="showDetail(row)">查看</el-button>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="260">
              <template #default="{ row }">
                <el-button
                  v-if="(row.status === 'in_progress' || row.status === 'accepted') && !row.publisherConfirmed"
                  link type="primary"
                  @click="confirmAsPublisher(row.id)">确认完成</el-button>
                <el-button
                  v-if="row.status === 'completed' && row.publisherRating === null"
                  link type="success"
                  @click="openRateDialog(row.id, 'publisher')">评价</el-button>
                <span v-if="row.status === 'completed' && row.publisherRating !== null">已评价</span>
                <!-- 取消订单按钮 -->
                <el-button
                  v-if="(row.status === 'pending' || row.status === 'accepted' || row.status === 'in_progress')"
                  link type="danger"
                  @click="handleCancelOrder(row.id)">取消订单</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="pagination">
            <el-pagination
              v-model:current-page="publishedPage"
              :page-size="pageSize"
              :total="publishedTotal"
              layout="prev, pager, next"
              @current-change="loadPublishedOrders"
            />
          </div>
        </el-tab-pane>

        <!-- 我接单的订单 -->
        <el-tab-pane label="我接单的订单" name="taken">
          <el-table :data="takenOrders" stripe v-loading="loadingTaken">
            <el-table-column prop="id" label="订单ID" width="80"></el-table-column>
            <el-table-column prop="requirementId" label="需求ID" width="80"></el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="statusTagType(row.status)">{{ statusText(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="对方确认" width="100">
              <template #default="{ row }">
                <span v-if="row.publisherConfirmed">已确认</span>
                <span v-else class="pending">待确认</span>
              </template>
            </el-table-column>
            <el-table-column label="我的确认" width="100">
              <template #default="{ row }">
                <span v-if="row.takerConfirmed">已确认</span>
                <span v-else class="pending">待确认</span>
              </template>
            </el-table-column>
            <el-table-column label="详情" width="80">
              <template #default="{ row }">
                <el-button link type="primary" @click="showDetail(row)">查看</el-button>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="260">
              <template #default="{ row }">
                <el-button
                  v-if="(row.status === 'in_progress' || row.status === 'accepted') && !row.takerConfirmed"
                  link type="primary"
                  @click="confirmAsTaker(row.id)">确认完成</el-button>
                <el-button
                  v-if="row.status === 'completed' && row.takerRating === null"
                  link type="success"
                  @click="openRateDialog(row.id, 'taker')">评价</el-button>
                <span v-if="row.status === 'completed' && row.takerRating !== null">已评价</span>
                <!-- 取消订单按钮 -->
                <el-button
                  v-if="(row.status === 'pending' || row.status === 'accepted' || row.status === 'in_progress')"
                  link type="danger"
                  @click="handleCancelOrder(row.id)">取消订单</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="pagination">
            <el-pagination
              v-model:current-page="takenPage"
              :page-size="pageSize"
              :total="takenTotal"
              layout="prev, pager, next"
              @current-change="loadTakenOrders"
            />
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 评价对话框 -->
    <el-dialog v-model="rateDialogVisible" title="评价" width="400px">
      <el-form :model="rateForm">
        <el-form-item label="评分">
          <el-rate v-model="rateForm.rating" :max="5"></el-rate>
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input type="textarea" v-model="rateForm.comment" rows="3" placeholder="请输入评价（选填）"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rateDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRating">提交</el-button>
      </template>
    </el-dialog>

    <!-- 订单详情对话框 -->
    <el-dialog v-model="detailVisible" title="订单详情" width="650px">
      <div v-if="currentRequirement">
        <el-divider content-position="left">需求信息</el-divider>
        <p><strong>标题：</strong> {{ currentRequirement.title }}</p>
        <p><strong>描述：</strong> {{ currentRequirement.description }}</p>
        <p><strong>分类：</strong> {{ currentRequirement.category }}</p>
        <p><strong>地点：</strong> {{ currentRequirement.location || '无' }}</p>
        <p><strong>期望完成时间：</strong> {{ currentRequirement.expectedTime || '不限' }}</p>
        <p><strong>报酬：</strong> {{ currentRequirement.reward || '无' }}</p>
        <p><strong>状态：</strong> {{ requirementStatusText(currentRequirement.status) }}</p>

        <el-divider content-position="left">发布者信息</el-divider>
<div v-if="publisherInfo">
  <p>昵称：{{ publisherInfo.nickname }}</p>
  <p>学院：{{ publisherInfo.college || '未填写' }}</p>
  <p>信用分：{{ publisherInfo.creditScore }} 
    <el-tag :type="getCreditTagType(publisherInfo.creditScore)">{{ getCreditLevel(publisherInfo.creditScore) }}</el-tag>
  </p>
  <!-- 只有接单者才能私聊发布者 -->
  <el-button 
    v-if="userStore.userId === currentRequirement.takerId && currentRequirement.takerId"
    type="primary" size="small" 
    @click="openChat(publisherInfo.id, publisherInfo.nickname)">
    私聊发布者
  </el-button>
</div>

<el-divider content-position="left">接单者信息</el-divider>
<div v-if="takerInfo">
  <p>昵称：{{ takerInfo.nickname }}</p>
  <p>学院：{{ takerInfo.college || '未填写' }}</p>
  <p>信用分：{{ takerInfo.creditScore }} 
    <el-tag :type="getCreditTagType(takerInfo.creditScore)">{{ getCreditLevel(takerInfo.creditScore) }}</el-tag>
  </p>
  <!-- 只有发布者才能私聊接单者 -->
  <el-button 
    v-if="userStore.userId === currentRequirement.publisherId && currentRequirement.takerId"
    type="primary" size="small" 
    @click="openChat(takerInfo.id, takerInfo.nickname)">
    私聊接单者
  </el-button>
</div>
        <div v-else>
          <p>暂无接单者</p>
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

const statusTagType = (status) => {
  switch (status) {
    case 'pending': return 'info'
    case 'accepted': return 'primary'
    case 'in_progress': return 'warning'
    case 'completed': return 'success'
    case 'cancelled': return 'danger'
    default: return 'info'
  }
}

const statusText = (status) => {
  switch (status) {
    case 'pending': return '待接单'
    case 'accepted': return '已接单'
    case 'in_progress': return '进行中'
    case 'completed': return '已完成'
    case 'cancelled': return '已取消'
    default: return status
  }
}

const requirementStatusText = (status) => {
  switch (status) {
    case 'open': return '待接单'
    case 'in_progress': return '进行中'
    case 'completed': return '已完成'
    case 'cancelled': return '已取消'
    default: return status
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

const loadPublishedOrders = async () => {
  if (!userStore.userId) return
  loadingPublished.value = true
  try {
    const res = await getMyPublishedOrders(userStore.userId, publishedPage.value - 1, pageSize)
    publishedOrders.value = res.data.content
    publishedTotal.value = res.data.totalElements
  } catch {
    ElMessage.error('加载发布的订单失败')
  } finally {
    loadingPublished.value = false
  }
}

const loadTakenOrders = async () => {
  if (!userStore.userId) return
  loadingTaken.value = true
  try {
    const res = await getMyTakenOrders(userStore.userId, takenPage.value - 1, pageSize)
    takenOrders.value = res.data.content
    takenTotal.value = res.data.totalElements
  } catch {
    ElMessage.error('加载接单的订单失败')
  } finally {
    loadingTaken.value = false
  }
}

const handleTabChange = () => {
  if (activeTab.value === 'published') {
    publishedPage.value = 1
    loadPublishedOrders()
  } else {
    takenPage.value = 1
    loadTakenOrders()
  }
}

const confirmAsPublisher = async (orderId) => {
  try {
    await confirmByPublisher(orderId, userStore.userId)
    ElMessage.success('已确认完成')
    loadPublishedOrders()
  } catch (err) {
    ElMessage.error(err.response?.data?.error || '操作失败')
  }
}

const confirmAsTaker = async (orderId) => {
  try {
    await confirmByTaker(orderId, userStore.userId)
    ElMessage.success('已确认完成')
    loadTakenOrders()
  } catch (err) {
    ElMessage.error(err.response?.data?.error || '操作失败')
  }
}

const openRateDialog = (orderId, role) => {
  rateForm.value = { orderId, role, rating: 0, comment: '' }
  rateDialogVisible.value = true
}

const submitRating = async () => {
  const { orderId, role, rating, comment } = rateForm.value
  if (!rating || rating < 1 || rating > 5) {
    ElMessage.warning('请选择评分（1-5星）')
    return
  }
  try {
    await rateOrder(orderId, userStore.userId, rating, comment, role)
    ElMessage.success('评价成功')
    rateDialogVisible.value = false
    if (role === 'publisher') {
      loadPublishedOrders()
    } else {
      loadTakenOrders()
    }
  } catch (err) {
    ElMessage.error(err.response?.data?.error || '评价失败')
  }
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
    } else {
      takerInfo.value = null
    }
    detailVisible.value = true
  } catch {
    ElMessage.error('获取订单详情失败')
  }
}

const handleCancelOrder = async (orderId) => {
  try {
    await ElMessageBox.confirm('取消订单将扣除您的信用分10分，确定取消吗？', '提示', { type: 'warning' })
    await cancelOrder(orderId, userStore.userId)
    ElMessage.success('订单已取消')
    if (activeTab.value === 'published') {
      loadPublishedOrders()
    } else {
      loadTakenOrders()
    }
  } catch (err) {
    if (err !== 'cancel') {
      ElMessage.error(err.response?.data?.error || '取消失败')
    }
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
    if (err !== 'cancel') {
      ElMessage.error('发送失败')
    }
  }
}

onMounted(() => {
  loadPublishedOrders()
  loadTakenOrders()
})
</script>

<style scoped>
.orders-container {
  max-width: 1200px;
  margin: 20px auto;
  padding: 0 20px;
}
.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
.pending {
  color: #e6a23c;
}
</style>