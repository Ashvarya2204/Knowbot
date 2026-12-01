package com.knowbot.dto.responsedto;

import java.time.LocalDateTime;
import com.knowbot.entities.Role;

public record MessageResponse(
        Long id,
        Role role,
        String content,
        LocalDateTime createdAt
) {}