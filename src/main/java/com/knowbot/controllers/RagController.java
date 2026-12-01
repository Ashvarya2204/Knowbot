package com.knowbot.controllers;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.knowbot.services.rag.RagService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api/rag")
public class RagController {

    private final RagService ragService;

    @Value("${knowbot.dev-user-id}")
    private Long devUserId;

    public RagController(RagService ragService) {
        this.ragService = ragService;
    }

    @GetMapping("/ask")
    public String askQuestion(
            @RequestParam String question,
            @RequestParam Long conversationId) {

        return ragService.askQuestion(
                question,
                devUserId,
                conversationId
        );
    }
}
