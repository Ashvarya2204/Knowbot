package com.knowbot.services;

import java.io.IOException;
import java.util.List;
import org.apache.tika.exception.TikaException;
import org.springframework.stereotype.Service;
import com.knowbot.entities.DocumentEntity;
import com.knowbot.services.processing.DocumentChunk;
import com.knowbot.services.processing.DocumentTextExtractorService;
import com.knowbot.services.processing.EmbeddedDocumentChunk;
import com.knowbot.services.processing.EmbeddingService;
import com.knowbot.services.processing.PineconeStorageService;
import com.knowbot.services.processing.TextChunkingService;

@Service
public class DocumentProcessingService 
{
    private final DocumentTextExtractorService textExtractor;
    private final TextCleaningService textCleaningService;
    private final TextChunkingService textChunkingService;
    private final PineconeStorageService pineconeStorageService;
    private final EmbeddingService embeddingService;

    public DocumentProcessingService(
            DocumentTextExtractorService textExtractor,
            TextCleaningService textCleaningService,
            TextChunkingService textChunkingService,
            EmbeddingService embeddingService,
            PineconeStorageService pineconeStorageService) {

        this.embeddingService=embeddingService;
        this.textExtractor = textExtractor;
        this.textCleaningService = textCleaningService;
        this.textChunkingService = textChunkingService;
        this.pineconeStorageService = pineconeStorageService;
    }

    public void processDocument(DocumentEntity document) throws  IOException,TikaException
    {
        String extractedText = textExtractor.extractText(document.getStoragePath());

        String cleanedText = textCleaningService.cleanText(extractedText);

        List<DocumentChunk> chunks = textChunkingService.chunkText(cleanedText,
                                            document.getUser().getId(),
                                            document.getId(),
                                            document.getFilename());
       
        pineconeStorageService.storeChunks(chunks);
    
    }

    public String cleanDocument(DocumentEntity document)
        throws IOException, TikaException 
    {

        String extractedText =
                textExtractor.extractText(document.getStoragePath());

        return textCleaningService.cleanText(extractedText);
    }

    public List<DocumentChunk> chunkDocument(DocumentEntity document)
        throws IOException, TikaException 
    {

        String extractedText =
                textExtractor.extractText(document.getStoragePath());

        String cleanedText =
                textCleaningService.cleanText(extractedText);

        return textChunkingService.chunkText(
                cleanedText,
                document.getUser().getId(),
                document.getId(),
                document.getFilename()
        );
    }

    public List<EmbeddedDocumentChunk> embedDocument(DocumentEntity document)
        throws IOException, TikaException 
    {

        List<DocumentChunk> chunks = chunkDocument(document);

        return embeddingService.generateEmbeddings(chunks);
    }
}
    