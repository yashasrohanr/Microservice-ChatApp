package com.service.chat.ChatService.repositories;

import com.service.chat.ChatService.entities.ConversationParticipant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ConversationParticipantRepository extends JpaRepository<ConversationParticipant, Long> {
    List<ConversationParticipant> findByUserId(String userId);
    List<ConversationParticipant> findByConversationId(Long conversationId);

    // find specific user in conversation
    Optional<ConversationParticipant> findByConversationIdAndUserId(Long conversationId, String userId);

    // count number of participants in a conversation
    long countByConversationId(Long conversationId);

    // Find conversations for multiple users (for direct message lookup)
    List<ConversationParticipant> findByUserIdIn(List<String> userIds);

    // Delete participant from conversation
    void deleteByConversationIdAndUserId(Long conversationId, String userId);

    // Check if user is in conversation
    boolean existsByConversationIdAndUserId(Long conversationId, String userId);
}
