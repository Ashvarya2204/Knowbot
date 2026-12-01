package com.knowbot.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.knowbot.entities.DocumentEntity;

public interface DocumentRepository extends JpaRepository<DocumentEntity,Long>
{
    List<DocumentEntity> findAllByUser_Id(Long userId);
    Optional<DocumentEntity> findByIdAndUser_Id(Long documentId,Long userId);

    long deleteByIdAndUser_Id(Long documetId,Long userId);
    
}
