package com.campushub.controller;

import com.campushub.entity.Order;
import com.campushub.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    // 接单（创建订单）
    @PostMapping
    public ResponseEntity<?> createOrder(@RequestParam Long requirementId,
                                         @RequestHeader("X-User-Id") Long userId) {
        try {
            Order order = orderService.acceptOrder(requirementId, userId);
            return ResponseEntity.ok(Map.of("orderId", order.getId(), "message", "接单成功"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // 接单者确认完成
    @PostMapping("/{orderId}/confirm-taker")
    public ResponseEntity<?> confirmByTaker(@PathVariable Long orderId,
                                            @RequestHeader("X-User-Id") Long userId) {
        try {
            Order order = orderService.confirmByTaker(orderId, userId);
            return ResponseEntity.ok(Map.of("status", order.getStatus()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // 发布者确认完成
    @PostMapping("/{orderId}/confirm-publisher")
    public ResponseEntity<?> confirmByPublisher(@PathVariable Long orderId,
                                                @RequestHeader("X-User-Id") Long userId) {
        try {
            Order order = orderService.confirmByPublisher(orderId, userId);
            return ResponseEntity.ok(Map.of("status", order.getStatus()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // 评价订单
    @PostMapping("/{orderId}/rate")
    public ResponseEntity<?> rateOrder(@PathVariable Long orderId,
                                       @RequestHeader("X-User-Id") Long userId,
                                       @RequestParam Integer rating,
                                       @RequestParam(required = false) String comment,
                                       @RequestParam String role) { // role: publisher or taker
        try {
            Order order = orderService.rateOrder(orderId, userId, rating, comment, role);
            return ResponseEntity.ok(Map.of("message", "评价成功"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // 查询我发布的订单（分页）
    @GetMapping("/my-published")
    public ResponseEntity<Page<Order>> getMyPublishedOrders(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<Order> orders = orderService.getMyPublishedOrders(userId, PageRequest.of(page, size));
        return ResponseEntity.ok(orders);
    }

    // 查询我接单的订单（分页）
    @GetMapping("/my-taken")
    public ResponseEntity<Page<Order>> getMyTakenOrders(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<Order> orders = orderService.getMyTakenOrders(userId, PageRequest.of(page, size));
        return ResponseEntity.ok(orders);
    }

    @PostMapping("/{orderId}/cancel")
    public ResponseEntity<?> cancelOrder(@PathVariable Long orderId,
                                         @RequestHeader("X-User-Id") Long userId) {
        try {
            Order order = orderService.cancelOrder(orderId, userId);
            return ResponseEntity.ok(Map.of("status", order.getStatus(), "message", "订单已取消"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}