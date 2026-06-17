package com.alloca.controller;

import com.alloca.dto.AuditLogResponseDTO;
import com.alloca.service.AuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/audit")
@RequiredArgsConstructor
public class AuditController {

    private final AuditService auditService;

    @GetMapping
    public List<AuditLogResponseDTO> getAuditLogs() {
        return auditService.getAllAuditLogs();
    }
}
