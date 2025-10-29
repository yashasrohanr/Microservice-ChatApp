package com.service.chat.ChatService.services;

import com.service.chat.ChatService.entities.Conversation;
import com.service.chat.ChatService.entities.ConversationParticipant;
import com.service.chat.ChatService.entities.Message;
import com.service.chat.ChatService.entities.MessageDelivery;
import com.service.chat.ChatService.repositories.ConversationParticipantRepository;
import com.service.chat.ChatService.repositories.ConversationRepository;
import com.service.chat.ChatService.repositories.MessageDeliveryRepository;
import com.service.chat.ChatService.repositories.MessageRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@Transactional
public class MessageServiceImpl implements MessageService {
    private final MessageRepository messageRepository;
    private final ConversationRepository conversationRepository;
    private final ConversationParticipantRepository participantRepository;
    private final MessageDeliveryRepository deliveryRepository;

    public MessageServiceImpl(MessageRepository messageRepository, ConversationRepository conversationRepository, ConversationParticipantRepository participantRepository, MessageDeliveryRepository deliveryRepository) {
        this.messageRepository = messageRepository;
        this.conversationRepository = conversationRepository;
        this.participantRepository = participantRepository;
        this.deliveryRepository = deliveryRepository;
    }

    @Override
    public Message saveMessage(Long conversationId, String senderId, String content) {
        Conversation conv = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new RuntimeException("Conversation not found"));

        Message message = new Message();
        message.setSenderId(senderId);
        message.setContent(content);
        message.setMessageType("text");
        message.setCreatedAt(Instant.now());

        Message saved = messageRepository.save(message);

        List<ConversationParticipant> participants = participantRepository.findByConversationId(conversationId);

        participants.forEach(participant -> {
            if (!participant.getUserId().equals(senderId)) {
                MessageDelivery delivery = new MessageDelivery();
                delivery.setMessage(saved);
                delivery.setUserId(participant.getUserId());
                deliveryRepository.save(delivery);
            }
        });

        return saved;
    }

    @Override
    public void markDelivered(Long messageId, String userId) {
        List<MessageDelivery> deliveries = deliveryRepository.findByUserIdAndDeliveredFalse(userId);

        deliveries.stream()
                .filter(d -> d.getMessage().getId().equals(messageId))
                .forEach(it -> {
                    it.setDelivered(true);
                    it.setDeliveredAt(Instant.now());
                    deliveryRepository.save(it);
                });
    }

    @Override
    public void markRead(Long messageId, String userId) {
        List<MessageDelivery> deliveries = deliveryRepository
                .findByUserIdAndDeliveredFalse(userId);

        deliveries.stream()
                .filter(d -> d.getMessage().getId().equals(messageId))
                .forEach(d -> {
                    d.setRead(true);
                    d.setReadAt(Instant.now());
                    deliveryRepository.save(d);
                });
    }

    @Override
    public List<String> getParticipantIds(Long conversationId) {
        return participantRepository.findByConversationId(conversationId)
                .stream()
                .map(ConversationParticipant::getUserId)
                .toList();
    }
}
