package com.service.chat.ChatService.repositories;

import com.service.chat.ChatService.entities.MessageDelivery;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface MessageDeliveryRepository extends JpaRepository<MessageDelivery, Long> {
    List<MessageDelivery> findByUserIdAndDeliveredFalse(String userId);
    Optional<MessageDelivery> findByMessageIdAndUserId(Long messageId, String userId);
    List<MessageDelivery> findByMessageIdInAndUserId(List<Long> messageIds, String userId);
}
