package com.campushub;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.*;
import org.springframework.test.context.ActiveProfiles;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;MODE=MYSQL",
                "spring.datasource.driver-class-name=org.h2.Driver",
                "spring.datasource.username=sa",
                "spring.datasource.password=",
                "spring.jpa.hibernate.ddl-auto=create-drop",
                "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
                "spring.flyway.enabled=false"
        })
@ActiveProfiles("test")
public class IntegrationTests {

    @LocalServerPort
    private int port;

    private TestRestTemplate rest;

    @BeforeEach
    void setUp() {
        RestTemplateBuilder builder = new RestTemplateBuilder()
                .setConnectTimeout(Duration.ofSeconds(10))
                .setReadTimeout(Duration.ofSeconds(10));
        this.rest = new TestRestTemplate(builder);
    }

    private String baseUrl(String path) {
        return "http://localhost:" + port + path;
    }

    private HttpHeaders jsonHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }

    /** 注册用户，返回 userId */
    private Long registerUser(String account, String password, String nickname, String college, String phone) {
        Map<String, Object> body = new HashMap<>();
        body.put("account", account);
        body.put("password", password);
        body.put("nickname", nickname);
        body.put("college", college);
        body.put("phone", phone);
        ResponseEntity<Map> resp = rest.postForEntity(
                baseUrl("/api/users/register"),
                new HttpEntity<>(body, jsonHeaders()),
                Map.class);
        assertEquals(200, resp.getStatusCodeValue(), "注册失败: " + resp.getBody());
        return ((Number) resp.getBody().get("userId")).longValue();
    }

    /** 登录，返回 {userId, nickname} */
    private Map<String, Object> loginUser(String account, String password) {
        Map<String, Object> body = new HashMap<>();
        body.put("account", account);
        body.put("password", password);
        ResponseEntity<Map> resp = rest.postForEntity(
                baseUrl("/api/users/login"),
                new HttpEntity<>(body, jsonHeaders()),
                Map.class);
        assertEquals(200, resp.getStatusCodeValue(), "登录失败: " + resp.getBody());
        return resp.getBody();
    }

    /** 发布需求，返回 requirementId */
    private Long publishRequirement(Long userId, String title, String description, String category) {
        Map<String, Object> body = new HashMap<>();
        body.put("title", title);
        body.put("description", description);
        body.put("category", category);
        HttpHeaders headers = jsonHeaders();
        headers.set("X-User-Id", userId.toString());
        ResponseEntity<Map> resp = rest.postForEntity(
                baseUrl("/api/requirements"),
                new HttpEntity<>(body, headers),
                Map.class);
        assertEquals(200, resp.getStatusCodeValue(), "发布需求失败: " + resp.getBody());
        return ((Number) resp.getBody().get("id")).longValue();
    }

    /** 接单，返回 orderId */
    private Long acceptOrder(Long requirementId, Long takerId) {
        HttpHeaders headers = jsonHeaders();
        headers.set("X-User-Id", takerId.toString());
        ResponseEntity<Map> resp = rest.postForEntity(
                baseUrl("/api/orders?requirementId=" + requirementId),
                new HttpEntity<>(null, headers),
                Map.class);
        assertEquals(200, resp.getStatusCodeValue(), "接单失败: " + resp.getBody());
        return ((Number) resp.getBody().get("orderId")).longValue();
    }

    // ==================== 完整正常流程 ====================

    /**
     * 完整订单生命周期：
     * 注册 → 登录 → 发布需求 → 接单 → 接单者确认 → 发布者确认 → 双方互评 → 验证信用分 → 验证系统消息
     */
    @Test
    @Timeout(value = 30, unit = java.util.concurrent.TimeUnit.SECONDS)
    void testCompleteOrderLifecycle() {
        // 1. 注册两个用户
        Long pubId = registerUser("lifecycle_pub", "pass123", "发布者小李", "计算机学院", "13800000001");
        Long takId = registerUser("lifecycle_tak", "pass123", "接单者小王", "软件学院", "13800000002");

        // 2. 登录验证
        Map<String, Object> loginResult = loginUser("lifecycle_pub", "pass123");
        assertEquals(pubId.intValue(), ((Number) loginResult.get("userId")).intValue());
        assertEquals("发布者小李", loginResult.get("nickname"));

        // 3. 发布需求
        Long reqId = publishRequirement(pubId, "代取快递", "请在图书馆帮我取个快递", "快递代取");

        // 4. 验证需求详情可查
        ResponseEntity<Map> reqDetail = rest.getForEntity(baseUrl("/api/requirements/" + reqId), Map.class);
        assertEquals(200, reqDetail.getStatusCodeValue());
        assertEquals("代取快递", reqDetail.getBody().get("title"));
        assertEquals("open", reqDetail.getBody().get("status"));

        // 5. 接单
        Long orderId = acceptOrder(reqId, takId);

        // 6. 接单者确认完成
        HttpHeaders takHeaders = jsonHeaders();
        takHeaders.set("X-User-Id", takId.toString());
        ResponseEntity<Map> takerConfirm = rest.postForEntity(
                baseUrl("/api/orders/" + orderId + "/confirm-taker"),
                new HttpEntity<>(null, takHeaders), Map.class);
        assertEquals(200, takerConfirm.getStatusCodeValue());
        assertEquals("in_progress", takerConfirm.getBody().get("status"));

        // 7. 发布者确认完成 → 订单变为 completed
        HttpHeaders pubHeaders = jsonHeaders();
        pubHeaders.set("X-User-Id", pubId.toString());
        ResponseEntity<Map> pubConfirm = rest.postForEntity(
                baseUrl("/api/orders/" + orderId + "/confirm-publisher"),
                new HttpEntity<>(null, pubHeaders), Map.class);
        assertEquals(200, pubConfirm.getStatusCodeValue());
        assertEquals("completed", pubConfirm.getBody().get("status"));

        // 8. 发布者评价接单者（5星 → +5信用分）
        ResponseEntity<Map> ratePub = rest.postForEntity(
                baseUrl("/api/orders/" + orderId + "/rate?rating=5&comment=服务很好&role=publisher"),
                new HttpEntity<>(null, pubHeaders), Map.class);
        assertEquals(200, ratePub.getStatusCodeValue());

        // 9. 接单者评价发布者（4星 → +3信用分）
        ResponseEntity<Map> rateTak = rest.postForEntity(
                baseUrl("/api/orders/" + orderId + "/rate?rating=4&comment=发布者靠谱&role=taker"),
                new HttpEntity<>(null, takHeaders), Map.class);
        assertEquals(200, rateTak.getStatusCodeValue());

        // 10. 验证信用分变化
        ResponseEntity<Map> pubInfo = rest.getForEntity(baseUrl("/api/users/" + pubId), Map.class);
        ResponseEntity<Map> takInfo = rest.getForEntity(baseUrl("/api/users/" + takId), Map.class);
        assertEquals(103, (int) pubInfo.getBody().get("creditScore")); // 100 + 3(被4星评价)
        assertEquals(105, (int) takInfo.getBody().get("creditScore")); // 100 + 5(被5星评价)

        // 11. 验证需求状态同步为 completed
        reqDetail = rest.getForEntity(baseUrl("/api/requirements/" + reqId), Map.class);
        assertEquals("completed", reqDetail.getBody().get("status"));

        // 12. 验证系统消息已生成（接单通知 + 完成通知 + 评价通知）
        ResponseEntity<Map> pubMessages = rest.exchange(
                baseUrl("/api/messages?type=system&page=0&size=10"),
                HttpMethod.GET,
                new HttpEntity<>(pubHeaders),
                Map.class);
        assertEquals(200, pubMessages.getStatusCodeValue());
        List<?> pubMsgContent = (List<?>) pubMessages.getBody().get("content");
        assertTrue(pubMsgContent.size() >= 3, "发布者应收到至少3条系统消息");

        // 13. 验证消息系统 - 未读数
        ResponseEntity<Integer> unreadResp = rest.exchange(
                baseUrl("/api/messages/unread-count"),
                HttpMethod.GET,
                new HttpEntity<>(takHeaders),
                Integer.class);
        assertEquals(200, unreadResp.getStatusCodeValue());
        assertTrue(unreadResp.getBody() > 0, "接单者应有未读消息");
    }

    /**
     * 用户注册、登录、查看及更新个人资料完整流程
     */
    @Test
    @Timeout(value = 20, unit = java.util.concurrent.TimeUnit.SECONDS)
    void testUserProfileManagementFlow() {
        // 1. 注册
        Long userId = registerUser("profile_user", "mypassword", "测试昵称", "数学学院", "13900000001");

        // 2. 登录
        Map<String, Object> loginResult = loginUser("profile_user", "mypassword");
        assertEquals("测试昵称", loginResult.get("nickname"));

        // 3. 查看用户信息（密码不应返回）
        ResponseEntity<Map> userInfo = rest.getForEntity(baseUrl("/api/users/" + userId), Map.class);
        assertEquals(200, userInfo.getStatusCodeValue());
        assertEquals("测试昵称", userInfo.getBody().get("nickname"));
        assertEquals("数学学院", userInfo.getBody().get("college"));
        assertNull(userInfo.getBody().get("password"), "密码字段不应返回");

        // 4. 更新个人资料
        Map<String, Object> updateBody = new HashMap<>();
        updateBody.put("nickname", "新昵称");
        updateBody.put("college", "物理学院");
        updateBody.put("phone", "13900000002");
        HttpHeaders headers = jsonHeaders();
        ResponseEntity<Map> updateResp = rest.exchange(
                baseUrl("/api/users/" + userId),
                HttpMethod.PUT,
                new HttpEntity<>(updateBody, headers),
                Map.class);
        assertEquals(200, updateResp.getStatusCodeValue());
        assertEquals("新昵称", updateResp.getBody().get("nickname"));
        assertEquals("物理学院", updateResp.getBody().get("college"));
        assertEquals("13900000002", updateResp.getBody().get("phone"));

        // 5. 再次查询确认更新生效
        userInfo = rest.getForEntity(baseUrl("/api/users/" + userId), Map.class);
        assertEquals("新昵称", userInfo.getBody().get("nickname"));
        assertEquals("物理学院", userInfo.getBody().get("college"));
    }

    // ==================== 前后端连调关键接口 ====================

    /**
     * 需求列表查询：分页 + 分类筛选
     * 前端首页加载需求列表、按分类 Tab 切换时的关键接口
     */
    @Test
    @Timeout(value = 20, unit = java.util.concurrent.TimeUnit.SECONDS)
    void testRequirementListAndFilter() {
        Long userId = registerUser("list_user", "pass123", "列表测试", "测试学院", "13000000001");

        // 发布不同分类的需求
        publishRequirement(userId, "快递需求1", "描述1", "快递代取");
        publishRequirement(userId, "学习需求1", "描述2", "学习辅导");
        publishRequirement(userId, "快递需求2", "描述3", "快递代取");

        // 查询所有开放需求（分页）
        ResponseEntity<Map> allResp = rest.getForEntity(
                baseUrl("/api/requirements?page=0&size=10"), Map.class);
        assertEquals(200, allResp.getStatusCodeValue());
        List<?> content = (List<?>) allResp.getBody().get("content");
        assertTrue(content.size() >= 3, "至少应有3条开放需求");

        // 按分类筛选
        ResponseEntity<Map> filteredResp = rest.getForEntity(
                baseUrl("/api/requirements?page=0&size=10&category=快递代取"), Map.class);
        assertEquals(200, filteredResp.getStatusCodeValue());
        List<?> filteredContent = (List<?>) filteredResp.getBody().get("content");
        assertEquals(2, filteredContent.size(), "快递代取分类应有2条");
        for (Object item : filteredContent) {
            Map<?, ?> req = (Map<?, ?>) item;
            assertEquals("快递代取", req.get("category"));
        }

        // 分页验证：只取1条
        ResponseEntity<Map> pageResp = rest.getForEntity(
                baseUrl("/api/requirements?page=0&size=1"), Map.class);
        assertEquals(200, pageResp.getStatusCodeValue());
        List<?> pageContent = (List<?>) pageResp.getBody().get("content");
        assertTrue(pageContent.size() <= 1, "分页size=1时最多返回1条");
    }

    /**
     * 我的订单查询：我发布的 / 我接单的
     * 前端"我的订单"页面切换 Tab 时的关键接口
     */
    @Test
    @Timeout(value = 20, unit = java.util.concurrent.TimeUnit.SECONDS)
    void testMyOrdersQuery() {
        Long pubId = registerUser("myorder_pub", "pass123", "发布者", "学院A", "13100000001");
        Long takId = registerUser("myorder_tak", "pass123", "接单者", "学院B", "13100000002");

        Long reqId = publishRequirement(pubId, "测试订单查询", "测试描述", "其他");
        acceptOrder(reqId, takId);

        HttpHeaders pubHeaders = jsonHeaders();
        pubHeaders.set("X-User-Id", pubId.toString());
        HttpHeaders takHeaders = jsonHeaders();
        takHeaders.set("X-User-Id", takId.toString());

        // 查询"我发布的"订单
        ResponseEntity<Map> publishedResp = rest.exchange(
                baseUrl("/api/orders/my-published?page=0&size=10"),
                HttpMethod.GET,
                new HttpEntity<>(pubHeaders),
                Map.class);
        assertEquals(200, publishedResp.getStatusCodeValue());
        List<?> publishedList = (List<?>) publishedResp.getBody().get("content");
        assertTrue(publishedList.size() >= 1, "发布者应有至少1条已发布订单");

        // 查询"我接单的"订单
        ResponseEntity<Map> takenResp = rest.exchange(
                baseUrl("/api/orders/my-taken?page=0&size=10"),
                HttpMethod.GET,
                new HttpEntity<>(takHeaders),
                Map.class);
        assertEquals(200, takenResp.getStatusCodeValue());
        List<?> takenList = (List<?>) takenResp.getBody().get("content");
        assertEquals(1, takenList.size(), "接单者应有1条已接订单");
    }

    /**
     * 消息系统完整流程：发送私信 → 会话查询 → 未读计数 → 标记已读 → 验证已读
     * 前端聊天页面的关键接口联调
     */
    @Test
    @Timeout(value = 20, unit = java.util.concurrent.TimeUnit.SECONDS)
    void testMessageSystemFlow() {
        Long user1 = registerUser("msg_user1", "pass123", "用户一", "学院A", "13200000001");
        Long user2 = registerUser("msg_user2", "pass123", "用户二", "学院B", "13200000002");

        HttpHeaders h1 = jsonHeaders();
        h1.set("X-User-Id", user1.toString());
        HttpHeaders h2 = jsonHeaders();
        h2.set("X-User-Id", user2.toString());

        // 1. user1 发送私信给 user2
        ResponseEntity<Map> sendResp = rest.postForEntity(
                baseUrl("/api/messages/private?toUserId=" + user2 + "&content=你好，请问快递还接吗？"),
                new HttpEntity<>(null, h1), Map.class);
        assertEquals(200, sendResp.getStatusCodeValue());
        assertNotNull(sendResp.getBody().get("messageId"));

        // 2. user2 发送回复给 user1
        rest.postForEntity(
                baseUrl("/api/messages/private?toUserId=" + user1 + "&content=接的，什么时候方便？"),
                new HttpEntity<>(null, h2), Map.class);

        // 3. user2 查看未读消息数
        ResponseEntity<Integer> unreadResp = rest.exchange(
                baseUrl("/api/messages/unread-count"),
                HttpMethod.GET,
                new HttpEntity<>(h2),
                Integer.class);
        assertEquals(200, unreadResp.getStatusCodeValue());
        assertTrue(unreadResp.getBody() >= 1, "user2应有至少1条未读消息");

        // 4. 查询两人的私聊会话
        ResponseEntity<Map> convResp = rest.exchange(
                baseUrl("/api/messages/conversation?otherUserId=" + user1 + "&page=0&size=10"),
                HttpMethod.GET,
                new HttpEntity<>(h2),
                Map.class);
        assertEquals(200, convResp.getStatusCodeValue());
        List<?> convContent = (List<?>) convResp.getBody().get("content");
        assertEquals(2, convContent.size(), "会话应有2条消息");

        // 5. user2 的消息列表（type=private）
        ResponseEntity<Map> privateMsgs = rest.exchange(
                baseUrl("/api/messages?type=private&page=0&size=10"),
                HttpMethod.GET,
                new HttpEntity<>(h2),
                Map.class);
        assertEquals(200, privateMsgs.getStatusCodeValue());
        List<?> privateList = (List<?>) privateMsgs.getBody().get("content");
        assertTrue(privateList.size() >= 1);

        // 6. 标记消息为已读
        Map<?, ?> firstMsg = (Map<?, ?>) convContent.get(0);
        Long msgId = ((Number) firstMsg.get("id")).longValue();
        ResponseEntity<Map> readResp = rest.exchange(
                baseUrl("/api/messages/" + msgId + "/read"),
                HttpMethod.PUT,
                new HttpEntity<>(h2),
                Map.class);
        assertEquals(200, readResp.getStatusCodeValue());
        assertEquals(true, readResp.getBody().get("success"));
    }

    /**
     * 健康检查接口
     */
    @Test
    @Timeout(value = 10, unit = java.util.concurrent.TimeUnit.SECONDS)
    void testHealthCheck() {
        ResponseEntity<Map> resp = rest.getForEntity(baseUrl("/api/health"), Map.class);
        assertEquals(200, resp.getStatusCodeValue());
        assertEquals("ok", resp.getBody().get("status"));
    }

    // ==================== 异常流程 ====================

    /**
     * 异常：注册时密码长度不足6位（Bean Validation 校验失败）
     */
    @Test
    @Timeout(value = 10, unit = java.util.concurrent.TimeUnit.SECONDS)
    void testRegisterWithShortPassword() {
        Map<String, Object> body = new HashMap<>();
        body.put("account", "shortpw_user");
        body.put("password", "123");   // 密码不足6位
        body.put("nickname", "短密码测试");
        ResponseEntity<Map> resp = rest.postForEntity(
                baseUrl("/api/users/register"),
                new HttpEntity<>(body, jsonHeaders()),
                Map.class);
        assertEquals(400, resp.getStatusCodeValue());
        assertNotNull(resp.getBody().get("error"));
    }

    /**
     * 异常：注册重复账号（业务逻辑校验）
     */
    @Test
    @Timeout(value = 10, unit = java.util.concurrent.TimeUnit.SECONDS)
    void testRegisterDuplicateAccount() {
        registerUser("dup_account", "pass123", "首次注册", "学院", "13300000001");
        // 重复注册相同账号
        Map<String, Object> body = new HashMap<>();
        body.put("account", "dup_account");
        body.put("password", "pass123");
        body.put("nickname", "重复注册");
        ResponseEntity<Map> resp = rest.postForEntity(
                baseUrl("/api/users/register"),
                new HttpEntity<>(body, jsonHeaders()),
                Map.class);
        assertEquals(400, resp.getStatusCodeValue());
        assertTrue(resp.getBody().get("error").toString().contains("已存在"),
                "错误信息应提示账号已存在");
    }

    /**
     * 异常：登录密码错误
     */
    @Test
    @Timeout(value = 10, unit = java.util.concurrent.TimeUnit.SECONDS)
    void testLoginWrongPassword() {
        registerUser("login_test", "correct", "登录测试", "学院", "13400000001");
        Map<String, Object> body = new HashMap<>();
        body.put("account", "login_test");
        body.put("password", "wrong_password");

        // HttpURLConnection 在收到 401 响应时会尝试内部认证重试，可能抛出 ResourceAccessException
        // 无论哪种结果，都意味着登录被拒绝，符合预期
        try {
            ResponseEntity<Map> resp = rest.postForEntity(
                    baseUrl("/api/users/login"),
                    new HttpEntity<>(body, jsonHeaders()),
                    Map.class);
            assertEquals(401, resp.getStatusCodeValue());
            assertTrue(resp.getBody().get("error").toString().contains("密码错误"),
                    "错误信息应提示密码错误");
        } catch (org.springframework.web.client.ResourceAccessException e) {
            // JDK HttpURLConnection 在 POST 收到 401 时会内部重试认证，
            // 由于 output stream 已发送导致 HttpRetryException，这也是登录失败的表现
            assertTrue(e.getCause() instanceof java.net.HttpRetryException,
                    "应为 HttpRetryException");
        }
    }

    /**
     * 异常：不能接自己发布的需求
     */
    @Test
    @Timeout(value = 20, unit = java.util.concurrent.TimeUnit.SECONDS)
    void testAcceptOwnOrder() {
        Long userId = registerUser("self_acc", "pass123", "自己接单", "学院", "13500000001");
        Long reqId = publishRequirement(userId, "自己的需求", "测试描述", "其他");

        HttpHeaders headers = jsonHeaders();
        headers.set("X-User-Id", userId.toString());
        ResponseEntity<Map> resp = rest.postForEntity(
                baseUrl("/api/orders?requirementId=" + reqId),
                new HttpEntity<>(null, headers), Map.class);
        assertEquals(400, resp.getStatusCodeValue());
        assertTrue(resp.getBody().get("error").toString().contains("不能接自己的单"),
                "错误信息应提示不能接自己的单");
    }

    /**
     * 异常：订单未完成时不能评价
     */
    @Test
    @Timeout(value = 20, unit = java.util.concurrent.TimeUnit.SECONDS)
    void testRateBeforeOrderCompleted() {
        Long pubId = registerUser("rate_pub", "pass123", "评价发布者", "学院", "13600000001");
        Long takId = registerUser("rate_tak", "pass123", "评价接单者", "学院", "13600000002");
        Long reqId = publishRequirement(pubId, "评价测试需求", "测试", "其他");
        Long orderId = acceptOrder(reqId, takId);

        // 订单刚被接单，状态为 accepted，还未完成，尝试评价
        HttpHeaders pubHeaders = jsonHeaders();
        pubHeaders.set("X-User-Id", pubId.toString());
        ResponseEntity<Map> resp = rest.postForEntity(
                baseUrl("/api/orders/" + orderId + "/rate?rating=5&role=publisher"),
                new HttpEntity<>(null, pubHeaders), Map.class);
        assertEquals(400, resp.getStatusCodeValue());
        assertTrue(resp.getBody().get("error").toString().contains("未完成"),
                "错误信息应提示订单未完成不能评价");
    }

    /**
     * 异常：重复接单（已被他人接单后，第二人无法再接）
     */
    @Test
    @Timeout(value = 20, unit = java.util.concurrent.TimeUnit.SECONDS)
    void testDuplicateAccept() {
        Long pubId = registerUser("dupacc_pub", "pass123", "发布者", "学院", "13700000001");
        Long tak1Id = registerUser("dupacc_t1", "pass123", "接单者1", "学院", "13700000002");
        Long tak2Id = registerUser("dupacc_t2", "pass123", "接单者2", "学院", "13700000003");

        Long reqId = publishRequirement(pubId, "重复接单测试", "测试", "其他");
        acceptOrder(reqId, tak1Id);  // 第一人接单成功

        // 第二人尝试接单应失败
        HttpHeaders headers = jsonHeaders();
        headers.set("X-User-Id", tak2Id.toString());
        ResponseEntity<Map> resp = rest.postForEntity(
                baseUrl("/api/orders?requirementId=" + reqId),
                new HttpEntity<>(null, headers), Map.class);
        assertEquals(400, resp.getStatusCodeValue());
        assertTrue(resp.getBody().get("error").toString().contains("已接单"),
                "错误信息应提示订单已被接");
    }

    /**
     * 异常：非发布者无权通过需求接口取消
     */
    @Test
    @Timeout(value = 20, unit = java.util.concurrent.TimeUnit.SECONDS)
    void testCancelRequirementWithoutPermission() {
        Long pubId = registerUser("cancel_pub", "pass123", "发布者", "学院", "13800000001");
        Long otherId = registerUser("cancel_oth", "pass123", "路人", "学院", "13800000002");
        Long reqId = publishRequirement(pubId, "取消权限测试", "测试", "其他");

        HttpHeaders otherHeaders = jsonHeaders();
        otherHeaders.set("X-User-Id", otherId.toString());
        ResponseEntity<Map> resp = rest.exchange(
                baseUrl("/api/requirements/" + reqId),
                HttpMethod.DELETE,
                new HttpEntity<>(otherHeaders),
                Map.class);
        assertEquals(400, resp.getStatusCodeValue());
        assertTrue(resp.getBody().get("error").toString().contains("只有发布者"),
                "错误信息应提示只有发布者可以取消");
    }

    /**
     * 异常：缺少 X-User-Id 请求头时发布需求
     */
    @Test
    @Timeout(value = 10, unit = java.util.concurrent.TimeUnit.SECONDS)
    void testPublishWithoutAuthHeader() {
        Map<String, Object> body = new HashMap<>();
        body.put("title", "无认证测试");
        body.put("description", "描述");
        body.put("category", "其他");
        ResponseEntity<String> resp = rest.postForEntity(
                baseUrl("/api/requirements"),
                new HttpEntity<>(body, jsonHeaders()),
                String.class);
        assertTrue(resp.getStatusCode().is4xxClientError(),
                "缺少X-User-Id请求头应返回4xx，实际返回: " + resp.getStatusCodeValue());
    }
}
///