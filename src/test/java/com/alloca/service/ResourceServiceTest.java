package com.alloca.service;

import com.alloca.dto.ResourceDTO;
import com.alloca.entity.Resource;
import com.alloca.repository.ResourceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ResourceServiceTest {

    @Mock
    private ResourceRepository resourceRepository;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private ResourceService resourceService;

    @Test
    void createResource_Success() {
        ResourceDTO dto = ResourceDTO.builder()
                .name("Lab 101")
                .type("LAB")
                .status("AVAILABLE")
                .build();

        when(resourceRepository.save(any(Resource.class))).thenAnswer(invocation -> {
            Resource r = invocation.getArgument(0);
            r.setId(UUID.randomUUID());
            r.setCreatedAt(java.time.OffsetDateTime.now());
            r.setUpdatedAt(java.time.OffsetDateTime.now());
            return r;
        });

        ResourceDTO result = resourceService.createResource(dto);

        assertNotNull(result.getId());
        assertEquals("Lab 101", result.getName());
        verify(resourceRepository).save(any());
        verify(auditService).log(any(), any(), any());
    }

    @Test
    void getResourceById_Success() {
        UUID id = UUID.randomUUID();
        Resource resource = Resource.builder()
                .id(id)
                .name("Room B")
                .build();

        when(resourceRepository.findById(id)).thenReturn(Optional.of(resource));

        ResourceDTO result = resourceService.getResourceById(id);

        assertEquals("Room B", result.getName());
    }
}
