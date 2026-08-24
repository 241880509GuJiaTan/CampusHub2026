package com.campushub.service;

import com.campushub.entity.Order;
import com.campushub.entity.Requirement;
import com.campushub.repository.OrderRepository;
import com.campushub.repository.RequirementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RequirementService {

    @Autowired
    private RequirementRepository requirementRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderService orderService;   // 新增



    // 发布需求：同时创建订单
    @Transactional
    public Requirement publish(Requirement requirement) {
        requirement.setId(null);
        requirement.setStatus("open");
        requirement.setTakerId(null);
        Requirement saved = requirementRepository.save(requirement);
        // 自动创建一个订单（待接单状态）
        orderService.createOrderFromRequirement(saved);
        return saved;
    }


    // 分页查询开放中的需求（可选分类筛选）
    public Page<Requirement> getOpenRequirements(int page, int size, String category) {
        Pageable pageable = PageRequest.of(page, size);
        if (category != null && !category.isEmpty()) {
            return requirementRepository.findByCategoryAndStatusOrderByCreatedAtDesc(category, "open", pageable);
        } else {
            return requirementRepository.findByStatusOrderByCreatedAtDesc("open", pageable);
        }
    }

    // 获取单个需求详情
    public Requirement getRequirement(Long id) {
        return requirementRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("需求不存在"));
    }

    // 接单（后续订单模块会用到，先预留）
    public Requirement accept(Long id, Long takerId) {
        Requirement req = getRequirement(id);
        if (!"open".equals(req.getStatus())) {
            throw new RuntimeException("需求已被接单或已完成");
        }
        req.setStatus("in_progress");
        req.setTakerId(takerId);
        return requirementRepository.save(req);
    }

    // 完成需求（后续使用）
    public Requirement complete(Long id, Long userId) {
        Requirement req = getRequirement(id);
        if (!"in_progress".equals(req.getStatus())) {
            throw new RuntimeException("需求状态不正确");
        }
        if (!req.getPublisherId().equals(userId) && !req.getTakerId().equals(userId)) {
            throw new RuntimeException("无权限完成此需求");
        }
        req.setStatus("completed");
        return requirementRepository.save(req);
    }

    // 取消需求
    public void cancel(Long requirementId, Long userId) {
        Requirement requirement = requirementRepository.findById(requirementId)
                .orElseThrow(() -> new RuntimeException("需求不存在"));
        if (!requirement.getPublisherId().equals(userId)) {
            throw new RuntimeException("只有发布者可以取消需求");
        }
        // 检查关联订单
        Order order = orderRepository.findByRequirementId(requirementId).orElse(null);
        if (order != null) {
            // 如果订单已存在（包括pending、accepted、in_progress），则调用订单取消逻辑
            // 注意：如果订单状态已经是 completed 或 cancelled，不能取消
            if ("completed".equals(order.getStatus())) {
                throw new RuntimeException("订单已完成，无法取消");
            }
            // 调用 OrderService 的取消订单方法（需要实现）
            orderService.cancelOrder(order.getId(), userId);
        } else {
            // 没有订单（理论上发布时就会创建订单，但为了安全），只修改需求状态
            requirement.setStatus("cancelled");
            requirementRepository.save(requirement);
        }
    }
}