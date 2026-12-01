package com.knowbot.services.processing;

import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service 
public class TextChunkingService 
{
    private static final int CHUNK_SIZE = 2000;
    private static final int CHUNK_OVERLAP = 200;

    public List<DocumentChunk> chunkText(
            String text, 
            Long userId,
            Long documentId,
            String filename)
    {
        List<DocumentChunk> chunks = new ArrayList<>();

        if(text == null || text.isBlank())
        {
            return chunks;
        }

        int start = 0;
        int chunkIndex = 0;

        while (start < text.length()) 
        {
            int end = Math.min(start+CHUNK_SIZE,text.length());
            String chunkContent = text.substring(start,end).trim();

            if(!chunkContent.isEmpty())
            {
                DocumentChunk chunk = new DocumentChunk(
                        chunkIndex,
                        chunkContent,
                        userId,
                        documentId,
                        filename);
                 
                chunks.add(chunk);
                chunkIndex++;
            }

            if(end == text.length())
            {
                break;
            }

            start = end - CHUNK_OVERLAP;
        }

        return chunks;
    }
}
