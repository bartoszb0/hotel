package com.bd.hotelapp.auth.controller;

import com.bd.hotelapp.auth.domain.command.LoginCommand;
import com.bd.hotelapp.auth.domain.command.RegisterCommand;
import com.bd.hotelapp.auth.domain.dto.AuthResponse;
import com.bd.hotelapp.auth.domain.dto.ChangePasswordRequest;
import com.bd.hotelapp.auth.domain.dto.LoginRequest;
import com.bd.hotelapp.auth.domain.dto.RegisterRequest;
import com.bd.hotelapp.auth.mapper.AuthMapper;
import com.bd.hotelapp.auth.service.AuthService;
import com.bd.hotelapp.common.web.ApiPaths;
import com.bd.hotelapp.user.domain.command.ChangePasswordCommand;
import com.bd.hotelapp.user.domain.dto.UserResponse;
import com.bd.hotelapp.user.domain.entity.User;
import com.bd.hotelapp.user.mapper.UserMapper;
import com.bd.hotelapp.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping(ApiPaths.V1 + "/auth")
public class AuthController {

    private final AuthMapper authMapper;
    private final AuthService authService;
    private final UserMapper userMapper;
    private final UserService userService;

    public AuthController(AuthMapper authMapper, AuthService authService, UserMapper userMapper, UserService userService) {
        this.authMapper = authMapper;
        this.authService = authService;
        this.userMapper = userMapper;
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@RequestBody @Valid RegisterRequest registerRequest) {
        RegisterCommand registerCommand = authMapper.toCommand(registerRequest);
        User user = authService.register(registerCommand);
        UserResponse userResponse = userMapper.toResponse(user);
        return new ResponseEntity<>(userResponse, HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody @Valid LoginRequest loginRequest) {
        LoginCommand loginCommand = authMapper.toCommand(loginRequest);
        AuthResponse authResponse = authService.login(loginCommand);
        return new ResponseEntity<>(authResponse, HttpStatus.OK);
    }

    @PutMapping("/password")
    public ResponseEntity<Void> changePassword(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody @Valid ChangePasswordRequest changePasswordRequest
    ) {
        UUID userId = UUID.fromString(jwt.getSubject());
        ChangePasswordCommand changePasswordCommand = authMapper.toCommand(changePasswordRequest, userId);
        userService.changePassword(changePasswordCommand);
        return ResponseEntity.noContent().build();
    }
}
