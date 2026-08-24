package com.campushub.service;

import com.campushub.entity.Message;
import com.campushub.repository.MessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MessageService {

    @Autowired
    private MessageRepository messageRepository;

    // 发送系统消息
    public void sendSystemMessage(Long toUserId, String title, String content, Long relatedId) {
        Message msg = new Message();
        msg.setFromUserId(null);
        msg.setToUserId(toUserId);
        msg.setType("system");
        msg.setTitle(title);
        msg.setContent(content);
        msg.setRelatedId(relatedId);
        msg.setIsRead(false);
        messageRepository.save(msg);
    }

    // 发送私聊消息
    public Message sendPrivateMessage(Long fromUserId, Long toUserId, String content) {
        Message msg = new Message();
        msg.setFromUserId(fromUserId);
        msg.setToUserId(toUserId);
        msg.setType("private");
        msg.setTitle("私聊消息");
        msg.setContent(content);
        msg.setRelatedId(null);
        msg.setIsRead(false);
        return messageRepository.save(msg);
    }

    // 获取用户的消息列表（分页，可选类型过滤）
    public Page<Message> getUserMessages(Long userId, String type, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        if ("private".equals(type)) {
            return messageRepository.findPrivateMessagesInvolvingUser(userId, pageable);
        } else if (type != null && !type.isEmpty()) {
            return messageRepository.findByToUserIdAndTypeOrderByCreatedAtDesc(userId, type, pageable);
        } else {
            return messageRepository.findByToUserIdOrderByCreatedAtDesc(userId, pageable);
        }
    }

    // 获取私聊对话（两人之间）
    public Page<Message> getConversation(Long userId1, Long userId2, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return messageRepository.findConversation(userId1, userId2, pageable);
    }

    // 标记消息为已读
    @Transactional
    public void markAsRead(Long messageId, Long userId) {
        Message msg = messageRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("消息不存在"));
        if (!msg.getToUserId().equals(userId)) {
            throw new RuntimeException("无权操作");
        }
        msg.setIsRead(true);
        messageRepository.save(msg);
    }

    // 获取未读消息数量
    public int getUnreadCount(Long userId) {
        return messageRepository.countByToUserIdAndIsReadFalse(userId);
    }
}