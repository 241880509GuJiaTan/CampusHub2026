package com.campushub.controller;

import com.campushub.entity.Requirement;
import com.campushub.service.RequirementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/requirements")
public class RequirementController {

    @Autowired
    private RequirementService requirementService;

    // 发布需求（需要登录，这里用请求头 X-User-Id 模拟当前用户）
    @PostMapping
    public ResponseEntity<?> publish(@RequestBody Requirement requirement,
                                     @RequestHeader("X-User-Id") Long userId) {
        requirement.setPublisherId(userId);
        Requirement saved = requirementService.publish(requirement);
        return ResponseEntity.ok(Map.of("id", saved.getId(), "message", "需求发布成功"));
    }

    // 获取开放中的需求列表（分页、可选分类筛选）
    @GetMapping
    public ResponseEntity<Page<Requirement>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String category) {
        return ResponseEntity.ok(requirementService.getOpenRequirements(page, size, category));
    }

    // 获取需求详情
    @GetMapping("/{id}")
    public ResponseEntity<Requirement> detail(@PathVariable Long id) {
        return ResponseEntity.ok(requirementService.getRequirement(id));
    }

    // 接单（临时接口，后续订单流程会完善）
    @PostMapping("/{id}/accept")
    public ResponseEntity<?> accept(@PathVariable Long id,
                                    @RequestHeader("X-User-Id") Long userId) {
        Requirement req = requirementService.accept(id, userId);
        return ResponseEntity.ok(Map.of("status", req.getStatus()));
    }

    // 取消需求
    @DeleteMapping("/{id}")
    public ResponseEntity<?> cancel(@PathVariable Long id,
                                    @RequestHeader("X-User-Id") Long userId) {
        try {
            requirementService.cancel(id, userId);
            return ResponseEntity.ok(Map.of("message", "需求已取消"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}