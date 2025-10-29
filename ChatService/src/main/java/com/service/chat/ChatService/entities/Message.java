package com.service.chat.ChatService.entities;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "messages")
@Data
public class Message {
    @Getter
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String messageType;

    private String senderId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conversation_id", nullable = false)
    private Conversation conversation;

    @Getter
    @Column(columnDefinition = "text")
    private String content;

    @Getter
    private Instant createdAt = Instant.now();

    @OneToMany(mappedBy = "message",cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<MessageDelivery> deliveries = new ArrayList<>();

//    public Long getId() { return id; }
//    public String getContent() { return content; }
//    public Instant getCreatedAt() { return createdAt; }

}
