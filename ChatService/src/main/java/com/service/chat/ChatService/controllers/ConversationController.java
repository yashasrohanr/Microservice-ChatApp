package com.service.chat.ChatService.controllers;

import com.service.chat.ChatService.entities.Conversation;
import com.service.chat.ChatService.entities.ConversationParticipant;
import com.service.chat.ChatService.services.ConversationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/conversations")
public class ConversationController {

    private final ConversationService conversationService;

    public ConversationController(ConversationService conversationService) {
        this.conversationService = conversationService;
    }

    @PostMapping
    public Conversation createConversation(
            @RequestParam String type,
            @RequestParam String title,
            @RequestBody List<String> members
    ) {
        return conversationService.createConversation(type, title, members);
    }

    @GetMapping("/{conversationId}")
    public Conversation getConversation(@PathVariable Long conversationId) {
        return conversationService.getConversation(conversationId);
    }

    @GetMapping("/user/{userId}")
    public List<Conversation> getConversationsForUser(@PathVariable String userId) {
        return conversationService.getConversationsForUser(userId);
    }

    @GetMapping("/{conversationId}/participants")
    public List<ConversationParticipant> getParticipants(@PathVariable Long conversationId) {
        return conversationService.getParticipants(conversationId);
    }
}

class CreateConversationRequest {
    private String title;
    private String type; // direct | group
    private List<String> userIds;

    public String getTitle() { return title; }
    public String getType() { return type; }
    public List<String> getUserIds() { return userIds; }
}
