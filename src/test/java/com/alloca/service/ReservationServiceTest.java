package com.alloca.service;

import com.alloca.dto.ReservationRequestDTO;
import com.alloca.dto.ReservationResponseDTO;
import com.alloca.entity.Reservation;
import com.alloca.entity.ReservationStatus;
import com.alloca.entity.Resource;
import com.alloca.exception.ReservationConflictException;
import com.alloca.repository.ReservationRepository;
import com.alloca.repository.ResourceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private ResourceRepository resourceRepository;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private ReservationService reservationService;

    private Resource resource;
    private ReservationRequestDTO requestDTO;
    private UUID resourceId;

    @BeforeEach
    void setUp() {
        resourceId = UUID.randomUUID();
        resource = Resource.builder()
                .id(resourceId)
                .name("Meeting Room A")
                .status("AVAILABLE")
                .build();

        requestDTO = ReservationRequestDTO.builder()
                .resourceId(resourceId)
                .userId("user-123")
                .startTime(OffsetDateTime.now().plusHours(1))
                .endTime(OffsetDateTime.now().plusHours(2))
                .build();
    }

    @Test
    void createReservation_Success() {
        when(resourceRepository.findByIdWithPessimisticLock(resourceId)).thenReturn(Optional.of(resource));
        when(reservationRepository.existsOverlapping(any(), any(), any(), any())).thenReturn(false);
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> {
            Reservation r = invocation.getArgument(0);
            r.setId(UUID.randomUUID());
            r.setCreatedAt(OffsetDateTime.now());
            return r;
        });

        ReservationResponseDTO response = reservationService.createReservationPessimistic(requestDTO);

        assertNotNull(response);
        assertEquals(resourceId, response.getResourceId());
        assertEquals("CONFIRMED", response.getStatus());
        verify(reservationRepository).save(any());
        verify(auditService).log(any(), any(), any());
    }

    @Test
    void createReservation_Conflict_ThrowsException() {
        when(resourceRepository.findByIdWithPessimisticLock(resourceId)).thenReturn(Optional.of(resource));
        when(reservationRepository.existsOverlapping(any(), any(), any(), any())).thenReturn(true);

        assertThrows(ReservationConflictException.class, () -> 
            reservationService.createReservationPessimistic(requestDTO)
        );

        verify(reservationRepository, never()).save(any());
    }
}
