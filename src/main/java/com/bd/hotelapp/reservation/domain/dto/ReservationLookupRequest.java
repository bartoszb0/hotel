package com.bd.hotelapp.reservation.domain.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record ReservationLookupRequest(
        @NotNull(message = "Reservation ID is required")
        UUID reservationId,

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        @Size(max = 255, message = "Email can not be longer than 255 characters")
        String email
) {
}
