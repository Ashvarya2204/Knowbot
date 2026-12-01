package com.knowbot.services;

import com.knowbot.mappers.DocumentMapper;
import com.knowbot.repository.DocumentRepository;
import com.knowbot.services.validation.DocumentContentValidator;
import com.knowbot.services.validation.DocumentValidator;
import java.io.IOException;
import java.util.List;
import org.apache.tika.exception.TikaException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import com.knowbot.dto.responsedto.DocumentResponse;
import com.knowbot.entities.DocumentEntity;
import com.knowbot.entities.User;
import com.knowbot.repository.UserRepository;

@Service 
public class DocumentService 
{
    private final DocumentProcessingService documentProcessingService;
    private final DocumentMapper documentMapper;
    private final DocumentRepository documentRepository;
    private final DocumentContentValidator documentContentValidator;
    private final DocumentValidator documentValidator;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;

    DocumentService(DocumentValidator documentValidator, 
        DocumentContentValidator documentContentValidator,
        UserRepository userRepository,
        DocumentProcessingService documentProcessingService,
        DocumentRepository documentRepository, 
        DocumentMapper documentMapper,
        FileStorageService fileStorageService) 
    {
        this.documentValidator = documentValidator;
        this.documentContentValidator = documentContentValidator;
        this.userRepository = userRepository;
        this.documentRepository = documentRepository;
        this.documentMapper = documentMapper;
        this.documentProcessingService = documentProcessingService;
        this.fileStorageService = fileStorageService;
    }

    @Value("${knowbot.dev-user-id}")
    private Long devUserId;

    public DocumentResponse uploadDocument(MultipartFile file) throws IOException,TikaException 
    {
       documentValidator.validate(file);

       documentContentValidator.validateContent(file);

       User user = userRepository.findById(devUserId)
                                 .orElseThrow(()->new RuntimeException("User not found"));

       String storagePath = fileStorageService.storeFile(file,user.getId());

       DocumentEntity document = new DocumentEntity();

       try
       {
          document.setUser(user);
          document.setFilename(file.getOriginalFilename());
          document.setStoragePath(storagePath);
          document.setFileType(file.getContentType());
          document.setStatus("PROCESSING");

          DocumentEntity savedDocument = documentRepository.save(document);

          documentProcessingService.processDocument(savedDocument);

          savedDocument.setStatus("PROCESSED");

          documentRepository.save(savedDocument);

          return documentMapper.toResponse(savedDocument);
       }
      catch (IOException | TikaException | RuntimeException exception) {

        document.setStatus("FAILED");
        documentRepository.save(document);

        throw exception;
    }
    }

    public List<DocumentResponse> getAllDocuments()
    {
        List<DocumentEntity> documents = documentRepository.findAllByUser_Id(devUserId);

        return documents.stream()
                        .map(documentMapper::toResponse)
                        .toList();
    }

    public DocumentResponse getDocumentById(Long documentId) 
    {

        DocumentEntity document =
                documentRepository.findByIdAndUser_Id(
                        documentId,
                        devUserId
                ).orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Document not found"
                        )
                );

        return documentMapper.toResponse(document);
    }

    public void deleteDocument(Long documentId) throws IOException 
    {
        DocumentEntity document = documentRepository.findByIdAndUser_Id(documentId,devUserId).
                                         orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND,"Document not found"));

        fileStorageService.deleteFile(document.getStoragePath());
        
        documentRepository.delete(document);
    }
    
    public DocumentEntity getDocument(Long documentId, Long userId) {

    return documentRepository
            .findByIdAndUser_Id(documentId, userId)
            .orElseThrow(() ->
                    new RuntimeException("Document not found")
            );
}
    
}
 