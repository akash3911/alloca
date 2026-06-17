package com.alloca.controller;

import com.alloca.dto.ReservationRequestDTO;
import com.alloca.dto.ReservationResponseDTO;
import com.alloca.service.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    @GetMapping("/{id}")
    public ReservationResponseDTO getReservation(@PathVariable UUID id) {
        return reservationService.getReservationById(id);
    }

    @GetMapping("/resource/{resourceId}")
    public List<ReservationResponseDTO> getByResource(@PathVariable UUID resourceId) {
        return reservationService.getReservationsByResource(resourceId);
    }

    @GetMapping("/user/{userId}")
    public List<ReservationResponseDTO> getByUser(@PathVariable String userId) {
        return reservationService.getReservationsByUser(userId);
    }

    @PostMapping
    public ResponseEntity<ReservationResponseDTO> createReservation(
            @Valid @RequestBody ReservationRequestDTO dto,
            @RequestParam(defaultValue = "pessimistic") String lockMode) {
        
        ReservationResponseDTO response;
        if ("optimistic".equalsIgnoreCase(lockMode)) {
            response = reservationService.createReservationOptimistic(dto);
        } else {
            response = reservationService.createReservationPessimistic(dto);
        }
        
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelReservation(@PathVariable UUID id) {
        reservationService.cancelReservation(id);
    }
}
