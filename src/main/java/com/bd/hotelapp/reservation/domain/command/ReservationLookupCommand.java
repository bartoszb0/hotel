package com.bd.hotelapp.reservation.domain.command;

import java.util.UUID;

public record ReservationLookupCommand(
        UUID reservationId,
        String email
) {
}
