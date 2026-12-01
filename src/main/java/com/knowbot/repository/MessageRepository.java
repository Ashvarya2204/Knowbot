package com.knowbot.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.knowbot.entities.Message;

public interface MessageRepository extends JpaRepository<Message,Long>
{
        List<Message> findAllByConversation_IdOrderByCreatedAtAsc(Long conversationId);

}
