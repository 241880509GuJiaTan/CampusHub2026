package com.campushub.repository;

import com.campushub.entity.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MessageRepository extends JpaRepository<Message, Long> {
    Page<Message> findByToUserIdOrderByCreatedAtDesc(Long toUserId, Pageable pageable);
    // 系统消息：fromUserId is null
    Page<Message> findByToUserIdAndTypeOrderByCreatedAtDesc(Long toUserId, String type, Pageable pageable);
    // 私聊消息：双方对话
    Page<Message> findByFromUserIdAndToUserIdOrToUserIdAndFromUserIdOrderByCreatedAtDesc(
            Long fromId1, Long toId1, Long fromId2, Long toId2, Pageable pageable);
    // 统计未读数量
    int countByToUserIdAndIsReadFalse(Long toUserId);
    @Query("SELECT m FROM Message m WHERE (m.fromUserId = :userId1 AND m.toUserId = :userId2) OR (m.fromUserId = :userId2 AND m.toUserId = :userId1) ORDER BY m.createdAt ASC")
    Page<Message> findConversation(@Param("userId1") Long userId1, @Param("userId2") Long userId2, Pageable pageable);

    @Query("SELECT m FROM Message m WHERE m.type = 'private' AND (m.fromUserId = :userId OR m.toUserId = :userId) ORDER BY m.createdAt DESC")
    Page<Message> findPrivateMessagesInvolvingUser(@Param("userId") Long userId, Pageable pageable);
}