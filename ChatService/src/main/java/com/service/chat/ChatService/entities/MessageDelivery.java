package com.service.chat.ChatService.entities;


import jakarta.persistence.*;
import lombok.Data;
import org.springframework.lang.NonNull;

import java.time.Instant;

@Entity
@Data
@Table(name = "message_delivery")
public class MessageDelivery {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "message_id", nullable = false)
    private Message message;

    @Column(nullable = false)
    private String userId;

    private boolean delivered = false;
    private Instant deliveredAt;
    private boolean read = false;
    private Instant readAt;
}
