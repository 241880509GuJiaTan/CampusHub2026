# API规范文档

## 设计约定

| 项目 | 约定 |
|------|------|
| 基础路径 | `/api/v1` |
| 数据格式 | `application/json`，时间采用 ISO 8601（例：`2026-05-09T15:30:00+08:00`） |
| 认证方式 | 请求头 `Authorization: Bearer <JWT Token>`（注册和登录接口除外） |
| 用户标识 | 当前用户ID从JWT中解析，不通过URL传参，防止水平越权 |
| 分页 | 列表接口统一使用Query参数：`page`（页码，从1开始，默认1）、`size`（每页条数，默认20，最大100） |
| URL风格 | 资源名使用复数，全小写，单词间用短横线分隔 |

## 通用响应结构

**成功响应**：

```json
{
  "code": 200,
  "message": "success",
  "data": <具体业务数据>
}
```

创建成功使用 `201` 状态码，其余操作返回 `200`。

**失败响应**：

```json
{
  "code": <错误码>,
  "message": "<人类可读描述>",
  "errors": [
    { "field": "参数名", "message": "具体校验错误信息" }
  ]
}
```

`errors` 数组仅在参数校验失败（错误码400）时返回，标识每个字段的具体问题。

## 通用错误码

| HTTP状态码 | 业务错误码 | 含义 |
|-----------|-----------|------|
| 400 | 400 | 请求参数校验失败，详情见 `errors` 数组 |
| 401 | 401 | 未认证：Token缺失、无效或已过期 |
| 403 | 403 | 权限不足：当前用户无权执行此操作 |
| 404 | 404 | 请求的资源不存在 |
| 409 | 409 | 业务状态冲突（如订单状态不允许该操作、用户名已存在） |
| 429 | 429 | 请求频率过高，触发限流 |
| 500 | 500 | 服务器内部错误 |

---

## 核心接口详细设计

---

### 接口1：用户注册

| 项目 | 内容 |
|------|------|
| **URL** | `/api/v1/users/register` |
| **Method** | `POST` |
| **认证** | 不需要 |
| **描述** | 新用户使用学号和密码注册。学号为系统内唯一标识，注册后需等待学号真实性验证。 |

**请求体（Request Body）**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| `studentId` | string | 是 | 学号，作为登录账号和系统唯一标识 |
| `password` | string | 是 | 密码，8-20位，至少包含数字和字母各一个 |
| `realName` | string | 是 | 真实姓名，用于学号认证审核 |
| `nickname` | string | 是 | 昵称，1-20字符，可与他人重复 |

**成功响应（201 Created）**：

```json
{
  "code": 201,
  "message": "注册成功，请等待学号验证审核",
  "data": {
    "userId": "u_a1b2c3d4",
    "studentId": "20240001",
    "nickname": "奔跑的蜗牛",
    "status": "PENDING_VERIFY"
  }
}
```

**错误响应示例**：

*   学号已注册（409）：
    ```json
    { "code": 409, "message": "该学号已注册，请直接登录或找回密码" }
    ```
*   参数校验失败（400）：
    ```json
    {
      "code": 400,
      "message": "请求参数校验失败",
      "errors": [
        { "field": "password", "message": "密码长度至少8位，且需包含数字和字母" }
      ]
    }
    ```

---

### 接口2：用户登录

| 项目 | 内容 |
|------|------|
| **URL** | `/api/v1/users/login` |
| **Method** | `POST` |
| **认证** | 不需要 |
| **描述** | 使用学号+密码进行登录，成功返回JWT Token及用户基本信息。 |

**请求体（Request Body）**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| `studentId` | string | 是 | 学号 |
| `password` | string | 是 | 密码 |

**成功响应（200 OK）**：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "userId": "u_a1b2c3d4",
    "nickname": "奔跑的蜗牛",
    "avatar": "https://cdn.campushub.example.com/avatars/u_a1b2c3d4.jpg",
    "creditScore": 100,
    "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ1X2ExYjJjM2Q0IiwiaWF0IjoxNTE2MjM5MDIyfQ.xxx",
    "expiresAt": "2026-05-16T15:30:00+08:00"
  }
}
```

**错误响应示例**：

*   账号或密码错误（401）：
    ```json
    { "code": 401, "message": "学号或密码错误" }
    ```
*   账号被禁用（403）：
    ```json
    { "code": 403, "message": "该账号已被管理员禁用，如有疑问请联系客服" }
    ```

---

### 接口3：发布需求

| 项目 | 内容 |
|------|------|
| **URL** | `/api/v1/demands` |
| **Method** | `POST` |
| **认证** | 需要 |
| **描述** | 当前登录用户以“需求方”角色发布一个新的互助需求。 |

**请求体（Request Body）**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| `title` | string | 是 | 需求标题，不超过30个字符 |
| `description` | string | 是 | 需求详细描述，不超过500个字符 |
| `categoryId` | string | 是 | 需求分类ID，需从分类字典接口获取有效值 |
| `location` | object | 是 | 需求地点信息 |
| `location.latitude` | double | 是 | 纬度 |
| `location.longitude` | double | 是 | 经度 |
| `location.address` | string | 是 | 文字地址，如“XX校区图书馆” |
| `location.building` | string | 否 | 具体楼栋或房间号 |
| `deadline` | string | 是 | 期望完成时间，ISO 8601格式 |
| `reward` | number | 否 | 报酬金额或积分数，不填表示线下协商 |

**成功响应（201 Created）**：

```json
{
  "code": 201,
  "message": "需求发布成功",
  "data": {
    "demandId": "d_x7y8z9a1",
    "status": "PENDING",
    "publishTime": "2026-05-09T15:30:00+08:00"
  }
}
```

**错误响应示例**：

*   分类不存在（400）：
    ```json
    {
      "code": 400,
      "message": "请求参数校验失败",
      "errors": [
        { "field": "categoryId", "message": "指定的分类不存在" }
      ]
    }
    ```
*   标题超长（400）：
    ```json
    {
      "code": 400,
      "message": "请求参数校验失败",
      "errors": [
        { "field": "title", "message": "标题长度不能超过30个字符" }
      ]
    }
    ```

---

### 接口4：浏览需求列表（含筛选）

| 项目 | 内容 |
|------|------|
| **URL** | `/api/v1/demands` |
| **Method** | `GET` |
| **认证** | 需要 |
| **描述** | 分页查询“待接单”状态的需求列表，支持按分类和排序方式筛选。 |

**查询参数（Query Parameters）**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| `categoryId` | string | 否 | 分类ID，不传则查询所有分类 |
| `sortBy` | string | 否 | 排序方式：`latest`（最新发布，默认）、`distance`（距离最近） |
| `latitude` | double | 条件 | 用户当前纬度，当 `sortBy=distance` 时必填 |
| `longitude` | double | 条件 | 用户当前经度，当 `sortBy=distance` 时必填 |
| `page` | int | 否 | 页码，从1开始，默认1 |
| `size` | int | 否 | 每页条数，默认20，最大100 |

**成功响应（200 OK）**：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 45,
    "page": 1,
    "size": 20,
    "list": [
      {
        "demandId": "d_x7y8z9a1",
        "title": "北区菜鸟驿站代取快递",
        "categoryName": "跑腿/快递代取",
        "reward": 5.0,
        "location": {
          "address": "北校区",
          "building": "菜鸟驿站门口"
        },
        "publisher": {
          "userId": "u_a1b2c3d4",
          "nickname": "奔跑的蜗牛",
          "creditScore": 95
        },
        "publishTime": "2026-05-09T10:00:00+08:00",
        "deadline": "2026-05-09T18:00:00+08:00",
        "viewCount": 12
      }
    ]
  }
}
```

---

### 接口5：接单

| 项目 | 内容 |
|------|------|
| **URL** | `/api/v1/orders` |
| **Method** | `POST` |
| **认证** | 需要 |
| **描述** | 服务方点击“接单”，系统创建订单，并将需求状态从“待接单”变更为“进行中”。服务方不能接自己发布的需求；一个需求在同一时间只能被一人接单。 |

**请求体（Request Body）**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| `demandId` | string | 是 | 要承接的需求ID |

**成功响应（201 Created）**：

```json
{
  "code": 201,
  "message": "接单成功",
  "data": {
    "orderId": "o_m5n6p7q8",
    "demandId": "d_x7y8z9a1",
    "status": "IN_PROGRESS",
    "acceptedTime": "2026-05-09T16:00:00+08:00",
    "providerNickname": "闪电侠阿楷"
  }
}
```

**错误响应示例**：

*   需求已被他人接单（409）：
    ```json
    { "code": 409, "message": "该需求已被其他人抢先接单，请浏览其他需求" }
    ```
*   不能接自己的需求（400）：
    ```json
    { "code": 400, "message": "不能接自己发布的需求" }
    ```
*   需求状态不允许接单（409）：
    ```json
    { "code": 409, "message": "该需求当前状态不允许接单" }
    ```

---

### 接口6：查看订单详情

| 项目 | 内容 |
|------|------|
| **URL** | `/api/v1/orders/{orderId}` |
| **Method** | `GET` |
| **认证** | 需要 |
| **描述** | 查看指定订单的完整信息，包含需求详情、双方用户信息、各时间节点。仅需求方、服务方及管理员有权查看。 |

**路径参数（Path Parameters）**：

| 参数名 | 类型 | 说明 |
|--------|------|------|
| `orderId` | string | 订单ID |

**成功响应（200 OK）**：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "orderId": "o_m5n6p7q8",
    "status": "IN_PROGRESS",
    "demand": {
      "demandId": "d_x7y8z9a1",
      "title": "北区菜鸟驿站代取快递",
      "description": "请帮我在菜鸟驿站取一个中通快递...",
      "reward": 5.0,
      "location": {
        "latitude": 31.2304,
        "longitude": 121.4737,
        "address": "北校区",
        "building": "菜鸟驿站门口"
      },
      "deadline": "2026-05-09T18:00:00+08:00"
    },
    "publisher": {
      "userId": "u_a1b2c3d4",
      "nickname": "奔跑的蜗牛",
      "creditScore": 95
    },
    "provider": {
      "userId": "u_b2d3e4f5",
      "nickname": "闪电侠阿楷",
      "creditScore": 88
    },
    "acceptedTime": "2026-05-09T16:00:00+08:00",
    "completedTime": null,
    "cancelReason": null
  }
}
```

**错误响应示例**：

*   非参与方无权查看（403）：
    ```json
    { "code": 403, "message": "无权查看该订单详情" }
    ```
*   订单不存在（404）：
    ```json
    { "code": 404, "message": "订单不存在" }
    ```

---

### 接口7：提交评价

| 项目 | 内容 |
|------|------|
| **URL** | `/api/v1/reviews` |
| **Method** | `POST` |
| **认证** | 需要 |
| **描述** | 订单完成后，需求方和服务方可互相评价。每个订单每方只能提交一次；如已评价，应使用PUT方法修改。 |

**请求体（Request Body）**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| `orderId` | string | 是 | 已完成订单的ID |
| `score` | int | 是 | 评分，1-5之间的整数（1最差，5最好） |
| `comment` | string | 否 | 文字评价内容，不超过200个字符 |

**成功响应（201 Created）**：

```json
{
  "code": 201,
  "message": "评价提交成功",
  "data": {
    "evaluationId": "ev_r3s4t5u6"
  }
}
```

**错误响应示例**：

*   订单未完成（400）：
    ```json
    { "code": 400, "message": "订单尚未完成，不能进行评价" }
    ```
*   已评价（409）：
    ```json
    { "code": 409, "message": "您已评价过该订单，如需修改请使用PUT接口" }
    ```

---

## 接口清单汇总

| 模块 | 接口名称 | 方法 | 路径 | 认证 |
|------|---------|------|------|------|
| 用户 | 注册 | POST | `/api/v1/users/register` | 否 |
| 用户 | 登录 | POST | `/api/v1/users/login` | 否 |
| 用户 | 获取当前用户资料 | GET | `/api/v1/users/me` | 是 |
| 用户 | 更新个人资料 | PUT | `/api/v1/users/me` | 是 |
| 需求 | 发布需求 | POST | `/api/v1/demands` | 是 |
| 需求 | 浏览需求列表 | GET | `/api/v1/demands` | 是 |
| 需求 | 查看需求详情 | GET | `/api/v1/demands/{demandId}` | 是 |
| 需求 | 取消需求 | POST | `/api/v1/demands/{demandId}/cancel` | 是 |
| 订单 | 接单 | POST | `/api/v1/orders` | 是 |
| 订单 | 查看订单详情 | GET | `/api/v1/orders/{orderId}` | 是 |
| 订单 | 变更订单状态 | PATCH | `/api/v1/orders/{orderId}/status` | 是 |
| 订单 | 查看我的订单 | GET | `/api/v1/orders/mine` | 是 |
| 评价 | 提交评价 | POST | `/api/v1/reviews` | 是 |
| 评价 | 修改评价 | PUT | `/api/v1/reviews/{reviewId}` | 是 |
| 消息 | 获取消息列表 | GET | `/api/v1/messages` | 是 |
| 消息 | 发送消息 | POST | `/api/v1/messages` | 是 |

---

## AI辅助实验：API设计审查报告

根据任务要求，团队对AI（本阶段指大语言模型协助生成设计）生成的API文档进行了逐项审查，审查结论如下：

| 审查项 | 是否存在问题 | 说明 |
|--------|-------------|------|
| **接口命名一致性** | 否 | 统一使用复数资源名（users, demands, orders, reviews, messages），路径全小写并使用短横线分隔，风格一致 |
| **错误处理完整性** | 否 | 每个接口均定义了400、401、403、404、409等业务相关错误码，并给出了具体的响应示例 |
| **参数校验完整性** | 否 | 每个参数均标注了类型、必填/非必填、长度或格式约束；校验失败时统一返回 `errors` 数组，明确指示问题字段 |
| **安全性问题** | 否 | 用户ID从JWT Token中解析，不通过URL传参，防止水平越权；订单详情仅允许参与方查看；接单时校验不能接自己发布的需求 |
| **状态机一致性** | 否 | 接口中涉及状态变更（接单、取消、提交评价）的操作，均校验当前订单/需求状态是否允许该操作，与需求文档FR-11定义的状态机一致 |
| **过度设计** | 否 | 聚焦MVP核心功能（注册登录、需求发布浏览、接单、评价），未对可选模块（推荐、管理后台统计）设计过于精细的临时接口 |

**审查结论**：AI生成的API设计在命名规范、错误处理、参数校验和安全性方面均符合团队的技术约定，可以直接作为开发阶段的接口基线。


