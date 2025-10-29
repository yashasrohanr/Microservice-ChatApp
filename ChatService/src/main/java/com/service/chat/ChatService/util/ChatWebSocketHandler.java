package com.service.chat.ChatService.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.service.chat.ChatService.entities.Message;
import com.service.chat.ChatService.services.MessageService;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class ChatWebSocketHandler extends TextWebSocketHandler {
    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();
    private final ObjectMapper mapper = new ObjectMapper();
    private final MessageService messageService;

    public ChatWebSocketHandler(MessageService messageService) {
        this.messageService = messageService;
    }

    private Optional<String> resolveUserId(WebSocketSession session) {
        String query = session.getUri() == null ? "" : session.getUri().getQuery();
        if(query == null) {
            return Optional.empty();
        }

        for(String param: query.split("&")) {
            String[] kv = param.split("=");
            if (kv.length == 2 && kv[0].equals("userId")) return Optional.of(kv[1]);
        }

        return Optional.empty();
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        super.afterConnectionEstablished(session);

        Optional<String> userId = resolveUserId(session);

        if(userId.isEmpty()) {
            session.close(CloseStatus.NOT_ACCEPTABLE.withReason("Missing userId as query parameter"));
            return;
        }

        sessions.put(userId.get(), session);

        // send acknowledgement
        session.sendMessage(new TextMessage("{\"type\":\"connected\",\"userId\":\""+userId+"\"}"));
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        resolveUserId(session).ifPresent(sessions::remove);
    }

    // helper for server code: check if user online
    public boolean isUserOnline(String userId) {
        WebSocketSession s = sessions.get(userId);
        return s != null && s.isOpen();
    }

    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        JsonNode node = mapper.readTree(message.getPayload());
        String type = node.get("type").asText();

        if ("send_message".equals(type)) {
            Long conversationId = node.get("conversationId").asLong();
            String content = node.get("content").asText();
            String senderId = resolveUserId(session).orElseThrow();
            // save message and create deliveries
            Message saved = messageService.saveMessage(conversationId, senderId, content);
            // deliver to recipients (synchronously for MVP)
            List<String> recipients = messageService.getParticipantIds(conversationId);
            for (String r : recipients) {
                if (r.equals(senderId)) continue;
                WebSocketSession s = sessions.get(r);
                if (s != null && s.isOpen()) {
                    // send payload
                    var payload = mapper.createObjectNode();
                    payload.put("type", "new_message");
                    payload.put("conversationId", conversationId);
                    payload.put("messageId", saved.getId());
                    payload.put("senderId", senderId);
                    payload.put("content", saved.getContent());
                    payload.put("createdAt", saved.getCreatedAt().toString());
                    s.sendMessage(new TextMessage(mapper.writeValueAsString(payload)));
                    // mark delivered in DB for this recipient
                    messageService.markDelivered(saved.getId(), r);
                }
            }
            // also respond to sender with ack
            var ack = mapper.createObjectNode();
            ack.put("type", "message_sent");
            ack.put("messageId", saved.getId());
            session.sendMessage(new TextMessage(mapper.writeValueAsString(ack)));
        } else {
            // ignore other types for now
            session.sendMessage(new TextMessage("{\"type\":\"error\",\"message\":\"unknown type\"}"));
        }
    }
}
