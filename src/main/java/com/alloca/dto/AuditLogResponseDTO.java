package com.alloca.dto;

import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLogResponseDTO {
    private UUID id;
    private String userId;
    private String action;
    private OffsetDateTime timestamp;
    private String metadata;
}
