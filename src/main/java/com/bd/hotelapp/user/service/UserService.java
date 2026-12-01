package com.bd.hotelapp.user.service;

import com.bd.hotelapp.guest.domain.entity.Guest;
import com.bd.hotelapp.user.domain.command.ChangePasswordCommand;
import com.bd.hotelapp.user.domain.command.CreateStaffCommand;
import com.bd.hotelapp.user.domain.entity.User;

import java.util.List;
import java.util.UUID;

public interface UserService {

    User createGuestAccount(String email, String rawPassword, Guest guest);

    User createStaffAccount(CreateStaffCommand createStaffCommand);

    User getUserByEmail(String email);

    UUID getGuestId(UUID userId);

    List<User> getStaffAccounts();

    void deleteStaffAccount(UUID currentUserId, UUID staffId);

    void changePassword(ChangePasswordCommand changePasswordCommand);
}
