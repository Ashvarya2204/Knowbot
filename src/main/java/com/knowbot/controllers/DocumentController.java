package com.knowbot.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.multipart.MultipartFile;
import com.knowbot.dto.responsedto.DocumentResponse;
import com.knowbot.services.DocumentService;
import java.io.IOException;
import java.util.List;
import org.apache.tika.exception.TikaException;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController 
@RequestMapping("/api/documents")
public class DocumentController 
{
    private final DocumentService documentService;

    public DocumentController(DocumentService documentService)
    {
        this.documentService= documentService;
    }

    @PostMapping(
        value= "/upload",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE

    )
    public ResponseEntity<DocumentResponse> uploadDocument
        (@RequestParam("file") MultipartFile file) throws IOException,TikaException 
    {
        DocumentResponse document = documentService.uploadDocument(file);

        return ResponseEntity.ok(document);
    }

    @GetMapping
    public ResponseEntity<List<DocumentResponse>> getAllDocuments() 
    {
        List<DocumentResponse> documents = documentService.getAllDocuments();

        return ResponseEntity.ok(documents);
    }

    @GetMapping("/{documentId}")
    public ResponseEntity<DocumentResponse> getDocumentById(@PathVariable Long documentId)
    {
        DocumentResponse response = documentService.getDocumentById(documentId);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{documentId}")
    public ResponseEntity<Void> deleteDocument(@PathVariable Long documentId) throws IOException
    {
        documentService.deleteDocument(documentId);

        return ResponseEntity.noContent().build();
    }
}
