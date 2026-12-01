package com.bd.hotelapp.user.repository;

import com.bd.hotelapp.user.domain.entity.User;
import com.bd.hotelapp.user.domain.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    boolean existsByEmail(String email);

    Optional<User> findByEmail(String email);

    boolean existsByRole(UserRole role);

    List<User> findByRole(UserRole role);
}
