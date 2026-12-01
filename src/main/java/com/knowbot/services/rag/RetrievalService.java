package com.knowbot.services.rag;

import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

@Service 
public class RetrievalService 
{
    private final VectorStore vectorStore;

    public RetrievalService(VectorStore vectorStore)
    {
        this.vectorStore = vectorStore;
    }

    public List<Document> retrieveRelevantChunks(String question , Long userId)
    {
         if (question == null || question.isBlank()) {
            throw new IllegalArgumentException(
                    "Question cannot be empty"
            );
        }

        String filterExpression = "userId == " + userId;

        SearchRequest searchRequest = SearchRequest.builder()
                .query(question)
                .topK(3)
                .filterExpression(filterExpression)
                .build();

        return vectorStore.similaritySearch(searchRequest);

    }

    
}
