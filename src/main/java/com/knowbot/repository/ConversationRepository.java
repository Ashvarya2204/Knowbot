package com.knowbot.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.knowbot.entities.Conversation;

public interface ConversationRepository extends JpaRepository<Conversation, Long>
{
    List<Conversation> findAllByUser_IdOrderByCreatedAtDesc(Long userId);

    Optional<Conversation> findByIdAndUser_Id(Long conversationId, Long userId);
    
}
