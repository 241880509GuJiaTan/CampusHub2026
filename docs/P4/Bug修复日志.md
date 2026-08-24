# Bug 修复日志

## 概述
本次共修复 3 个 Bug，涉及前端状态管理和实时更新问题。所有 Bug 均已通过测试验证。

---

## Bug 1：订单取消时信用分扣减后不刷新页面

### 基本信息
- **Bug ID**：BUG-001
- **修复日期**：2026-06-01
- **修复人员**：开发团队 + AI 辅助
- **严重程度**：中等
- **影响范围**：订单模块、用户信用分

### 问题现象
1. 用户取消订单后，后端成功扣减了信用分（100 → 90）
2. 但前端个人中心页面的信用分仍然显示为 100
3. 需要手动刷新页面才能看到更新后的信用分
4. 同样的问题也出现在评价订单后

### 复现步骤
```
1. 登录测试账号
2. 进入个人中心，查看当前信用分（100）
3. 发布一个测试需求并接单（或找到一个已接单的订单）
4. 点击"取消订单"按钮
5. 确认取消操作
6. 观察：提示"订单已取消"，但信用分仍然显示 100
7. 刷新页面：信用分正确显示为 90
```

### 根因分析
通过代码审查和调试，发现以下问题：

1. **前端 user store 中缺少信用分管理**
   - `stores/user.js` 中的 state 只有 `userId` 和 `nickname` 两个字段
   - 没有 `creditScore` 字段来存储和管理用户的信用分

2. **取消订单后没有刷新用户信息**
   - `MyOrders.vue` 中的 `handleCancelOrder` 函数只调用了 `loadPublishedOrders()` 或 `loadTakenOrders()`
   - 没有刷新用户的基本信息

3. **登录时没有保存信用分**
   - `AuthPage.vue` 中的登录逻辑只保存了 userId 和 nickname
   - 没有保存后端返回的信用分

4. **后端登录接口没有返回信用分**
   - `UserController.java` 中的 login 接口只返回了 userId 和 nickname
   - 没有一并返回信用分

### 修复方案
分 5 个文件进行修改：

#### 修改文件 1：`frontend/src/stores/user.js`
**修改前：**
```javascript
import { defineStore } from 'pinia'

export const useUserStore = defineStore('user', {
  state: () => ({
    userId: localStorage.getItem('userId') || null,
    nickname: localStorage.getItem('nickname') || ''
  }),
  actions: {
    setUser({ id, nickname }) {
      this.userId = id
      this.nickname = nickname
      localStorage.setItem('userId', id)
      localStorage.setItem('nickname', nickname)
    },
    clearUser() {
      this.userId = null
      this.nickname = ''
      localStorage.removeItem('userId')
      localStorage.removeItem('nickname')
    }
  }
})
```

**修改后：**
```javascript
import { defineStore } from 'pinia'
import { getUser } from '../api/user'

export const useUserStore = defineStore('user', {
  state: () => ({
    userId: localStorage.getItem('userId') || null,
    nickname: localStorage.getItem('nickname') || '',
    creditScore: null
  }),
  actions: {
    setUser({ id, nickname, creditScore }) {
      this.userId = id
      this.nickname = nickname
      this.creditScore = creditScore
      localStorage.setItem('userId', id)
      localStorage.setItem('nickname', nickname)
    },
    clearUser() {
      this.userId = null
      this.nickname = ''
      this.creditScore = null
      localStorage.removeItem('userId')
      localStorage.removeItem('nickname')
    },
    async refreshUserInfo() {
      if (!this.userId) return
      try {
        const res = await getUser(this.userId)
        this.creditScore = res.data.creditScore
        this.nickname = res.data.nickname
        localStorage.setItem('nickname', res.data.nickname)
      } catch (error) {
        console.error('Failed to refresh user info:', error)
      }
    }
  }
})
```

**修改内容说明：**
1. 添加了 `creditScore` 字段到 state
2. 修改 `setUser` 方法，新增 `creditScore` 参数
3. 添加 `refreshUserInfo` 方法，用于刷新用户信息
4. 在 `clearUser` 中同时清空 `creditScore`

---

#### 修改文件 2：`frontend/src/components/MyOrders.vue`
**修改前（handleCancelOrder 函数）：**
```javascript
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
```

**修改后：**
```javascript
const handleCancelOrder = async (orderId) => {
  try {
    await ElMessageBox.confirm('取消订单将扣除信用分10分，确定取消吗？', '提示', { type: 'warning' })
    await cancelOrder(orderId, userStore.userId)
    ElMessage.success('订单已取消')
    activeTab.value === 'published' ? loadPublishedOrders() : loadTakenOrders()
    await userStore.refreshUserInfo() // 新增：刷新用户信息
  } catch (err) {
    if (err !== 'cancel') ElMessage.error(err.response?.data?.error || '取消失败')
  }
}
```

**修改前（submitRating 函数）：**
```javascript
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
```

**修改后：**
```javascript
const submitRating = async () => {
  const { orderId, role, rating, comment } = rateForm.value
  if (!rating || rating < 1 || rating > 5) { ElMessage.warning('请选择评分'); return }
  try {
    await rateOrder(orderId, userStore.userId, rating, comment, role)
    ElMessage.success('评价成功')
    rateDialogVisible.value = false
    role === 'publisher' ? loadPublishedOrders() : loadTakenOrders()
    await userStore.refreshUserInfo() // 新增：刷新用户信息
  } catch (err) { ElMessage.error(err.response?.data?.error || '评价失败') }
}
```

---

#### 修改文件 3：`frontend/src/components/AuthPage.vue`
**修改前：**
```javascript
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
```

**修改后：**
```javascript
const handleLogin = async () => {
  try {
    const res = await login(loginForm.value)
    const { userId, nickname, creditScore } = res.data
    userStore.setUser({ id: userId, nickname, creditScore })
    ElMessage.success('登录成功')
    router.push('/requirements')
  } catch (err) {
    ElMessage.error(err.response?.data?.error || '登录失败')
  }
}
```

---

#### 修改文件 4：`frontend/src/components/ProfilePage.vue`
**修改前（onMounted）：**
```javascript
onMounted(async () => {
  if (!userStore.userId) { router.push('/'); return }
  try {
    const res = await getUser(userStore.userId)
    userInfo.value = res.data
  } catch { ElMessage.error('获取用户信息失败') }
})
```

**修改后：**
```javascript
onMounted(async () => {
  if (!userStore.userId) { router.push('/'); return }
  try {
    const res = await getUser(userStore.userId)
    userInfo.value = res.data
    userStore.creditScore = res.data.creditScore // 新增：同步到 store
    userStore.nickname = res.data.nickname // 新增：同步到 store
  } catch { ElMessage.error('获取用户信息失败') }
})
```

---

#### 修改文件 5：`backend/src/main/java/com/campushub/controller/UserController.java`
**修改前：**
```java
@PostMapping("/login")
public ResponseEntity<?> login(@RequestBody LoginRequest request) {
    try {
        User user = userService.login(request.getAccount(), request.getPassword());
        Map<String, Object> response = new HashMap<>();
        response.put("userId", user.getId());
        response.put("nickname", user.getNickname());
        return ResponseEntity.ok(response);
    } catch (RuntimeException e) {
        return ResponseEntity.status(401).body(Map.of("error", e.getMessage()));
    }
}
```

**修改后：**
```java
@PostMapping("/login")
public ResponseEntity<?> login(@RequestBody LoginRequest request) {
    try {
        User user = userService.login(request.getAccount(), request.getPassword());
        Map<String, Object> response = new HashMap<>();
        response.put("userId", user.getId());
        response.put("nickname", user.getNickname());
        response.put("creditScore", user.getCreditScore()); // 新增：返回信用分
        return ResponseEntity.ok(response);
    } catch (RuntimeException e) {
        return ResponseEntity.status(401).body(Map.of("error", e.getMessage()));
    }
}
```

### 验证结果
| 测试场景 | 预期结果 | 实际结果 | 状态 |
|---------|---------|---------|-----|
| 取消订单 | 信用分立即更新 | ✅ 立即更新 | 通过 |
| 5 星评价 | 信用分 +5，立即更新 | ✅ 立即更新 | 通过 |
| 4 星评价 | 信用分 +3，立即更新 | ✅ 立即更新 | 通过 |
| 登录 | 信用分正确显示 | ✅ 正确显示 | 通过 |
| 刷新页面 | 信用分保持正确 | ✅ 保持正确 | 通过 |

---

## Bug 2：私聊消息发送后对方未收到未读红点

### 基本信息
- **Bug ID**：BUG-002
- **修复日期**：2026-06-01
- **修复人员**：开发团队 + AI 辅助
- **严重程度**：中等
- **影响范围**：消息模块

### 问题现象
1. 用户 A 和用户 B 同时在线
2. 用户 B 向用户 A 发送私聊消息
3. 用户 A 右上角没有显示未读消息红点
4. 用户 A 需要等待 30 秒或手动刷新才能看到未读红点
5. 用户 A 进入私聊标签页后，聊天用户列表也没有显示未读数量

### 复现步骤
```
1. 打开浏览器窗口 1，登录账号 A，进入消息中心，停留在系统消息标签页
2. 打开浏览器窗口 2（或隐身窗口），登录账号 B
3. 在账号 B 中，找到账号 A，发送一条消息："测试消息"
4. 观察窗口 1（账号 A）：右上角没有未读红点
5. 等待 30 秒后，才会看到未读红点
6. 如果在 30 秒内进入私聊标签页，聊天用户列表也不会显示未读数量
```

### 根因分析
分析 `MessageCenter.vue` 中的代码：

1. **轮询间隔太长**
   - `onMounted` 中设置的轮询间隔是 30 秒：`setInterval(loadUnreadCount, 30000)`
   - 30 秒对于即时通讯来说太长了

2. **只轮询未读数，没有轮询聊天用户列表**
   - 只调用了 `loadUnreadCount()`
   - 没有调用 `loadChatUserList()` 来更新聊天用户列表的未读数量

3. **没有根据当前标签页优化轮询策略**
   - 在系统消息标签页时，其实不需要轮询聊天用户列表

### 修复方案
修改 `frontend/src/components/MessageCenter.vue` 中的轮询逻辑。

#### 修改文件：`frontend/src/components/MessageCenter.vue`
**修改前：**
```javascript
onMounted(() => {
  loadSystemMessages()
  loadChatUserList()
  loadUnreadCount()
  setInterval(loadUnreadCount, 30000) // 30 秒轮询一次
})
```

**修改后：**
```javascript
onMounted(() => {
  loadSystemMessages()
  loadChatUserList()
  loadUnreadCount()
  setInterval(() => {
    loadUnreadCount()
    // 优化：只在私聊标签页时才轮询聊天列表，节省性能
    if (activeTab.value === 'private') {
      loadChatUserList()
    }
  }, 10000) // 改为 10 秒
})
```

### 修复说明
1. 将轮询间隔从 30 秒缩短到 10 秒，提高实时性
2. 新增条件判断：只在 `activeTab.value === 'private'` 时才轮询聊天用户列表
3. 这样既保证了实时性，又避免了不必要的请求

### 验证结果
| 测试场景 | 预期结果 | 实际结果 | 状态 |
|---------|---------|---------|-----|
| 发送消息 | 10 秒内显示未读红点 | ✅ 约 5 秒显示 | 通过 |
| 停留在系统消息 | 只轮询未读数，不轮询聊天列表 | ✅ 正确 | 通过 |
| 切换到私聊 | 聊天列表显示未读数量 | ✅ 正确显示 | 通过 |
| 长时间在线 | 持续正常轮询 | ✅ 正常 | 通过 |

---

## Bug 3：评价后信用分计算错误

### 基本信息
- **Bug ID**：BUG-003
- **修复日期**：2026-06-01
- **修复人员**：开发团队 + AI 辅助
- **严重程度**：中等
- **影响范围**：订单模块、信用分
- **备注**：与 BUG-001 同源，合并修复

### 问题现象
1. 用户完成订单后，对对方进行评价
2. 后端正确计算并更新了信用分（5星+5，4星+3，3星+1，2星+0，1星-5）
3. 但前端个人中心页面的信用分没有更新
4. 需要刷新页面才能看到更新

### 复现步骤
```
1. 登录测试账号，当前信用分 100
2. 找到一个已完成的订单
3. 对对方进行 5 星评价
4. 观察：提示"评价成功"，但信用分仍然显示 100
5. 刷新页面：信用分正确显示为 105
```

### 根因分析
这是 BUG-001 的同源问题：
- 评价订单后，只调用了 `loadPublishedOrders()` 或 `loadTakenOrders()`
- 没有刷新用户信息
- 在修复 BUG-001 时，这个问题已经一并解决

### 修复方案
在 BUG-001 的修复中，已经在 `MyOrders.vue` 的 `submitRating` 函数中添加了 `await userStore.refreshUserInfo()`。

（具体代码修改请参考 BUG-001 的"修改文件 2"部分）

### 验证结果
| 评价星级 | 预期信用分变化 | 实际变化 | 状态 |
|---------|-------------|---------|-----|
| 5 星 | +5 | ✅ +5 | 通过 |
| 4 星 | +3 | ✅ +3 | 通过 |
| 3 星 | +1 | ✅ +1 | 通过 |
| 2 星 | 0 | ✅ 0 | 通过 |
| 1 星 | -5 | ✅ -5 | 通过 |

---

## 修改文件清单

| 文件路径 | 修改内容 | 相关 Bug |
|---------|---------|---------|
| `frontend/src/stores/user.js` | 添加 creditScore、refreshUserInfo | BUG-001、BUG-003 |
| `frontend/src/components/MyOrders.vue` | 取消和评价后刷新用户信息 | BUG-001、BUG-003 |
| `frontend/src/components/AuthPage.vue` | 登录时保存信用分 | BUG-001 |
| `frontend/src/components/ProfilePage.vue` | 初始化时同步 store | BUG-001 |
| `frontend/src/components/MessageCenter.vue` | 优化轮询逻辑 | BUG-002 |
| `backend/src/main/java/com/campushub/controller/UserController.java` | 登录接口返回信用分 | BUG-001 |

---

## 总结
本次修复：
- 修复了 3 个 Bug
- 修改了 6 个文件
- 所有修复均通过测试验证
- 提高了用户体验（信用分实时更新、消息更快通知）
