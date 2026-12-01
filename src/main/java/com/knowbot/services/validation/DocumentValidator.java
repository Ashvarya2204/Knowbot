package com.knowbot.services.validation;

import java.util.Set;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import java.util.Locale;

@Component 
public class DocumentValidator 
{
    private static final long MAX_FILE_SIZE = 10*1024*1024;
    
    private static final Set<String> ALLOWED_EXTENSIONS =
     Set.of("pdf","docx","txt");
    
    public void validate(MultipartFile file)
    {
        if(file==null)
        {
            throw new IllegalArgumentException("Please upload a document");
        }

        if(file.isEmpty())
        {
            throw new IllegalArgumentException("Upload file cannot be empty");
        }

        if(file.getSize() > MAX_FILE_SIZE)
        {
            throw new IllegalArgumentException("File size cannot exceed 10 MB");
        }

        String filename = file.getOriginalFilename();

        if(filename == null || filename.isBlank())
        {
            throw new IllegalArgumentException("Invalid filename");
        }

        int lastDotIndex = filename.lastIndexOf(".");

        if(lastDotIndex <= 0 || lastDotIndex == filename.length()-1)
        {
            throw new IllegalArgumentException("File must have a valid etension");
        }
        
        String extension = filename.substring(lastDotIndex+1).toLowerCase(Locale.ROOT);

        if(!ALLOWED_EXTENSIONS.contains(extension))
        {
            throw new IllegalArgumentException("Only PDF,DOCX and TXT files are suppported");
        }
    }
}
