package com.knowbot.services.rag;

import java.util.List;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;

import com.knowbot.entities.Role;
import com.knowbot.services.MessageService;

@Service
public class RagService {

    private final RetrievalService retrievalService;
    private final ContextBuilderService contextBuilderService;
    private final PromptBuilderService promptBuilderService;
    private final ChatService chatService;
    private final MessageService messageService;

    public RagService(
            RetrievalService retrievalService,
            ContextBuilderService contextBuilderService,
            PromptBuilderService promptBuilderService,
            ChatService chatService,
            MessageService messageService) {

        this.retrievalService = retrievalService;
        this.contextBuilderService = contextBuilderService;
        this.promptBuilderService = promptBuilderService;
        this.chatService = chatService;
        this.messageService = messageService;
    }

    public String askQuestion(
            String question,
            Long userId,
            Long conversationId) {

        // 1. Save user's question
        messageService.SaveMessage(
                conversationId,
                userId,
                Role.USER,
                question
        );

        // 2. Retrieve relevant document chunks
        List<Document> retrievedDocuments =
                retrievalService.retrieveRelevantChunks(question, userId);

        System.out.println("========== RETRIEVAL ==========");

        if (retrievedDocuments == null || retrievedDocuments.isEmpty()) {

            String answer =
                    "I couldn't find relevant information in your uploaded documents.";

            // 3. Save assistant's response
            messageService.SaveMessage(
                    conversationId,
                    userId,
                    Role.ASSISTANT,
                    answer
            );

            return answer;
        }

        System.out.println(
                "Retrieved documents: " + retrievedDocuments.size()
        );

        // 4. Build context
        String context =
                contextBuilderService.buildContext(retrievedDocuments);

        System.out.println("========== CONTEXT ==========");
        System.out.println(context);

        // 5. Build prompt
        String prompt =
                promptBuilderService.buildPrompt(question, context);

        System.out.println("========== FINAL PROMPT ==========");
        System.out.println(prompt);

        // 6. Generate answer using Gemini
        String answer = chatService.generateAnswer(prompt);

        System.out.println("========== GEMINI ANSWER ==========");
        System.out.println(answer);

        // 7. Save assistant's response
        messageService.SaveMessage(
                conversationId,
                userId,
                Role.ASSISTANT,
                answer
        );

        return answer;
    }
}