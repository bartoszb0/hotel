package com.bd.hotelapp.reservation.service;

import com.bd.hotelapp.reservation.domain.command.CreateMyReservationCommand;
import com.bd.hotelapp.reservation.domain.command.CreateReservationCommand;
import com.bd.hotelapp.reservation.domain.command.ReservationLookupCommand;
import com.bd.hotelapp.reservation.domain.entity.Reservation;

import java.util.List;
import java.util.UUID;

public interface ReservationService {

    // create

    Reservation createReservation(CreateReservationCommand createReservationCommand);

    Reservation createMyReservation(CreateMyReservationCommand createMyReservationCommand);

    // read

    List<Reservation> getAllReservations();

    Reservation getReservation(UUID id);

    Reservation lookupReservation(ReservationLookupCommand reservationLookupCommand);

    List<Reservation> getMyReservations(UUID userId);

    Reservation getMyReservation(UUID userId, UUID reservationId);

    // cancel

    Reservation cancelReservation(UUID id);

    Reservation cancelMyReservation(UUID userId, UUID reservationId);
}
