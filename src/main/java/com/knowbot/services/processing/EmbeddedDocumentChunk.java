package com.knowbot.services.processing;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter 
@AllArgsConstructor 
public class EmbeddedDocumentChunk 
{
    private DocumentChunk chunk;
    private float[] embedding;
}
