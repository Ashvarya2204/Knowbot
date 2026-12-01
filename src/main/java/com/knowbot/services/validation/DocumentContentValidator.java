package com.knowbot.services.validation;

import java.io.IOException;
import java.util.Map;
import org.apache.tika.Tika;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component 
public class DocumentContentValidator 
{
    private final Tika tika = new Tika();
    
    private static final Map<String,String> ALLOWED_TYPES = Map.of(
        "pdf","application/pdf",
        "docx","application/vnd.openxmlformats-officedocument.wordprocessingml.document",
        "txt","text/plain"
    );

    public void validateContent(MultipartFile file) throws IOException
    {
        String filename = file.getOriginalFilename();

        String extension = filename.substring(
            filename.lastIndexOf('.')+1
        ).toLowerCase(java.util.Locale.ROOT);

        String detectedType  = tika.detect(file.getInputStream());

        String expectedType = ALLOWED_TYPES.get(extension);

        if(expectedType == null || !expectedType.equals(detectedType))
        {
            throw new IllegalArgumentException("File Content does not match its extension");
        }
    }
}
