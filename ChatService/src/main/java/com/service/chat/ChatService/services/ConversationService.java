package com.service.chat.ChatService.services;


import com.service.chat.ChatService.entities.Conversation;
import com.service.chat.ChatService.entities.ConversationParticipant;
import com.service.chat.ChatService.repositories.ConversationParticipantRepository;
import com.service.chat.ChatService.repositories.ConversationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ConversationService {
    private final ConversationRepository convRepo;
    private final ConversationParticipantRepository partRepo;

    public ConversationService(ConversationRepository convRepo, ConversationParticipantRepository partRepo) {
        this.convRepo = convRepo;
        this.partRepo = partRepo;
    }

    public Conversation createConversation(String type, String name, List<String> members) {
        Conversation c = new Conversation();
        c.setType(type);
        c.setTitle(name);

        Conversation saved = convRepo.save(c);

        members.forEach(member -> {
            ConversationParticipant cp = new ConversationParticipant();
            cp.setUserId(member);
            cp.setConversation(saved);
            partRepo.save(cp);
        });

        return saved;
    }

    public Conversation getConversation(Long conversationId) {
        return convRepo.findById(conversationId)
                .orElseThrow(() -> new RuntimeException("Conversation not found"));
    }

    public List<Conversation> getConversationsForUser(String userId) {
        return convRepo.findByParticipants_UserId(userId);
    }

    public List<ConversationParticipant> getParticipants(Long conversationId) {
        return partRepo.findByConversationId(conversationId);
    }
}
