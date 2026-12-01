package com.knowbot.controllers;

import com.knowbot.services.DocumentProcessingService;
import com.knowbot.services.rag.RetrievalService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.knowbot.entities.DocumentEntity;
import com.knowbot.repository.DocumentRepository;
import com.knowbot.services.DocumentService;
import com.knowbot.services.processing.DocumentChunk;
import com.knowbot.services.processing.DocumentTextExtractorService;
import com.knowbot.services.processing.EmbeddedDocumentChunk;
import com.knowbot.services.processing.EmbeddingService;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import org.apache.tika.exception.TikaException;
import org.springframework.ai.document.Document;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;


@RestController 
@RequestMapping("/api/test/processing")
public class DocumentProcessingTestController 
{
    private final DocumentProcessingService documentProcessingService;
    private final DocumentTextExtractorService textExtractor;
    private final EmbeddingService embeddingService;
    private final DocumentService documentService;
    private final RetrievalService retrievalService;
    
    public DocumentProcessingTestController(DocumentTextExtractorService textExtractor,
        DocumentRepository documentRepository,
        EmbeddingService embeddingService,
        DocumentService documentService,
        RetrievalService retrievalService,
        DocumentProcessingService documentProcessingService,
        DocumentTextExtractorService documentTextExtractorService)
    {
        this.retrievalService = retrievalService;
        this.textExtractor = textExtractor;
        this.embeddingService = embeddingService;
        this.documentService = documentService;
        this.documentProcessingService = documentProcessingService;
    }

    @Value("${knowbot.dev-user-id}")
    private Long devUserId;

    private DocumentEntity getDocument(Long documentId) 
    {
    return documentService.getDocument(documentId, devUserId);
    }

    @GetMapping("/{documentId}/extract")
    public String extractText(@PathVariable Long documentId) throws IOException, TikaException
    {
        DocumentEntity document = getDocument(documentId);

        return textExtractor.extractText(document.getStoragePath());
    }

    @GetMapping("/{documentId}/clean")
    public String cleanDocument(@PathVariable Long documentId)
                throws IOException, TikaException 
    {

        DocumentEntity document = getDocument(documentId);

        return documentProcessingService.cleanDocument(document);
    }

    @GetMapping("/{documentId}/chunk")
    public List<DocumentChunk> chunkDocument(
                @PathVariable Long documentId)
                throws IOException, TikaException 
     {

        DocumentEntity document =
                documentService.getDocument(documentId, devUserId);

        return documentProcessingService.chunkDocument(document);
     }

    @GetMapping("/embedding-test")
    public Map<String,Object> testEmbedding()
    {
        String text = "Java is an objec oriented lanugae";
        float[] vector = embeddingService.generateEmbedding(text);

        return Map.of(
                "inputText", text,
                "vectorDimensions", vector.length,
                "embedding", vector
        );
    }

   @GetMapping("/{documentId}/embed")
   public List<EmbeddedDocumentChunk> embedDocument(
        @PathVariable Long documentId)
        throws IOException, TikaException 
        {

        DocumentEntity document =
                documentService.getDocument(documentId, devUserId);

        return documentProcessingService.embedDocument(document);
        }

    @PostMapping("/{documentId}/store")
    public String storeDocumentInPinecone(
            @PathVariable Long documentId) throws IOException, TikaException {

       
        DocumentEntity document =
                documentService.getDocument(documentId, devUserId);

        documentProcessingService.processDocument(document);
       
        return "Successfully stored " + documentId
                + "and Stored its chunks in pinecone";
    }

    @GetMapping("/retrieve")
    public List<Document> retrieveChunks(@RequestParam String question)
    {
        return retrievalService.retrieveRelevantChunks(
            question,
            devUserId
    );
    }
    
}
