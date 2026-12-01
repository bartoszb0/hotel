package com.bd.hotelapp.user.domain.command;

public record CreateStaffCommand(
        String email,
        String password
) {
}
