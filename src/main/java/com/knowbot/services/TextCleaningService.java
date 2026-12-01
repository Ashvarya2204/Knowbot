package com.knowbot.services;

import org.springframework.stereotype.Service;

@Service
public class TextCleaningService 
{
    public String cleanText(String extractedText)
    {
        if(extractedText == null || extractedText.isBlank())
        {
            return "";
        }

        String normalizedText = extractedText.replace("\r\n","\n")
                                             .replace("\r","\n");
        normalizedText = normalizedText.replaceAll("[\\p{Cntrl}&&[^\\n\\t]]","");

        String[] lines = normalizedText.split("\n");

        StringBuilder cleanedText = new StringBuilder();

        for(String line : lines)
        {
           String cleanedLine = line
                    .replaceAll("[\\p{Zs}\\t]+", " ")
                    .trim();

            if (cleanedLine.isEmpty()) 
            {
                if (cleanedText.length() > 0
                        && !cleanedText.toString().endsWith("\n\n")) 
                {

                    cleanedText.append("\n");
                }
            } 
            else 
            {
                if (cleanedText.length() > 0
                        && !cleanedText.toString().endsWith("\n")) 
                {

                    cleanedText.append("\n");
                }
                cleanedText.append(cleanedLine);
            }
        }
    
          return cleanedText.toString().trim();                                   
    }
}
