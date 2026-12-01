
package com.knowbot.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.knowbot.entities.Conversation;
import com.knowbot.entities.Message;
import com.knowbot.entities.Role;
import com.knowbot.repository.MessageRepository;

@Service
public class MessageService {

    private final MessageRepository messageRepository;
    private final ConversationService conversationService;

    public MessageService(
            MessageRepository messageRepository,
            ConversationService conversationService) {

        this.messageRepository = messageRepository;
        this.conversationService = conversationService;
    }

    // Save a message
    public Message SaveMessage(
            Long conversationId,
            Long userId,
            Role role,
            String content) {

        Conversation conversation =
                conversationService.getConversation(
                        conversationId,
                        userId
                );

        // Update title using the first user question
        if (role == Role.USER
                && "new chat".equalsIgnoreCase(conversation.getTitle())) {

            conversationService.updateTitle(conversation, content);
        }

        Message message = new Message();

        message.setConversation(conversation);
        message.setRole(role);
        message.setContent(content);

        return messageRepository.save(message);
    }

    // Get all messages of a conversation
    public List<Message> getConversationMessages(
            Long conversationId,
            Long userId) {

        conversationService.getConversation(conversationId, userId);

        return messageRepository
                .findAllByConversation_IdOrderByCreatedAtAsc(conversationId);
    }
}
