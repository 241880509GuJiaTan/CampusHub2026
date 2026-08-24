package com.campushub.service;

import com.campushub.entity.Requirement;
import com.campushub.repository.OrderRepository;
import com.campushub.repository.RequirementRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RequirementServiceTest {

    @Mock
    private RequirementRepository requirementRepository;

    @Mock
    private OrderRepository orderRepository;  // 新增

    @Mock
    private OrderService orderService;

    @InjectMocks
    private RequirementService requirementService;

    @Test
    void publish_savesRequirement_and_createsOrder() {
        Requirement req = new Requirement();
        req.setTitle("t"); req.setDescription("d"); req.setCategory("c"); req.setPublisherId(3L);

        when(requirementRepository.save(any(Requirement.class))).thenAnswer(i -> {
            Requirement r = i.getArgument(0);
            r.setId(11L);
            return r;
        });

        Requirement saved = requirementService.publish(req);
        assertEquals(11L, saved.getId());
        assertEquals("open", saved.getStatus());
        assertNull(saved.getTakerId());
        verify(orderService).createOrderFromRequirement(saved);
    }

    @Test
    void getOpenRequirements_delegatesToRepository() {
        Requirement r = new Requirement(); r.setId(1L);
        Page<Requirement> page = new PageImpl<>(List.of(r));
        when(requirementRepository.findByStatusOrderByCreatedAtDesc(eq("open"), any())).thenReturn(page);

        Page<Requirement> res = requirementService.getOpenRequirements(0, 10, null);
        assertEquals(1, res.getContent().size());
    }

    @Test
    void accept_changesStatus_and_setsTaker() {
        Requirement r = new Requirement(); r.setId(2L); r.setStatus("open"); r.setPublisherId(1L);
        when(requirementRepository.findById(2L)).thenReturn(java.util.Optional.of(r));
        when(requirementRepository.save(any(Requirement.class))).thenAnswer(i -> i.getArgument(0));

        Requirement out = requirementService.accept(2L, 5L);
        assertEquals("in_progress", out.getStatus());
        assertEquals(5L, out.getTakerId());
    }

    @Test
    void accept_whenNotOpen_throws() {
        Requirement r = new Requirement(); r.setId(3L); r.setStatus("in_progress");
        when(requirementRepository.findById(3L)).thenReturn(java.util.Optional.of(r));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> requirementService.accept(3L, 9L));
        assertTrue(ex.getMessage().contains("已被接单"));
    }

    @Test
    void complete_requiresPermission_and_status() {
        Requirement r = new Requirement(); r.setId(4L); r.setStatus("in_progress"); r.setPublisherId(1L); r.setTakerId(2L);
        when(requirementRepository.findById(4L)).thenReturn(java.util.Optional.of(r));
        when(requirementRepository.save(any(Requirement.class))).thenAnswer(i -> i.getArgument(0));

        // complete by publisher
        Requirement out = requirementService.complete(4L, 1L);
        assertEquals("completed", out.getStatus());

        // unauthorized user
        r.setStatus("in_progress");
        when(requirementRepository.findById(5L)).thenReturn(java.util.Optional.of(r));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> requirementService.complete(5L, 999L));
        assertTrue(ex.getMessage().contains("无权限"));
    }

    @Test
    void cancel_onlyPublisher_canCancel() {
        Requirement r = new Requirement();
        r.setId(6L);
        r.setPublisherId(8L);
        r.setStatus("open");

        when(requirementRepository.findById(6L)).thenReturn(Optional.of(r));
        // 模拟没有关联订单
        when(orderRepository.findByRequirementId(6L)).thenReturn(Optional.empty());

        requirementService.cancel(6L, 8L);
        verify(requirementRepository).save(r);
        assertEquals("cancelled", r.getStatus());

        // non-publisher
        when(requirementRepository.findById(7L)).thenReturn(Optional.of(r));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> requirementService.cancel(7L, 999L));
        assertTrue(ex.getMessage().contains("只有发布者可以取消需求"));
    }
}