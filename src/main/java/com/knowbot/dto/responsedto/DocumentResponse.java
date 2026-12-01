package com.knowbot.dto.responsedto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder 
@AllArgsConstructor 
public class DocumentResponse 
{
  private Long id;
  private String filename;
  private  String fileType;
  private String status;
   private LocalDateTime createdAt;
}
