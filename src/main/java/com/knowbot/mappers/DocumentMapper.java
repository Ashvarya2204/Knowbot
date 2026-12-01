package com.knowbot.mappers;

import org.springframework.stereotype.Component;

import com.knowbot.dto.responsedto.DocumentResponse;
import com.knowbot.entities.DocumentEntity;

@Component 
public class DocumentMapper 
{
    public DocumentResponse toResponse(DocumentEntity document)
    {
        return DocumentResponse.builder()
                          .id(document.getId())
                          .filename(document.getFilename())
                          .fileType(document.getFileType())
                          .status(document.getStatus())
                          .createdAt(document.getCreatedAt())
                          .build();
    }
}
