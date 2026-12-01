package com.knowbot.services.rag;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;

@Service 
public class ContextBuilderService 
{
    public String buildContext(List<Document> documents)
    {
        if(documents == null || documents.isEmpty())
        {
            return "No relevant information was found in the uploaded documents";
        }

        return documents.stream()
                          .map(Document::getText)
                          .collect(Collectors.joining("\n\n"));
    }
}
