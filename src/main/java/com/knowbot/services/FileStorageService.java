package com.knowbot.services;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service 
public class FileStorageService 
{
      private final Path storageRoot =
            Paths.get("knowbot-storage").toAbsolutePath().normalize();

    public String storeFile(MultipartFile file,Long userId) throws IOException
    {
        Path userDirectory = storageRoot.resolve(userId.toString()).normalize();

        Files.createDirectories(userDirectory);
        
        String originalFilename = file.getOriginalFilename();

        String extension = originalFilename.substring(originalFilename.lastIndexOf('.'));

        String uniqueFilename = UUID.randomUUID()+extension;

        Path destination = userDirectory.resolve(uniqueFilename).normalize();

        if(!destination.startsWith(userDirectory))
        {
            throw new IOException("Invalid stroage path");
        }

        Files.copy(file.getInputStream(),
                        destination,
                        StandardCopyOption.REPLACE_EXISTING);

        return storageRoot.relativize(destination).toString().replace("\\","/");
    }

    public void deleteFile(String storagePath) throws IOException
    {
        Path filePath = storageRoot.resolve(storagePath).normalize();

        if(!filePath.startsWith(storageRoot))
        {
            throw new IOException("Invalid Storage path");
        }

        Files.deleteIfExists(filePath);
    }
}
