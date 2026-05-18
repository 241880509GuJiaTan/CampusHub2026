<template>
  <div class="message-container">
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center;">
          <span style="font-size: 20px; font-weight: bold;">消息通知</span>
          <el-badge :value="unreadCount" :hidden="unreadCount === 0" type="primary">
            <el-button size="small" @click="refreshAll">刷新</el-button>
          </el-badge>
        </div>
      </template>
      <el-tabs v-model="activeTab" @tab-click="handleTabChange">
        <!-- 系统消息标签页 -->
        <el-tab-pane label="系统消息" name="system">
          <el-table :data="systemMessages" stripe v-loading="loadingSystem" @row-click="handleRowClick">
            <el-table-column prop="title" label="标题" min-width="150"></el-table-column>
            <el-table-column prop="content" label="内容" min-width="250"></el-table-column>
            <el-table-column label="是否已读" width="100">
              <template #default="{ row }">
                <el-tag :type="row.isRead ? 'success' : 'danger'" size="small">
                  {{ row.isRead ? '已读' : '未读' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createdAt" label="时间" width="160">
              <template #default="{ row }">
                {{ formatTime(row.createdAt) }}
              </template>
            </el-table-column>
          </el-table>
          <div class="pagination">
            <el-pagination
              v-model:current-page="systemPage"
              :page-size="systemSize"
              :total="systemTotal"
              layout="prev, pager, next"
              @current-change="loadSystemMessages"
            />
          </div>
        </el-tab-pane>

        <!-- 私聊消息标签页 -->
        <el-tab-pane label="私聊消息" name="private">
          <div class="chat-sidebar">
            <el-select v-model="selectedOtherUser" placeholder="选择聊天对象" filterable clearable @change="startConversation">
              <el-option
                v-for="user in chatUserList"
                :key="user.id"
                :label="`${user.nickname} (ID:${user.id})${user.unreadCount > 0 ? ` [${user.unreadCount}条未读]` : ''}`"
                :value="user.id"
              />
            </el-select>
          </div>
          <div v-if="selectedOtherUser" class="chat-area">
            <div class="message-list" ref="messageListRef">
              <div
                v-for="msg in privateMessages"
                :key="msg.id"
                :class="['message-item', msg.fromUserId === userId ? 'sent' : 'received']"
              >
                <div class="message-bubble">
                  <div class="message-header">
                    <span class="sender">{{ msg.fromUserId === userId ? '我' : '对方' }}</span>
                    <span class="time">{{ formatTime(msg.createdAt) }}</span>
                  </div>
                  <div class="message-content">{{ msg.content }}</div>
                </div>
              </div>
            </div>
            <div class="message-input">
              <el-input
                v-model="newMessage"
                type="textarea"
                rows="2"
                placeholder="输入消息... (Ctrl+Enter发送)"
                @keyup.ctrl.enter="sendMessage"
              />
              <el-button type="primary" @click="sendMessage">发送</el-button>
            </div>
          </div>
          <div v-else class="empty-chat">请选择聊天对象</div>
          <div class="pagination" v-if="selectedOtherUser">
            <el-pagination
              v-model:current-page="privatePage"
              :page-size="privateSize"
              :total="privateTotal"
              layout="prev, pager, next"
              @current-change="loadConversation"
            />
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { getMessages, getConversation, sendPrivateMessage, markMessageAsRead, getUnreadCount } from '../api/message'
import { getUser } from '../api/user'
import { useUserStore } from '../stores/user'
import { getMyPublishedOrders, getMyTakenOrders } from '../api/order'

const userStore = useUserStore()
const userId = userStore.userId

const activeTab = ref('system')
const loadingSystem = ref(false)
const systemMessages = ref([])
const systemPage = ref(1)
const systemSize = ref(10)
const systemTotal = ref(0)

const privateMessages = ref([])
const privatePage = ref(1)
const privateSize = ref(20)
const privateTotal = ref(0)
const selectedOtherUser = ref(null)
const newMessage = ref('')
const chatUserList = ref([])
const unreadCount = ref(0)

const formatTime = (timeStr) => {
  if (!timeStr) return ''
  const date = new Date(timeStr)
  return date.toLocaleString()
}

// 加载系统消息
const loadSystemMessages = async () => {
  if (!userId) return
  loadingSystem.value = true
  try {
    const res = await getMessages(userId, 'system', systemPage.value - 1, systemSize.value)
    systemMessages.value = res.data.content
    systemTotal.value = res.data.totalElements
  } catch {
    ElMessage.error('加载系统消息失败')
  } finally {
    loadingSystem.value = false
  }
}

// 加载私聊对话记录
const loadConversation = async () => {
  if (!userId || !selectedOtherUser.value) return
  try {
    const res = await getConversation(userId, selectedOtherUser.value, privatePage.value - 1, privateSize.value)
    privateMessages.value = res.data.content
    privateTotal.value = res.data.totalElements
    await nextTick()
    const container = document.querySelector('.message-list')
    if (container) container.scrollTop = container.scrollHeight
  } catch {
    ElMessage.error('加载聊天记录失败')
  }
}

// 发送私聊消息
const sendMessage = async () => {
  if (!newMessage.value.trim()) return
  try {
    await sendPrivateMessage(userId, selectedOtherUser.value, newMessage.value)
    newMessage.value = ''
    privatePage.value = 1
    await loadConversation()
    // 刷新聊天用户列表中的未读数
    await loadChatUserList()
    // 通知对方有新消息（轮询已够，无需额外）
  } catch (err) {
    ElMessage.error(err.response?.data?.error || '发送失败')
  }
}
// 标记与当前选中用户的所有私聊未读消息为已读
const markConversationAsRead = async () => {
  if (!selectedOtherUser.value) return
  console.log('开始标记与用户', selectedOtherUser.value, '的对话为已读')
  try {
    const res = await getMessages(userId, 'private', 0, 1000)
    const unreadMessages = res.data.content.filter(
      msg => msg.fromUserId === selectedOtherUser.value && !msg.isRead
    )
    console.log(`找到 ${unreadMessages.length} 条未读消息`)
    for (const msg of unreadMessages) {
      await markMessageAsRead(msg.id, userId)
    }
    if (unreadMessages.length > 0) {
      await loadUnreadCount()   // 刷新总未读数
      await loadChatUserList()  // 刷新下拉列表（虽然未读数未计算，但可重新拉取用户列表）
      await loadConversation()  // 刷新对话，显示已读状态
    }
  } catch (err) {
    console.error('标记对话已读失败', err)
  }
}
// 开始与选中用户聊天
const startConversation = async () => {
  if (selectedOtherUser.value) {
    selectedOtherUser.value = Number(selectedOtherUser.value)
    privatePage.value = 1
    await loadConversation()
    await markConversationAsRead() // 标记已读
  }
}

// 标记与该用户的所有私聊消息为已读
/*const markConversationRead = async () => {
  if (!selectedOtherUser.value) return
  // 需要后端支持批量标记已读，这里简单处理：只标记当前可见的消息
  // 更严谨的做法：调用后端接口 /api/messages/conversation/read
  // 为了简化，在加载对话时已经标记了未读消息（但不全）
  // 这里我们遍历当前页消息手动标记
  for (const msg of privateMessages.value) {
    if (!msg.isRead && msg.fromUserId !== userId) {
      try {
        await markMessageAsRead(msg.id, userId)
        msg.isRead = true
      } catch {}
    }
  }
  // 重新加载未读总数
  loadUnreadCount()
}*/

const loadChatUserList = async () => {
  if (!userId) return
  try {
    // 1. 从订单中获取联系人
    const pubRes = await getMyPublishedOrders(userId, 0, 100)
    const publishedOrders = pubRes.data.content || []
    const takerIds = publishedOrders.map(order => order.takerId).filter(id => id)

    const takeRes = await getMyTakenOrders(userId, 0, 100)
    const takenOrders = takeRes.data.content || []
    const publisherIds = takenOrders.map(order => order.publisherId).filter(id => id)

    // 2. 从消息表中获取私聊过的联系人（对方）
    const msgRes = await getMessages(userId, 'private', 0, 1000)
    const msgs = msgRes.data.content || []
    const otherUserIdsFromMsg = new Set()
    msgs.forEach(msg => {
      if (msg.fromUserId === userId) {
        otherUserIdsFromMsg.add(msg.toUserId)
      } else if (msg.toUserId === userId) {
        otherUserIdsFromMsg.add(msg.fromUserId)
      }
    })
    const allUserIds = [...new Set([...takerIds, ...publisherIds, ...otherUserIdsFromMsg])]
    console.log('合并后的聊天对象ID列表:', allUserIds)

    // 获取用户信息
    const users = []
    for (const uid of allUserIds) {
      try {
        const userRes = await getUser(uid)
        users.push({
          id: uid,
          nickname: userRes.data.nickname,
          unreadCount: 0 // 可单独计算，或后面通过消息获取
        })
      } catch (err) {
        console.error(`获取用户${uid}信息失败`, err)
      }
    }
    chatUserList.value = users
  } catch (err) {
    console.error('加载聊天用户列表失败', err)
    ElMessage.error('加载聊天对象失败')
  }
}

// 系统消息点击行，标记已读并可能跳转
const handleRowClick = async (row) => {
  if (!row.isRead) {
    try {
      await markMessageAsRead(row.id, userId)
      row.isRead = true
      loadSystemMessages()
      loadUnreadCount()
    } catch {
      ElMessage.error('标记已读失败')
    }
  }
  // 如果有相关订单ID，可以跳转到订单详情
  if (row.relatedId) {
    // router.push(`/my-orders?orderId=${row.relatedId}`)
  }
}

const handleTabChange = () => {
  if (activeTab.value === 'system') {
    loadSystemMessages()
  } else {
    loadChatUserList()
  }
}

const refreshAll = () => {
  if (activeTab.value === 'system') {
    loadSystemMessages()
  } else {
    if (selectedOtherUser.value) {
      loadConversation()
    }
    loadChatUserList()
  }
  loadUnreadCount()
}

const loadUnreadCount = async () => {
  if (!userId) return
  try {
    const res = await getUnreadCount(userId)
    unreadCount.value = res.data
  } catch (err) {
  console.error('操作失败', err);
}
}

onMounted(() => {
  loadSystemMessages()
  loadUnreadCount()
  // 每30秒轮询未读数量
  setInterval(() => {
    loadUnreadCount()
  }, 30000)
})
</script>

<style scoped>
.message-container {
  max-width: 1000px;
  margin: 20px auto;
  padding: 0 20px;
}
.chat-sidebar {
  margin-bottom: 20px;
}
.chat-area {
  border: 1px solid #e6e6e6;
  border-radius: 8px;
  padding: 12px;
  background-color: #fafafa;
}
.message-list {
  height: 400px;
  overflow-y: auto;
  margin-bottom: 12px;
  padding: 8px;
}
.message-item {
  margin-bottom: 12px;
  display: flex;
}
.message-item.sent {
  justify-content: flex-end;
}
.message-item.received {
  justify-content: flex-start;
}
.message-bubble {
  max-width: 70%;
  background-color: white;
  border-radius: 12px;
  padding: 8px 12px;
  box-shadow: 0 1px 1px rgba(0,0,0,0.1);
}
.message-item.sent .message-bubble {
  background-color: #409eff;
  color: white;
}
.message-header {
  font-size: 12px;
  margin-bottom: 4px;
  opacity: 0.8;
  display: flex;
  justify-content: space-between;
}
.message-content {
  word-wrap: break-word;
}
.message-input {
  display: flex;
  gap: 12px;
  align-items: flex-end;
}
.empty-chat {
  text-align: center;
  padding: 40px;
  color: #999;
}
.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>