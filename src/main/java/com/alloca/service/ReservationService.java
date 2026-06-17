package com.alloca.service;

import com.alloca.dto.ReservationRequestDTO;
import com.alloca.dto.ReservationResponseDTO;
import com.alloca.entity.Reservation;
import com.alloca.entity.ReservationStatus;
import com.alloca.entity.Resource;
import com.alloca.exception.ReservationConflictException;
import com.alloca.exception.ResourceNotFoundException;
import com.alloca.repository.ReservationRepository;
import com.alloca.repository.ResourceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final ResourceRepository resourceRepository;
    private final AuditService auditService;

    public List<ReservationResponseDTO> getReservationsByResource(UUID resourceId) {
        return reservationRepository.findByResourceId(resourceId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<ReservationResponseDTO> getReservationsByUser(String userId) {
        return reservationRepository.findByUserId(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public ReservationResponseDTO getReservationById(UUID id) {
        return reservationRepository.findById(id)
                .map(this::convertToDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + id));
    }

    /**
     * Creates a reservation using Pessimistic Locking.
     * It locks the resource record for the duration of the transaction.
     */
    @Transactional
    public ReservationResponseDTO createReservationPessimistic(ReservationRequestDTO dto) {
        log.info("Creating reservation (Pessimistic) for resource: {} by user: {}", dto.getResourceId(), dto.getUserId());
        
        // 1. Lock the resource record
        Resource resource = resourceRepository.findByIdWithPessimisticLock(dto.getResourceId())
                .orElseThrow(() -> new ResourceNotFoundException("Resource not found"));

        // 2. Check for overlaps
        validateNoOverlap(dto);

        // 3. Create reservation
        Reservation reservation = buildReservation(dto, resource);
        Reservation saved = reservationRepository.save(reservation);

        auditService.log(dto.getUserId(), "RESERVATION_CREATED_PESSIMISTIC", "Created reservation: " + saved.getId());
        return convertToDTO(saved);
    }

    /**
     * Creates a reservation using Optimistic Locking.
     * It relies on the @Version column in the Resource entity.
     * We trigger a version update on the resource to detect concurrent changes.
     */
    @Transactional
    public ReservationResponseDTO createReservationOptimistic(ReservationRequestDTO dto) {
        log.info("Creating reservation (Optimistic) for resource: {} by user: {}", dto.getResourceId(), dto.getUserId());

        // 1. Fetch the resource (standard read)
        Resource resource = resourceRepository.findById(dto.getResourceId())
                .orElseThrow(() -> new ResourceNotFoundException("Resource not found"));

        // 2. Check for overlaps
        validateNoOverlap(dto);

        // 3. Update resource version to trigger optimistic lock check
        // Any change to the resource entity will increment the version
        resource.setStatus(resource.getStatus()); // Dummy update to increment version
        resourceRepository.save(resource);

        // 4. Create reservation
        Reservation reservation = buildReservation(dto, resource);
        Reservation saved = reservationRepository.save(reservation);

        auditService.log(dto.getUserId(), "RESERVATION_CREATED_OPTIMISTIC", "Created reservation: " + saved.getId());
        return convertToDTO(saved);
    }

    @Transactional
    public void cancelReservation(UUID id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
        
        reservation.setStatus(ReservationStatus.CANCELLED.name());
        reservationRepository.save(reservation);
        
        auditService.log(reservation.getUserId(), "RESERVATION_CANCELLED", "Cancelled reservation: " + id);
    }

    private void validateNoOverlap(ReservationRequestDTO dto) {
        boolean overlapping = reservationRepository.existsOverlapping(
                dto.getResourceId(),
                ReservationStatus.CONFIRMED,
                dto.getStartTime(),
                dto.getEndTime()
        );

        if (overlapping) {
            throw new ReservationConflictException("Resource is already reserved for the requested time slot.");
        }
    }

    private Reservation buildReservation(ReservationRequestDTO dto, Resource resource) {
        return Reservation.builder()
                .resource(resource)
                .userId(dto.getUserId())
                .startTime(dto.getStartTime())
                .endTime(dto.getEndTime())
                .status(ReservationStatus.CONFIRMED.name())
                .build();
    }

    private ReservationResponseDTO convertToDTO(Reservation reservation) {
        return ReservationResponseDTO.builder()
                .id(reservation.getId())
                .resourceId(reservation.getResource().getId())
                .resourceName(reservation.getResource().getName())
                .userId(reservation.getUserId())
                .startTime(reservation.getStartTime())
                .endTime(reservation.getEndTime())
                .status(reservation.getStatus())
                .createdAt(reservation.getCreatedAt())
                .build();
    }
}
