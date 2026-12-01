
package com.knowbot.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.knowbot.entities.Conversation;
import com.knowbot.entities.User;
import com.knowbot.repository.ConversationRepository;
import com.knowbot.repository.UserRepository;

@Service
public class ConversationService {

    private final ConversationRepository conversationRepository;
    private final UserRepository userRepository;

    public ConversationService(
            ConversationRepository conversationRepository,
            UserRepository userRepository) {

        this.conversationRepository = conversationRepository;
        this.userRepository = userRepository;
    }

    // Create a new conversation
    public Conversation createConversation(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        Conversation conversation = new Conversation();

        conversation.setUser(user);
        conversation.setTitle("new chat");

        return conversationRepository.save(conversation);
    }

    // Get all conversations of a user
    public List<Conversation> getUserConversations(Long userId) {

        return conversationRepository
                .findAllByUser_IdOrderByCreatedAtDesc(userId);
    }

    // Get a particular conversation belonging to a user
    public Conversation getConversation(Long conversationId, Long userId) {

        return conversationRepository
                .findByIdAndUser_Id(conversationId, userId)
                .orElseThrow(() ->
                        new RuntimeException("Conversation not found"));
    }

    // Update conversation title
    public Conversation updateTitle(
            Conversation conversation,
            String title) {

        String formattedTitle = title.strip()
                .replaceAll("\\s+", " ");

        // Keep the title within 50 characters
        if (formattedTitle.length() > 50) {
            formattedTitle = formattedTitle.substring(0, 47) + "...";
        }

        conversation.setTitle(formattedTitle);

        return conversationRepository.save(conversation);
    }
}
