package com.campushub.repository;

import com.campushub.entity.Requirement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RequirementRepository extends JpaRepository<Requirement, Long> {
    // 查询开放中的需求（按时间倒序）
    Page<Requirement> findByStatusOrderByCreatedAtDesc(String status, Pageable pageable);
    // 查询指定分类且开放中的需求
    Page<Requirement> findByCategoryAndStatusOrderByCreatedAtDesc(String category, String status, Pageable pageable);
    // 查询用户发布的需求
    Page<Requirement> findByPublisherIdOrderByCreatedAtDesc(Long publisherId, Pageable pageable);
}