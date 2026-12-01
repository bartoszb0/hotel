package com.bd.hotelapp.reservation.controller;

import com.bd.hotelapp.common.web.ApiPaths;
import com.bd.hotelapp.reservation.domain.command.CreateMyReservationCommand;
import com.bd.hotelapp.reservation.domain.command.CreateReservationCommand;
import com.bd.hotelapp.reservation.domain.command.ReservationLookupCommand;
import com.bd.hotelapp.reservation.domain.dto.CreateMyReservationRequest;
import com.bd.hotelapp.reservation.domain.dto.CreateReservationRequest;
import com.bd.hotelapp.reservation.domain.dto.ReservationLookupRequest;
import com.bd.hotelapp.reservation.domain.dto.ReservationResponse;
import com.bd.hotelapp.reservation.domain.entity.Reservation;
import com.bd.hotelapp.reservation.mapper.ReservationMapper;
import com.bd.hotelapp.reservation.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(ApiPaths.V1 + "/reservations")
public class ReservationController {

    private final ReservationMapper reservationMapper;
    private final ReservationService reservationService;

    public ReservationController(ReservationMapper reservationMapper, ReservationService reservationService) {
        this.reservationMapper = reservationMapper;
        this.reservationService = reservationService;
    }

    @PostMapping
    public ResponseEntity<ReservationResponse> createReservation(
            @RequestBody @Valid CreateReservationRequest createReservationRequest
    ) {
        CreateReservationCommand createReservationCommand = reservationMapper.toCommand(createReservationRequest);
        Reservation reservation = reservationService.createReservation(createReservationCommand);
        ReservationResponse reservationResponse = reservationMapper.toResponse(reservation);
        return new ResponseEntity<>(reservationResponse, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponse> getReservation(@PathVariable UUID id) {
        Reservation reservation = reservationService.getReservation(id);
        ReservationResponse reservationResponse = reservationMapper.toResponse(reservation);
        return new ResponseEntity<>(reservationResponse, HttpStatus.OK);
    }

    @GetMapping("/me")
    public ResponseEntity<List<ReservationResponse>> getMyReservations(@AuthenticationPrincipal Jwt jwt) {
        List<Reservation> reservations = reservationService.getMyReservations(UUID.fromString(jwt.getSubject()));
        List<ReservationResponse> reservationResponses = reservationMapper.toResponse(reservations);
        return new ResponseEntity<>(reservationResponses, HttpStatus.OK);
    }

    @GetMapping("/me/{reservationId}")
    public ResponseEntity<ReservationResponse> getMyReservation(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID reservationId
    ) {
        Reservation reservation = reservationService.getMyReservation(
                UUID.fromString(jwt.getSubject()),
                reservationId
        );
        ReservationResponse reservationResponse = reservationMapper.toResponse(reservation);
        return new ResponseEntity<>(reservationResponse, HttpStatus.OK);
    }

    @PostMapping("/me")
    public ResponseEntity<ReservationResponse> createMyReservation(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody @Valid CreateMyReservationRequest createMyReservationRequest
    ) {
        CreateMyReservationCommand createMyReservationCommand = reservationMapper.toCommand(
                createMyReservationRequest,
                UUID.fromString(jwt.getSubject())
        );
        Reservation reservation = reservationService.createMyReservation(createMyReservationCommand);
        ReservationResponse reservationResponse = reservationMapper.toResponse(reservation);
        return new ResponseEntity<>(reservationResponse, HttpStatus.CREATED);
    }

    @PostMapping("/me/{reservationId}/cancel")
    public ResponseEntity<ReservationResponse> cancelMyReservation(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID reservationId
    ) {
        Reservation reservation = reservationService.cancelMyReservation(UUID.fromString(jwt.getSubject()), reservationId);
        ReservationResponse reservationResponse = reservationMapper.toResponse(reservation);
        return new ResponseEntity<>(reservationResponse, HttpStatus.OK);
    }

    @PostMapping("/{reservationId}/cancel")
    public ResponseEntity<ReservationResponse> cancelReservation(@PathVariable UUID reservationId) {
        Reservation reservation = reservationService.cancelReservation(reservationId);
        ReservationResponse reservationResponse = reservationMapper.toResponse(reservation);
        return new ResponseEntity<>(reservationResponse, HttpStatus.OK);
    }

    @GetMapping()
    public ResponseEntity<List<ReservationResponse>> getAllReservations() {
        List<Reservation> reservations = reservationService.getAllReservations();
        List<ReservationResponse> reservationResponses = reservationMapper.toResponse(reservations);
        return new ResponseEntity<>(reservationResponses, HttpStatus.OK);
    }

    @PostMapping("/lookup")
    public ResponseEntity<ReservationResponse> lookupReservation(
            @RequestBody @Valid ReservationLookupRequest reservationLookupRequest
    ) {
        ReservationLookupCommand reservationLookupCommand = reservationMapper.toCommand(reservationLookupRequest);
        Reservation reservation = reservationService.lookupReservation(reservationLookupCommand);
        ReservationResponse reservationResponse = reservationMapper.toResponse(reservation);
        return new ResponseEntity<>(reservationResponse, HttpStatus.OK);
    }
}
