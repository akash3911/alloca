package com.alloca.service;

import com.alloca.dto.AuditLogResponseDTO;
import com.alloca.entity.AuditLog;
import com.alloca.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    @Transactional
    public void log(String userId, String action, String metadata) {
        AuditLog auditLog = AuditLog.builder()
                .userId(userId)
                .action(action)
                .timestamp(OffsetDateTime.now())
                .metadata(metadata)
                .build();
        auditLogRepository.save(auditLog);
    }

    public List<AuditLogResponseDTO> getAllAuditLogs() {
        return auditLogRepository.findAllByOrderByTimestampDesc().stream()
                .map(log -> AuditLogResponseDTO.builder()
                        .id(log.getId())
                        .userId(log.getUserId())
                        .action(log.getAction())
                        .timestamp(log.getTimestamp())
                        .metadata(log.getMetadata())
                        .build())
                .collect(Collectors.toList());
    }
}
