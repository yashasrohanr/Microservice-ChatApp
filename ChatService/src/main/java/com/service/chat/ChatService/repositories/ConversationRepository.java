package com.service.chat.ChatService.repositories;

import com.service.chat.ChatService.entities.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

public interface ConversationRepository extends JpaRepository<Conversation, Long> {
    List<Conversation> findByParticipants_UserId(String userId);
}
