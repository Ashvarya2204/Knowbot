package com.knowbot.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.knowbot.dto.responsedto.ConversationResponse;
import com.knowbot.dto.responsedto.MessageResponse;
import com.knowbot.entities.Conversation;
import com.knowbot.services.ConversationService;
import com.knowbot.services.MessageService;

@RestController
@RequestMapping("/api/conversations")
public class ConversationController {

    private final ConversationService conversationService;
    private final MessageService messageService;

    @Value("${knowbot.dev-user-id}")
    private Long devUserId;

    public ConversationController(
            ConversationService conversationService,
            MessageService messageService) {

        this.conversationService = conversationService;
        this.messageService = messageService;
    }

    // Create a new conversation
    @PostMapping
    public ConversationResponse createConversation() {

        Conversation conversation =
                conversationService.createConversation(devUserId);

        return new ConversationResponse(
                conversation.getId(),
                conversation.getTitle(),
                conversation.getCreatedAt()
        );
    }

    // Get all conversations
    @GetMapping
    public List<ConversationResponse> getConversations() {

        return conversationService.getUserConversations(devUserId)
                .stream()
                .map(conversation -> new ConversationResponse(
                        conversation.getId(),
                        conversation.getTitle(),
                        conversation.getCreatedAt()
                ))
                .toList();
    }

    // Get messages of a conversation
    @GetMapping("/{conversationId}/messages")
    public List<MessageResponse> getMessages(
            @PathVariable Long conversationId) {

        return messageService
                .getConversationMessages(conversationId, devUserId)
                .stream()
                .map(message -> new MessageResponse(
                        message.getId(),
                        message.getRole(),
                        message.getContent(),
                        message.getCreatedAt()
                ))
                .toList();
    }
}
