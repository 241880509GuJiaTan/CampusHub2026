package com.campushub.controller;

import com.campushub.entity.Message;
import com.campushub.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    @Autowired
    private MessageService messageService;

    // 获取消息列表
    @GetMapping
    public ResponseEntity<Page<Message>> getMessages(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(messageService.getUserMessages(userId, type, page, size));
    }

    // 获取私聊对话
    @GetMapping("/conversation")
    public ResponseEntity<Page<Message>> getConversation(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam Long otherUserId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(messageService.getConversation(userId, otherUserId, page, size));
    }

    // 发送私聊消息
    @PostMapping("/private")
    public ResponseEntity<?> sendPrivateMessage(
            @RequestHeader("X-User-Id") Long fromUserId,
            @RequestParam Long toUserId,
            @RequestParam String content) {
        try {
            Message msg = messageService.sendPrivateMessage(fromUserId, toUserId, content);
            return ResponseEntity.ok(Map.of("messageId", msg.getId()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // 标记消息为已读
    @PutMapping("/{messageId}/read")
    public ResponseEntity<?> markAsRead(@PathVariable Long messageId,
                                        @RequestHeader("X-User-Id") Long userId) {
        try {
            messageService.markAsRead(messageId, userId);
            return ResponseEntity.ok(Map.of("success", true));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // 获取未读消息数量
    @GetMapping("/unread-count")
    public ResponseEntity<Integer> getUnreadCount(@RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(messageService.getUnreadCount(userId));
    }
}