package com.bd.hotelapp.user.service.impl;

import com.bd.hotelapp.guest.domain.entity.Guest;
import com.bd.hotelapp.guest.util.EmailNormalizer;
import com.bd.hotelapp.user.domain.command.ChangePasswordCommand;
import com.bd.hotelapp.user.domain.command.CreateStaffCommand;
import com.bd.hotelapp.user.domain.entity.User;
import com.bd.hotelapp.user.domain.entity.UserRole;
import com.bd.hotelapp.user.exception.*;
import com.bd.hotelapp.user.repository.UserRepository;
import com.bd.hotelapp.user.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {

    private static final int MAX_PASSWORD_BYTES = 72;

    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;

    public UserServiceImpl(PasswordEncoder passwordEncoder, UserRepository userRepository) {
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public User createGuestAccount(String email, String rawPassword, Guest guest) {
        return createAccount(email, rawPassword, UserRole.GUEST, guest);
    }

    @Override
    @Transactional
    public User createStaffAccount(CreateStaffCommand createStaffCommand) {
        return createAccount(createStaffCommand.email(), createStaffCommand.password(), UserRole.STAFF, null);
    }

    @Override
    @Transactional
    public User getUserByEmail(String email) {
        String normalizedEmail = EmailNormalizer.normalize(email);
        return userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new UserNotFoundException(normalizedEmail));
    }

    @Override
    @Transactional
    public UUID getGuestId(UUID userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));

        if (user.getGuest() == null) throw new IllegalStateException("User has no guest profile.");

        return user.getGuest().getId();
    }

    @Override
    @Transactional
    public List<User> getStaffAccounts() {
        return userRepository.findByRole(UserRole.STAFF);
    }

    @Override
    @Transactional
    public void deleteStaffAccount(UUID currentUserId, UUID staffId) {
        if (currentUserId.equals(staffId)) {
            throw new CannotDeleteOwnAccountException();
        }

        User user = userRepository.findById(staffId).orElseThrow(() -> new UserNotFoundException(staffId));

        if (user.getRole() != UserRole.STAFF) {
            throw new UserNotFoundException(staffId);
        }

        userRepository.delete(user);
    }

    @Override
    @Transactional
    public void changePassword(ChangePasswordCommand changePasswordCommand) {
        UUID userId = changePasswordCommand.userId();

        User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));

        if (!passwordEncoder.matches(changePasswordCommand.currentPassword(), user.getPasswordHash())) {
            throw new InvalidCurrentPasswordException();
        }

        validatePasswordLength(changePasswordCommand.newPassword());

        if (passwordEncoder.matches(changePasswordCommand.newPassword(), user.getPasswordHash())) {
            throw new NewPasswordSameAsCurrentException();
        }

        user.changePasswordHash(passwordEncoder.encode(changePasswordCommand.newPassword()));

        userRepository.save(user);
    }


    private User createAccount(String email, String rawPassword, UserRole role, Guest guest) {
        String normalizedEmail = EmailNormalizer.normalize(email);
        validatePasswordLength(rawPassword);
        validateEmailNotTaken(normalizedEmail);

        User user = new User(normalizedEmail, passwordEncoder.encode(rawPassword), role, guest);
        return userRepository.save(user);
    }

    // BCrypt limit is 72 bytes, not chars - Polish
    private void validatePasswordLength(String rawPassword) {
        if (rawPassword.getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES)
            throw new PasswordTooLongException();
    }

    private void validateEmailNotTaken(String email) {
        if (userRepository.existsByEmail(email)) throw new UserWithEmailAlreadyExistsException(email);
    }
}
