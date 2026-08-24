<template>
  <div class="message-container">
    <!-- Page header -->
    <div class="page-header">
      <div>
        <h2>消息通知</h2>
        <p class="page-desc">查看系统消息和私聊对话</p>
      </div>
      <el-button @click="refreshAll" class="refresh-btn">
        <svg viewBox="0 0 20 20" fill="currentColor" width="16" height="16"><path fill-rule="evenodd" d="M4 2a1 1 0 011 1v2.101a7.002 7.002 0 0111.601 2.566 1 1 0 11-1.885.666A5.002 5.002 0 005.999 7H9a1 1 0 010 2H4a1 1 0 01-1-1V3a1 1 0 011-1zm.008 9.057a1 1 0 011.276.61A5.002 5.002 0 0014.001 13H11a1 1 0 110-2h5a1 1 0 011 1v5a1 1 0 11-2 0v-2.101a7.002 7.002 0 01-11.601-2.566 1 1 0 01.61-1.276z" clip-rule="evenodd"/></svg>
        刷新
        <el-badge :value="unreadCount" :hidden="unreadCount === 0" class="refresh-badge" />
      </el-button>
    </div>

    <el-card class="msg-card">
      <el-tabs v-model="activeTab" @tab-click="handleTabChange" class="msg-tabs">
        <!-- System messages -->
        <el-tab-pane name="system">
          <template #label>
            <span class="tab-label">
              <svg viewBox="0 0 20 20" fill="currentColor" width="16" height="16"><path d="M10 2a6 6 0 00-6 6v3.586l-.707.707A1 1 0 004 14h12a1 1 0 00.707-1.707L16 11.586V8a6 6 0 00-6-6zm0 16a3 3 0 01-3-3h6a3 3 0 01-3 3z"/></svg>
              系统消息
            </span>
          </template>
          <el-table :data="systemMessages" stripe v-loading="loadingSystem" @row-click="handleRowClick" class="clickable-table">
            <el-table-column prop="title" label="标题" min-width="160">
              <template #default="{ row }">
                <span :class="{ 'unread-title': !row.isRead }">{{ row.title }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="content" label="内容" min-width="280">
              <template #default="{ row }">
                <span class="msg-preview">{{ row.content }}</span>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <span :class="['read-dot', row.isRead ? 'read' : 'unread']"></span>
                {{ row.isRead ? '已读' : '未读' }}
              </template>
            </el-table-column>
            <el-table-column label="时间" width="170">
              <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
            </el-table-column>
          </el-table>
          <div class="pagination">
            <el-pagination
              v-model:current-page="systemPage" :page-size="systemSize" :total="systemTotal"
              layout="prev, pager, next" @current-change="loadSystemMessages"
            />
          </div>
        </el-tab-pane>

        <!-- Private chat -->
        <el-tab-pane name="private">
          <template #label>
            <span class="tab-label">
              <svg viewBox="0 0 20 20" fill="currentColor" width="16" height="16"><path fill-rule="evenodd" d="M18 10c0 3.866-3.582 7-8 7a8.841 8.841 0 01-4.083-.98L2 17l1.338-3.123C2.493 12.767 2 11.434 2 10c0-3.866 3.582-7 8-7s8 3.134 8 7zM7 9H5v2h2V9zm4 0H9v2h2V9zm2 0h2v2h-2V9z" clip-rule="evenodd"/></svg>
              私聊消息
            </span>
          </template>
          <div class="chat-layout">
            <!-- Contact sidebar -->
            <div class="chat-contacts">
              <el-select v-model="selectedOtherUser" placeholder="选择聊天对象" filterable clearable
                @change="startConversation" size="large" class="contact-select">
                <el-option
                  v-for="user in chatUserList" :key="user.id"
                  :label="`${user.nickname}${user.unreadCount > 0 ? ` [${user.unreadCount}条未读]` : ''}`"
                  :value="user.id">
                  <div class="contact-option">
                    <span class="contact-avatar">{{ user.nickname?.charAt(0) }}</span>
                    <span class="contact-name">{{ user.nickname }}</span>
                    <el-badge v-if="user.unreadCount > 0" :value="user.unreadCount" class="contact-badge" />
                  </div>
                </el-option>
              </el-select>
            </div>

            <!-- Chat area -->
            <div v-if="selectedOtherUser" class="chat-area">
              <div class="message-list" ref="messageListRef">
                <div v-if="privateMessages.length === 0" class="empty-chat">暂无消息，开始聊天吧</div>
                <div
                  v-for="msg in privateMessages" :key="msg.id"
                  :class="['message-item', msg.fromUserId === userId ? 'sent' : 'received']"
                >
                  <div class="message-bubble">
                    <div class="message-text">{{ msg.content }}</div>
                    <div class="message-time">{{ formatTime(msg.createdAt) }}</div>
                  </div>
                </div>
              </div>
              <div class="message-input">
                <el-input
                  v-model="newMessage" type="textarea" rows="2"
                  placeholder="输入消息... (Ctrl+Enter 发送)"
                  @keyup.ctrl.enter="sendMessage"
                  class="msg-textarea"
                />
                <el-button type="primary" @click="sendMessage" :disabled="!newMessage.trim()" class="send-btn">
                  <svg viewBox="0 0 20 20" fill="currentColor" width="18" height="18"><path d="M10.894 2.553a1 1 0 00-1.788 0l-7 14a1 1 0 001.169 1.409l5-1.429A1 1 0 009 15.571V11a1 1 0 112 0v4.571a1 1 0 00.725.962l5 1.428a1 1 0 001.17-1.408l-7-14z"/></svg>
                </el-button>
              </div>
            </div>
            <div v-else class="no-chat-selected">
              <svg viewBox="0 0 24 24" fill="none" width="48" height="48" stroke="currentColor" stroke-width="1.5" opacity="0.3">
                <path stroke-linecap="round" stroke-linejoin="round" d="M8 12h.01M12 12h.01M16 12h.01M21 12c0 4.418-4.03 8-9 8a9.863 9.863 0 01-4.255-.949L3 20l1.395-3.72C3.512 15.042 3 13.574 3 12c0-4.418 4.03-8 9-8s9 3.582 9 8z"/>
              </svg>
              <p>选择一个联系人开始聊天</p>
            </div>
          </div>
          <div class="pagination" v-if="selectedOtherUser && privateTotal > privateSize">
            <el-pagination
              v-model:current-page="privatePage" :page-size="privateSize" :total="privateTotal"
              layout="prev, pager, next" @current-change="loadConversation"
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
  return new Date(timeStr).toLocaleString()
}

const loadSystemMessages = async () => {
  if (!userId) return
  loadingSystem.value = true
  try {
    const res = await getMessages(userId, 'system', systemPage.value - 1, systemSize.value)
    systemMessages.value = res.data.content
    systemTotal.value = res.data.totalElements
  } catch { ElMessage.error('加载系统消息失败') }
  finally { loadingSystem.value = false }
}

const loadConversation = async () => {
  if (!userId || !selectedOtherUser.value) return
  try {
    const res = await getConversation(userId, selectedOtherUser.value, privatePage.value - 1, privateSize.value)
    privateMessages.value = res.data.content
    privateTotal.value = res.data.totalElements
    await nextTick()
    const container = document.querySelector('.message-list')
    if (container) container.scrollTop = container.scrollHeight
  } catch { ElMessage.error('加载聊天记录失败') }
}

const sendMessage = async () => {
  if (!newMessage.value.trim()) return
  try {
    await sendPrivateMessage(userId, selectedOtherUser.value, newMessage.value)
    newMessage.value = ''
    // 先加载一页获取总数，再跳到最后一页展示新消息
    const res = await getConversation(userId, selectedOtherUser.value, 0, privateSize.value)
    privateTotal.value = res.data.totalElements
    const lastPage = Math.max(1, Math.ceil(privateTotal.value / privateSize.value))
    privatePage.value = lastPage
    await loadConversation()
    await loadChatUserList()
  } catch (err) { ElMessage.error(err.response?.data?.error || '发送失败') }
}

const markConversationAsRead = async () => {
  if (!selectedOtherUser.value) return
  try {
    const res = await getMessages(userId, 'private', 0, 1000)
    const unreadMessages = res.data.content.filter(
      msg => msg.fromUserId === selectedOtherUser.value && !msg.isRead
    )
    for (const msg of unreadMessages) {
      await markMessageAsRead(msg.id, userId)
    }
    if (unreadMessages.length > 0) {
      await loadUnreadCount()
      await loadChatUserList()
      await loadConversation()
    }
  } catch { /* silent */ }
}

const startConversation = async () => {
  if (selectedOtherUser.value) {
    selectedOtherUser.value = Number(selectedOtherUser.value)
    privatePage.value = 1
    await loadConversation()
    await markConversationAsRead()
  }
}

const loadChatUserList = async () => {
  if (!userId) return
  try {
    const pubRes = await getMyPublishedOrders(userId, 0, 100)
    const publishedOrders = pubRes.data.content || []
    const takerIds = publishedOrders.map(o => o.takerId).filter(id => id)

    const takeRes = await getMyTakenOrders(userId, 0, 100)
    const takenOrders = takeRes.data.content || []
    const publisherIds = takenOrders.map(o => o.publisherId).filter(id => id)

    const msgRes = await getMessages(userId, 'private', 0, 1000)
    const msgs = msgRes.data.content || []
    const otherUserIdsFromMsg = new Set()
    const unreadMap = new Map()
    msgs.forEach(msg => {
      if (msg.fromUserId === userId) {
        otherUserIdsFromMsg.add(msg.toUserId)
      } else if (msg.toUserId === userId) {
        otherUserIdsFromMsg.add(msg.fromUserId)
        if (!msg.isRead) {
          unreadMap.set(msg.fromUserId, (unreadMap.get(msg.fromUserId) || 0) + 1)
        }
      }
    })
    const allUserIds = [...new Set([...takerIds, ...publisherIds, ...otherUserIdsFromMsg])]

    const users = []
    for (const uid of allUserIds) {
      try {
        const userRes = await getUser(uid)
        users.push({ id: uid, nickname: userRes.data.nickname, unreadCount: unreadMap.get(uid) || 0 })
      } catch { /* skip */ }
    }
    chatUserList.value = users
  } catch { ElMessage.error('加载聊天对象失败') }
}

const handleRowClick = async (row) => {
  if (!row.isRead) {
    try {
      await markMessageAsRead(row.id, userId)
      row.isRead = true
      loadSystemMessages()
      loadUnreadCount()
    } catch { ElMessage.error('标记已读失败') }
  }
}

const handleTabChange = () => {
  if (activeTab.value === 'system') loadSystemMessages()
  else loadChatUserList()
}

const refreshAll = () => {
  if (activeTab.value === 'system') loadSystemMessages()
  else { if (selectedOtherUser.value) loadConversation(); loadChatUserList() }
  loadUnreadCount()
}

const loadUnreadCount = async () => {
  if (!userId) return
  try { const res = await getUnreadCount(userId); unreadCount.value = res.data } catch { /* ignore */ }
}

onMounted(() => {
  loadSystemMessages()
  loadChatUserList()
  loadUnreadCount()
  setInterval(loadUnreadCount, 30000)
})
</script>

<style scoped>
.message-container { max-width: 1100px; margin: 0 auto; }

.page-header { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 24px; }
.page-header h2 { font-size: 26px; font-weight: 800; margin: 0; letter-spacing: -0.02em; }
.page-desc { color: var(--text-muted); margin: 4px 0 0; font-size: 14px; }
.refresh-btn { display: flex; align-items: center; gap: 6px; }
.refresh-badge { margin-left: 4px; }

.msg-card { padding: 0; }
.msg-card :deep(.el-card__body) { padding: 8px 0 0; }

.msg-tabs :deep(.el-tabs__header) { padding: 0 20px; margin: 0; }
.tab-label { display: flex; align-items: center; gap: 6px; }

/* System messages table */
.clickable-table :deep(.el-table__row) { cursor: pointer; }
.unread-title { font-weight: 700; color: var(--text-primary); }
.msg-preview { color: var(--text-secondary); font-size: 13px; display: block; max-width: 300px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }

.read-dot { display: inline-block; width: 7px; height: 7px; border-radius: 50%; margin-right: 5px; vertical-align: middle; }
.read-dot.read { background: #c8ccdb; }
.read-dot.unread { background: #5b6abf; box-shadow: 0 0 6px rgba(91,106,191,0.5); }

/* Chat layout */
.chat-layout { display: flex; gap: 0; min-height: 500px; border-top: 1px solid var(--border-light); }

.chat-contacts { flex: 0 0 240px; padding: 16px; border-right: 1px solid var(--border-light); background: #fafbfd; }
.contact-select { width: 100%; }

.contact-option { display: flex; align-items: center; gap: 8px; }
.contact-avatar {
  width: 28px; height: 28px; border-radius: 50%;
  background: linear-gradient(135deg, var(--primary), var(--primary-light));
  color: white; display: flex; align-items: center; justify-content: center;
  font-size: 12px; font-weight: 700; flex-shrink: 0;
}
.contact-name { flex: 1; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }

/* Chat area */
.chat-area { flex: 1; display: flex; flex-direction: column; min-height: 500px; }

.message-list {
  flex: 1; height: 440px; overflow-y: auto; padding: 16px 20px;
  display: flex; flex-direction: column; gap: 12px;
  background: linear-gradient(180deg, #fafbfd 0%, #f5f6fa 100%);
}

.empty-chat { text-align: center; color: var(--text-muted); padding: 40px; font-size: 14px; }

.message-item { display: flex; max-width: 75%; }
.message-item.sent { align-self: flex-end; }
.message-item.received { align-self: flex-start; }

.message-bubble {
  padding: 10px 14px; border-radius: 16px;
  box-shadow: 0 1px 2px rgba(0,0,0,0.04);
}
.message-item.sent .message-bubble {
  background: #5b6abf;
  color: white;
  border-bottom-right-radius: 4px;
  box-shadow: 0 2px 8px rgba(91, 106, 191, 0.3);
}
.message-item.received .message-bubble {
  background: white;
  color: var(--text-primary);
  border-bottom-left-radius: 4px;
}

.message-text { font-size: 14px; line-height: 1.5; word-wrap: break-word; }
.message-time {
  font-size: 11px; opacity: 0.65; margin-top: 4px; text-align: right;
}

/* Input area */
.message-input {
  display: flex; gap: 10px; align-items: flex-end;
  padding: 12px 16px; border-top: 1px solid var(--border-light); background: white;
}
.msg-textarea { flex: 1; }
.send-btn {
  width: 42px; height: 42px; padding: 0 !important;
  display: flex; align-items: center; justify-content: center;
  border-radius: 12px !important; flex-shrink: 0;
}

/* No chat selected */
.no-chat-selected {
  flex: 1; display: flex; flex-direction: column; align-items: center; justify-content: center;
  color: var(--text-muted); gap: 12px;
}
.no-chat-selected p { font-size: 14px; margin: 0; }

.pagination { margin-top: 16px; display: flex; justify-content: flex-end; padding: 0 20px 12px; }
</style>
