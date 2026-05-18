package com.campushub.repository;

import com.campushub.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {
    Optional<Order> findByRequirementId(Long requirementId);
    Page<Order> findByPublisherIdOrderByCreatedAtDesc(Long publisherId, Pageable pageable);
    Page<Order> findByTakerIdOrderByCreatedAtDesc(Long takerId, Pageable pageable);
    List<Order> findByStatus(String status);
    List<Order> findByTakerIdAndTakerRatingIsNotNull(Long takerId);
    List<Order> findByPublisherIdAndPublisherRatingIsNotNull(Long publisherId);
}