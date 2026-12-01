package com.knowbot.services.processing;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter 
@AllArgsConstructor 
public class DocumentChunk 
{
    private int chunkIndex;
    private String content;
    private Long userId;
    private Long documentId;
    private String filename;
}
