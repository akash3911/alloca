package com.alloca.dto;

import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservationResponseDTO {
    private UUID id;
    private UUID resourceId;
    private String resourceName;
    private String userId;
    private OffsetDateTime startTime;
    private OffsetDateTime endTime;
    private String status;
    private OffsetDateTime createdAt;
}
