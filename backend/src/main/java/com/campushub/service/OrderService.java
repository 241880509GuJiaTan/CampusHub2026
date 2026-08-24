package com.campushub.service;

import com.campushub.entity.Order;
import com.campushub.entity.Requirement;
import com.campushub.entity.User;
import com.campushub.repository.OrderRepository;
import com.campushub.repository.RequirementRepository;
import com.campushub.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.campushub.service.MessageService;

import java.util.List;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private RequirementRepository requirementRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MessageService messageService;

    // 接单：更新已有订单
    @Transactional
    public Order acceptOrder(Long requirementId, Long takerId) {
        Order order = orderRepository.findByRequirementId(requirementId)
                .orElseThrow(() -> new RuntimeException("订单不存在"));
        if (!"pending".equals(order.getStatus())) {
            throw new RuntimeException("订单已接单或已取消");
        }
        if (order.getPublisherId().equals(takerId)) {
            throw new RuntimeException("不能接自己的单");
        }
        order.setTakerId(takerId);
        order.setStatus("accepted");
        // 更新需求状态
        Requirement requirement = requirementRepository.findById(requirementId)
                .orElseThrow(() -> new RuntimeException("需求不存在"));
        requirement.setStatus("in_progress");
        requirement.setTakerId(takerId);
        requirementRepository.save(requirement);
        // 接单成功后，发送系统消息给发布者
        messageService.sendSystemMessage(order.getPublisherId(),
                "您的需求已被接单",
                "用户ID " + takerId + " 接单了您的需求，订单ID：" + order.getId(),
                order.getId());
        return orderRepository.save(order);
    }

    // 接单者确认完成
    @Transactional
    public Order confirmByTaker(Long orderId, Long takerId) {
        Order order = getOrderAndCheckPermission(orderId, takerId, "taker");
        if (!"accepted".equals(order.getStatus()) && !"in_progress".equals(order.getStatus())) {
            throw new RuntimeException("订单状态不正确");
        }
        order.setTakerConfirmed(true);
        if (order.getPublisherConfirmed() && order.getTakerConfirmed()) {
            completeOrder(order);
        } else {
            order.setStatus("in_progress");
        }
        return orderRepository.save(order);
    }

    @Transactional
    public Order cancelOrder(Long orderId, Long userId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("订单不存在"));
        // 检查权限：发布者或接单者可以取消
        if (!order.getPublisherId().equals(userId) && !order.getTakerId().equals(userId)) {
            throw new RuntimeException("无权取消此订单");
        }
        // 只能取消尚未完成的订单
        if ("completed".equals(order.getStatus())) {
            throw new RuntimeException("订单已完成，无法取消");
        }
        if ("cancelled".equals(order.getStatus())) {
            throw new RuntimeException("订单已取消");
        }
        // 扣除取消方信用分10分（取消方一定是当前用户）
        User canceller = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        int newCredit = canceller.getCreditScore() - 10;
        newCredit = Math.max(0, Math.min(200, newCredit));
        canceller.setCreditScore(newCredit);
        userRepository.save(canceller);

        // 更新订单状态
        order.setStatus("cancelled");
        // 更新需求状态
        Requirement requirement = requirementRepository.findById(order.getRequirementId())
                .orElseThrow(() -> new RuntimeException("需求不存在"));
        requirement.setStatus("cancelled");
        requirementRepository.save(requirement);

        return orderRepository.save(order);
    }

    // 发布者确认完成
    @Transactional
    public Order confirmByPublisher(Long orderId, Long publisherId) {
        Order order = getOrderAndCheckPermission(orderId, publisherId, "publisher");
        if (!"accepted".equals(order.getStatus()) && !"in_progress".equals(order.getStatus())) {
            throw new RuntimeException("订单状态不正确");
        }
        order.setPublisherConfirmed(true);
        if (order.getPublisherConfirmed() && order.getTakerConfirmed()) {
            completeOrder(order);
        } else {
            order.setStatus("in_progress");
        }
        return orderRepository.save(order);
    }

    // 订单完成，更新需求状态为 completed
    private void completeOrder(Order order) {
        order.setStatus("completed");
        Requirement requirement = requirementRepository.findById(order.getRequirementId())
                .orElseThrow(() -> new RuntimeException("需求不存在"));
        requirement.setStatus("completed");
        requirementRepository.save(requirement);
        messageService.sendSystemMessage(order.getPublisherId(),
                "订单已完成",
                "您发布的订单已完成",
                order.getId());
        messageService.sendSystemMessage(order.getTakerId(),
                "订单已完成",
                "您接单的订单已完成",
                order.getId());
    }

    // 评价订单（带信用分更新）
    @Transactional
    public Order rateOrder(Long orderId, Long userId, Integer rating, String comment, String role) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("订单不存在"));
        if (!"completed".equals(order.getStatus())) {
            throw new RuntimeException("订单未完成，不能评价");
        }
        Long targetUserId;
        if ("publisher".equals(role) && order.getPublisherId().equals(userId)) {
            // 发布者评价接单者
            order.setPublisherRating(rating);
            order.setPublisherComment(comment);
            targetUserId = order.getTakerId();
        } else if ("taker".equals(role) && order.getTakerId().equals(userId)) {
            // 接单者评价发布者
            order.setTakerRating(rating);
            order.setTakerComment(comment);
            targetUserId = order.getPublisherId();
        } else {
            throw new RuntimeException("无权评价");
        }
        order = orderRepository.save(order);

        // 更新被评价者的信用分
        updateCreditScoreByRating(targetUserId, rating);
        messageService.sendSystemMessage(targetUserId,
                "收到新评价",
                role + " 给您打出了 " + rating + " 星评价",
                orderId);

        return order;
    }

    private void updateCreditScoreByRating(Long userId, Integer rating) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        int delta;
        switch (rating) {
            case 5: delta = 5; break;
            case 4: delta = 3; break;
            case 3: delta = 1; break;
            case 2: delta = 0; break;
            case 1: delta = -5; break;
            default: delta = 0;
        }
        int newCredit = user.getCreditScore() + delta;
        newCredit = Math.max(0, Math.min(200, newCredit));
        user.setCreditScore(newCredit);
        userRepository.save(user);
    }

    // 获取订单详情（权限校验）
    public Order getOrder(Long orderId, Long userId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("订单不存在"));
        if (!order.getPublisherId().equals(userId) && !order.getTakerId().equals(userId)) {
            throw new RuntimeException("无权查看此订单");
        }
        return order;
    }

    // 查询我发布的订单
    public Page<Order> getMyPublishedOrders(Long publisherId, Pageable pageable) {
        return orderRepository.findByPublisherIdOrderByCreatedAtDesc(publisherId, pageable);
    }

    // 查询我接单的订单
    public Page<Order> getMyTakenOrders(Long takerId, Pageable pageable) {
        return orderRepository.findByTakerIdOrderByCreatedAtDesc(takerId, pageable);
    }

    // 辅助方法：校验用户身份
    private Order getOrderAndCheckPermission(Long orderId, Long userId, String role) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("订单不存在"));
        if ("publisher".equals(role) && !order.getPublisherId().equals(userId)) {
            throw new RuntimeException("无权操作");
        }
        if ("taker".equals(role) && !order.getTakerId().equals(userId)) {
            throw new RuntimeException("无权操作");
        }
        return order;
    }

    // 根据需求创建订单（发布时调用）
    @Transactional
    public Order createOrderFromRequirement(Requirement requirement) {
        Order order = new Order();
        order.setRequirementId(requirement.getId());
        order.setPublisherId(requirement.getPublisherId());
        order.setTakerId(null);               // 待接单
        order.setStatus("pending");           // 待接单状态
        order.setPublisherConfirmed(false);
        order.setTakerConfirmed(false);
        return orderRepository.save(order);
    }
}