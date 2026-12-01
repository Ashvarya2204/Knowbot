package com.knowbot.services.processing;

import java.util.ArrayList;
import java.util.List;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;

@Service 
public class EmbeddingService 
{
    private final EmbeddingModel embeddingModel;

    public EmbeddingService(EmbeddingModel embeddingModel)
    {
        this.embeddingModel = embeddingModel;
    }

    public float[] generateEmbedding(String text)
    {
        if(text == null || text.isBlank())
        {
            throw new IllegalArgumentException("Text cannot be empty for embedding generation");
        }

       
    float[] vector = embeddingModel.embed(text);

    System.out.println("Embedding dimension: " + vector.length);

    return vector;
    }

    public List<EmbeddedDocumentChunk> generateEmbeddings(List<DocumentChunk> chunks)
    {
        List<EmbeddedDocumentChunk> embeddedChunks = new ArrayList<>();

        for(DocumentChunk chunk : chunks)
        {
            float[] vector = generateEmbedding(chunk.getContent());

            EmbeddedDocumentChunk embeddedChunk = new EmbeddedDocumentChunk(chunk, vector);

            embeddedChunks.add(embeddedChunk);
        }

        return embeddedChunks;
    }
}
