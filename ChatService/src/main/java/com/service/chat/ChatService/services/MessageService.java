package com.service.chat.ChatService.services;

import com.service.chat.ChatService.entities.Message;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface MessageService {
    Message saveMessage(Long conversationId, String senderId, String content);

    void markDelivered(Long messageId, String userId);

    void markRead(Long messageId, String userId);

    List<String> getParticipantIds(Long conversationId);
}
