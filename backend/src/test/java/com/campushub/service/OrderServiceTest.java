package com.campushub.service;

import com.campushub.entity.Order;
import com.campushub.entity.Requirement;
import com.campushub.entity.User;
import com.campushub.repository.OrderRepository;
import com.campushub.repository.RequirementRepository;
import com.campushub.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private RequirementRepository requirementRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private MessageService messageService;

    @InjectMocks
    private OrderService orderService;

    private Order order;
    private Requirement requirement;

    @BeforeEach
    public void setup() {
        order = new Order();
        order.setId(1L);
        order.setRequirementId(10L);
        order.setPublisherId(100L);
        order.setStatus("pending");

        requirement = new Requirement();
        requirement.setId(10L);
        requirement.setPublisherId(100L);
        requirement.setStatus("pending");
    }

    @Test
    public void acceptOrder_success() {
        when(orderRepository.findByRequirementId(10L)).thenReturn(Optional.of(order));
        when(requirementRepository.findById(10L)).thenReturn(Optional.of(requirement));
        when(orderRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        Order result = orderService.acceptOrder(10L, 200L);

        assertEquals("accepted", result.getStatus());
        assertEquals(200L, result.getTakerId());
        assertEquals("in_progress", requirement.getStatus());
        verify(messageService, times(1)).sendSystemMessage(eq(100L), anyString(), anyString(), eq(1L));
    }

    @Test
    public void acceptOrder_orderNotFound() {
        when(orderRepository.findByRequirementId(10L)).thenReturn(Optional.empty());
        RuntimeException ex = assertThrows(RuntimeException.class, () -> orderService.acceptOrder(10L, 200L));
        assertTrue(ex.getMessage().contains("订单不存在"));
    }

    @Test
    public void acceptOrder_alreadyTaken() {
        order.setStatus("accepted");
        when(orderRepository.findByRequirementId(10L)).thenReturn(Optional.of(order));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> orderService.acceptOrder(10L, 200L));
        assertTrue(ex.getMessage().contains("订单已接单或已取消"));
    }

    @Test
    public void acceptOrder_cannotAcceptOwn() {
        when(orderRepository.findByRequirementId(10L)).thenReturn(Optional.of(order));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> orderService.acceptOrder(10L, 100L));
        assertTrue(ex.getMessage().contains("不能接自己的单"));
    }

    @Test
    public void cancelOrder_decreaseCredit_and_updateStates() {
        order.setStatus("pending");
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        User canceller = new User();
        canceller.setId(100L);
        canceller.setCreditScore(5);
        when(userRepository.findById(100L)).thenReturn(Optional.of(canceller));
        when(requirementRepository.findById(order.getRequirementId())).thenReturn(Optional.of(requirement));
        when(orderRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        Order res = orderService.cancelOrder(1L, 100L);

        assertEquals("cancelled", res.getStatus());
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        assertEquals(0, userCaptor.getValue().getCreditScore().intValue());
        assertEquals("cancelled", requirement.getStatus());
    }

    @Test
    public void confirmByTaker_triggersCompleteWhenBothConfirmed() {
        order.setId(2L);
        order.setStatus("accepted");
        order.setPublisherId(100L);
        order.setTakerId(200L);
        order.setPublisherConfirmed(true);
        order.setTakerConfirmed(false);
        when(orderRepository.findById(2L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(requirementRepository.findById(order.getRequirementId())).thenReturn(Optional.of(requirement));

        Order res = orderService.confirmByTaker(2L, 200L);

        assertTrue(res.getTakerConfirmed());
        assertEquals("completed", res.getStatus());
        verify(messageService, times(1)).sendSystemMessage(eq(100L), anyString(), anyString(), eq(2L));
        verify(messageService, times(1)).sendSystemMessage(eq(200L), anyString(), anyString(), eq(2L));
        assertEquals("completed", requirement.getStatus());
    }

    @Test
    public void rateOrder_updatesCredit_correctly() {
        order.setId(3L);
        order.setStatus("completed");
        order.setPublisherId(100L);
        order.setTakerId(200L);
        when(orderRepository.findById(3L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        User taker = new User();
        taker.setId(200L);
        taker.setCreditScore(198);
        when(userRepository.findById(200L)).thenReturn(Optional.of(taker));

        Order res = orderService.rateOrder(3L, 100L, 5, "good", "publisher");

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        assertEquals(200, userCaptor.getValue().getCreditScore().intValue());
        assertEquals(5, res.getPublisherRating().intValue());
    }

    @Test
    public void getOrder_permissionDenied() {
        order.setId(4L);
        order.setPublisherId(10L);
        order.setTakerId(20L);
        when(orderRepository.findById(4L)).thenReturn(Optional.of(order));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> orderService.getOrder(4L, 99L));
        assertTrue(ex.getMessage().contains("无权查看此订单"));
    }
}
