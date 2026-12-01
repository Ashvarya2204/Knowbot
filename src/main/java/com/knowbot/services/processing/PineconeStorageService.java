package com.knowbot.services.processing;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

@Service 
public class PineconeStorageService 
{
    private final VectorStore vectorStore;

    public PineconeStorageService(VectorStore vectorStore)
    {
        this.vectorStore = vectorStore;
    }

    public void storeChunks(List<DocumentChunk> chunks)
    {
        List<Document> documents = new ArrayList<>();

        for(DocumentChunk chunk : chunks)
        {
            Map<String,Object> metadata = new HashMap<>();

            metadata.put("userId",chunk.getUserId());
            metadata.put("documentId",chunk.getDocumentId());
            metadata.put("filename",chunk.getFilename());
            metadata.put("chunkIndex",chunk.getChunkIndex());

            String vectorId = "user-" + chunk.getUserId()
                                    + "-doc-"+ chunk.getDocumentId()
                                    + "-chunk-" + chunk.getChunkIndex();

            Document document = new Document(
                    vectorId,
                    chunk.getContent(),
                    metadata
            );

            documents.add(document);
        }

        vectorStore.add(documents);
            
        }
}
