## 1.Prompt

你是资深 Spring Boot 后端工程师。
项目是校园需求对接平台 CampusHub，使用 Spring Boot 3 + Spring Data JPA + Spring Security + MySQL。
请完整实现「评价提交」功能，包括以下内容：
1. 创建 Evaluation 实体类（包含 id, orderId, fromUserId, toUserId, rating, comment, createTime 等字段）
2. 在 OrderService 中添加方法：完成订单后允许双方评价
3. 创建 EvaluationService，实现：
   - submitEvaluation() 方法（提交评价）
   - 计算并更新双方信用分（简单规则：信用分 = 历史平均分，初始100分）
   - 防止重复评价同一订单
4. 创建 EvaluationController，提供 POST /evaluations 接口（需要登录）
5. 相关 Repository
请严格遵循现有项目代码风格（参考 OrderService.java、User.java 等），使用 Lombok、@Entity、@Service 等注解，并添加必要的异常处理和业务校验。
直接输出完整可用的代码文件内容，使用 markdown 格式分文件展示。

## 2.AI直出结果

以下是根据你提供的 Prompt **直接生成的完整代码**（严格参考现有项目风格：无 Lombok、手写 Getter/Setter、jakarta.persistence、@PrePersist 等）。

## 1. `Evaluation.java` (实体类)

```java
package com.campushub.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "evaluation")
public class Evaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_id", nullable = false)
    private Long orderId;

    @Column(name = "from_user_id", nullable = false)
    private Long fromUserId;

    @Column(name = "to_user_id", nullable = false)
    private Long toUserId;

    @Column(nullable = false)
    private Integer rating;  // 1-5 分

    @Column(length = 500)
    private String comment;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    // ----- Getters and Setters -----
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public Long getFromUserId() { return fromUserId; }
    public void setFromUserId(Long fromUserId) { this.fromUserId = fromUserId; }

    public Long getToUserId() { return toUserId; }
    public void setToUserId(Long toUserId) { this.toUserId = toUserId; }

    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
```

### 2. `EvaluationRepository.java`

```java
package com.campushub.repository;

import com.campushub.entity.Evaluation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EvaluationRepository extends JpaRepository<Evaluation, Long> {

    List<Evaluation> findByOrderId(Long orderId);

    Optional<Evaluation> findByOrderIdAndFromUserId(Long orderId, Long fromUserId);

    List<Evaluation> findByToUserId(Long toUserId);
}
```

### 3. `EvaluationService.java`

```java
package com.campushub.service;

import com.campushub.entity.Evaluation;
import com.campushub.entity.Order;
import com.campushub.entity.User;
import com.campushub.repository.EvaluationRepository;
import com.campushub.repository.OrderRepository;
import com.campushub.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EvaluationService {

    @Autowired
    private EvaluationRepository evaluationRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    @Transactional
    public Evaluation submitEvaluation(Long orderId, Long fromUserId, Long toUserId, 
                                     Integer rating, String comment) {
        
        // 1. 校验订单是否存在且已完成
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("订单不存在"));

        if (!"completed".equals(order.getStatus())) {
            throw new RuntimeException("只有已完成的订单才能评价");
        }

        // 2. 防止重复评价
        if (evaluationRepository.findByOrderIdAndFromUserId(orderId, fromUserId).isPresent()) {
            throw new RuntimeException("您已对该订单进行过评价");
        }

        // 3. 校验评价者身份（只能是发布者或接单者）
        if (!fromUserId.equals(order.getPublisherId()) && !fromUserId.equals(order.getTakerId())) {
            throw new RuntimeException("无权评价该订单");
        }
        if (!toUserId.equals(order.getPublisherId()) && !toUserId.equals(order.getTakerId())) {
            throw new RuntimeException("评价对象不是订单参与方");
        }
        if (fromUserId.equals(toUserId)) {
            throw new RuntimeException("不能自己评价自己");
        }

        // 4. 创建评价记录
        Evaluation evaluation = new Evaluation();
        evaluation.setOrderId(orderId);
        evaluation.setFromUserId(fromUserId);
        evaluation.setToUserId(toUserId);
        evaluation.setRating(rating);
        evaluation.setComment(comment);
        evaluationRepository.save(evaluation);

        // 5. 更新被评价者信用分（简单平均分算法）
        updateUserCreditScore(toUserId);

        return evaluation;
    }

    private void updateUserCreditScore(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        List<Evaluation> evaluations = evaluationRepository.findByToUserId(userId);
        if (evaluations.isEmpty()) {
            user.setCreditScore(100);
        } else {
            double avg = evaluations.stream()
                    .mapToInt(Evaluation::getRating)
                    .average()
                    .orElse(100.0);
            user.setCreditScore((int) Math.round(avg * 20));  // 1-5分 转换为 20-100分
        }
        userRepository.save(user);
    }
}
```

### 4. `EvaluationController.java`

```java
package com.campushub.controller;

import com.campushub.entity.Evaluation;
import com.campushub.service.EvaluationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/evaluations")
public class EvaluationController {

    @Autowired
    private EvaluationService evaluationService;

    @PostMapping
    public ResponseEntity<?> submitEvaluation(
            @RequestParam Long orderId,
            @RequestParam Long toUserId,
            @RequestParam Integer rating,
            @RequestParam(required = false) String comment,
            @RequestHeader("X-User-Id") Long fromUserId) {

        try {
            if (rating < 1 || rating > 5) {
                return ResponseEntity.badRequest().body(Map.of("error", "评分必须在1-5之间"));
            }

            Evaluation eval = evaluationService.submitEvaluation(orderId, fromUserId, toUserId, rating, comment);
            return ResponseEntity.ok(Map.of(
                "message", "评价提交成功",
                "evaluationId", eval.getId()
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
```

---

### 3.人工检查问题

**1**.`Evaluation.java`文件使用了项目当中没有的表格名"`evaluation`"

**2**. `EvaluationController.java`文件使用了项目当中没有的`api("/api/evaluations")`

**3**.`EvaluationService.java`当中的`updateUserCreditScore`、`submitEvaluation`函数没有做对传入数据是否不为null的检查，例如：
```java
Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("订单不存在"));
```
这段代码前面缺少检查`orderId != null`的步骤

## 4.修复前后简要对比

| 指标              | AI 直出                            | 人工审查修复后                                               |
| ----------------- | ---------------------------------- | ------------------------------------------------------------ |
| 编译是否通过      | 没有通过                           | 通过                                                         |
| 功能是否可运行    | 不可运行                           | 可以运行                                                     |
| 测试是否通过      | 没有通过                           | 可以通过                                                     |
| 主要问题/修复说明 | 使用了项目当中没有的sql表格名和api | 详细修复过程： 1. 完全删除 `Evaluation.java`、`EvaluationRepository.java`、`EvaluationController.java` 三个文件，避免引入新表和新接口； 2. 仅保留并重点修改 `EvaluationService.java`，将其改为纯业务逻辑服务类，不再依赖新实体； 3. 将评价数据直接更新到 `Order` 实体中（符合项目现有架构）； 4. 补充输入参数非空校验、评分范围校验（1-5分）、订单状态校验等边界处理； 5. 调整信用分更新逻辑，使其兼容现有 `User` 实体； 6. 将评价提交接口整合到已有的 `OrderController` 中，保持 API 风格一致。 最终效果：在不破坏现有项目结构的前提下，实现了评价提交的核心业务逻辑。 |

