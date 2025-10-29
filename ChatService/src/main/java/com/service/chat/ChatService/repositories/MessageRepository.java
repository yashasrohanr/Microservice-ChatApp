package com.service.chat.ChatService.repositories;

import com.service.chat.ChatService.entities.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.List;


public interface MessageRepository  extends JpaRepository<Message, Long> {
    // Get messages with pagination in desc order
    Page<Message> findByConversationIdOrderByCreatedAtDesc(Long conversationId, Pageable pageable);

    // get messages after certain point
    List<Message> findByConversationIdAndCreatedAtAfter(Long conversationId, Instant createdAt);

    // Get messages with pagination in ascending order (natural timeline)
    Page<Message> findByConversationIdOrderByCreatedAtAsc(Long conversationId, Pageable pageable);

    // Count messages in conversation
    long countByConversationId(Long conversationId);

    // Find messages by multiple conversation IDs (for user inbox)
    List<Message> findByConversationIdInOrderByCreatedAtDesc(List<Long> conversationIds, Pageable pageable);

    // Find messages by sender
    List<Message> findByConversationIdAndSenderId(Long conversationId, String senderId);
}
