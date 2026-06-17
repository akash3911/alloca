package com.alloca.service;

import com.alloca.dto.ResourceDTO;
import com.alloca.entity.Resource;
import com.alloca.exception.ResourceNotFoundException;
import com.alloca.repository.ResourceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ResourceService {

    private final ResourceRepository resourceRepository;
    private final AuditService auditService;

    public List<ResourceDTO> getAllResources() {
        return resourceRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public ResourceDTO getResourceById(UUID id) {
        return resourceRepository.findById(id)
                .map(this::convertToDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Resource not found with id: " + id));
    }

    @Transactional
    public ResourceDTO createResource(ResourceDTO dto) {
        Resource resource = Resource.builder()
                .name(dto.getName())
                .type(dto.getType())
                .description(dto.getDescription())
                .status(dto.getStatus())
                .build();
        Resource saved = resourceRepository.save(resource);
        auditService.log("SYSTEM", "RESOURCE_CREATED", "Created resource: " + saved.getName());
        return convertToDTO(saved);
    }

    @Transactional
    public ResourceDTO updateResource(UUID id, ResourceDTO dto) {
        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resource not found with id: " + id));
        
        resource.setName(dto.getName());
        resource.setType(dto.getType());
        resource.setDescription(dto.getDescription());
        resource.setStatus(dto.getStatus());
        
        Resource updated = resourceRepository.save(resource);
        auditService.log("SYSTEM", "RESOURCE_UPDATED", "Updated resource: " + updated.getName());
        return convertToDTO(updated);
    }

    @Transactional
    public void deleteResource(UUID id) {
        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resource not found with id: " + id));
        resourceRepository.delete(resource);
        auditService.log("SYSTEM", "RESOURCE_DELETED", "Deleted resource: " + resource.getName());
    }

    private ResourceDTO convertToDTO(Resource resource) {
        return ResourceDTO.builder()
                .id(resource.getId())
                .name(resource.getName())
                .type(resource.getType())
                .description(resource.getDescription())
                .status(resource.getStatus())
                .createdAt(resource.getCreatedAt())
                .updatedAt(resource.getUpdatedAt())
                .build();
    }
}
