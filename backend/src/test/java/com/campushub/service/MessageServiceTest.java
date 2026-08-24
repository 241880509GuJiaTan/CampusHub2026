package com.campushub.service;

import com.campushub.entity.Message;
import com.campushub.repository.MessageRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MessageServiceTest {

    @Mock
    private MessageRepository messageRepository;

    @InjectMocks
    private MessageService messageService;

    @Test
    void sendSystemMessage_savesProperMessage() {
        when(messageRepository.save(any(Message.class))).thenAnswer(i -> {
            Message m = i.getArgument(0);
            m.setId(1L);
            return m;
        });

        messageService.sendSystemMessage(2L, "Hello", "Content", 99L);

        ArgumentCaptor<Message> captor = ArgumentCaptor.forClass(Message.class);
        verify(messageRepository).save(captor.capture());
        Message saved = captor.getValue();

        assertNull(saved.getFromUserId());
        assertEquals(2L, saved.getToUserId());
        assertEquals("system", saved.getType());
        assertEquals("Hello", saved.getTitle());
        assertEquals("Content", saved.getContent());
        assertEquals(99L, saved.getRelatedId());
        assertFalse(saved.getIsRead());
    }

    @Test
    void sendPrivateMessage_returnsSavedMessage() {
        when(messageRepository.save(any(Message.class))).thenAnswer(i -> {
            Message m = i.getArgument(0);
            m.setId(10L);
            return m;
        });

        Message out = messageService.sendPrivateMessage(1L, 2L, "ping");

        assertNotNull(out);
        assertEquals(10L, out.getId());
        assertEquals(1L, out.getFromUserId());
        assertEquals(2L, out.getToUserId());
        assertEquals("private", out.getType());
        assertEquals("私聊消息", out.getTitle());
        assertEquals("ping", out.getContent());
        assertFalse(out.getIsRead());
    }

    @Test
    void getUserMessages_withType_usesTypeQuery() {
        Message m = new Message(1L, 2L, "system", "t", "c", 5L, false);
        Page<Message> page = new PageImpl<>(List.of(m));
        when(messageRepository.findByToUserIdAndTypeOrderByCreatedAtDesc(eq(2L), eq("system"), any())).thenReturn(page);

        Page<Message> res = messageService.getUserMessages(2L, "system", 0, 10);
        assertEquals(1, res.getContent().size());
        assertEquals("system", res.getContent().get(0).getType());
    }

    @Test
    void markAsRead_success_and_unauthorized() {
        Message m = new Message(1L, 2L, "private", "t", "c", null, false);
        m.setId(100L);
        when(messageRepository.findById(100L)).thenReturn(java.util.Optional.of(m));

        // success
        messageService.markAsRead(100L, 2L);
        ArgumentCaptor<Message> cap = ArgumentCaptor.forClass(Message.class);
        verify(messageRepository, atLeastOnce()).save(cap.capture());
        assertTrue(cap.getValue().getIsRead());

        // unauthorized
        m.setIsRead(false);
        when(messageRepository.findById(200L)).thenReturn(java.util.Optional.of(m));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> messageService.markAsRead(200L, 999L));
        assertTrue(ex.getMessage().contains("无权操作"));
    }

    @Test
    void getUnreadCount_delegatesToRepository() {
        when(messageRepository.countByToUserIdAndIsReadFalse(5L)).thenReturn(7);
        int cnt = messageService.getUnreadCount(5L);
        assertEquals(7, cnt);
    }
}