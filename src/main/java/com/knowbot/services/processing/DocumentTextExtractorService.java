package com.knowbot.services.processing;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import org.apache.tika.exception.TikaException;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.sax.BodyContentHandler;
import org.springframework.stereotype.Service;
import org.xml.sax.SAXException;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.ParseContext;

@Service 
public class DocumentTextExtractorService 
{
    public String extractText(String storagePath)
            throws IOException
{

        Path filePath = Path.of("knowbot-storage")
                .toAbsolutePath()
                .normalize()
                .resolve(storagePath)
                .normalize();

        if (!Files.exists(filePath) || !Files.isRegularFile(filePath)) {
            throw new IOException("Document file not found: " + filePath);
        }

     try (InputStream inputStream = Files.newInputStream(filePath)) 
     {

        AutoDetectParser parser = new AutoDetectParser();

        BodyContentHandler handler = new BodyContentHandler(-1);

        Metadata metadata = new Metadata();

        ParseContext context = new ParseContext();

        parser.parse(inputStream, handler, metadata, context);

        String extractedText = handler.toString();

        System.out.println("Detected content type: "
                + metadata.get("Content-Type"));

        System.out.println("Extracted text length: "
                + extractedText.length());

        if (extractedText.isBlank()) {
                throw new IOException("PDF parser returned empty text.");
        }

        return extractedText;

       } 
       catch (SAXException | TikaException e) 
       {

          throw new IOException("Unable to parse document.", e);
       }
    }

}
