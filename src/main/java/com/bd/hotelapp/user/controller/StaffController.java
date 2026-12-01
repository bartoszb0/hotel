package com.bd.hotelapp.user.controller;

import com.bd.hotelapp.common.web.ApiPaths;
import com.bd.hotelapp.user.domain.command.CreateStaffCommand;
import com.bd.hotelapp.user.domain.dto.CreateStaffRequest;
import com.bd.hotelapp.user.domain.dto.UserResponse;
import com.bd.hotelapp.user.domain.entity.User;
import com.bd.hotelapp.user.mapper.UserMapper;
import com.bd.hotelapp.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(ApiPaths.V1 + "/staff")
public class StaffController {

    private final UserService userService;
    private final UserMapper userMapper;

    public StaffController(UserService userService, UserMapper userMapper) {
        this.userService = userService;
        this.userMapper = userMapper;
    }

    @GetMapping
    public ResponseEntity<List<UserResponse>> getStaffAccounts() {
        List<User> users = userService.getStaffAccounts();
        List<UserResponse> userResponses = userMapper.toResponse(users);
        return new ResponseEntity<>(userResponses, HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<UserResponse> createStaffAccount(
            @RequestBody @Valid CreateStaffRequest createStaffRequest
    ) {
        CreateStaffCommand createStaffCommand = userMapper.toCommand(createStaffRequest);
        User user = userService.createStaffAccount(createStaffCommand);
        UserResponse userResponse = userMapper.toResponse(user);
        return new ResponseEntity<>(userResponse, HttpStatus.CREATED);
    }

    @DeleteMapping("/{staffId}")
    public ResponseEntity<Void> deleteStaffAccount(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID staffId
    ) {
        UUID currentUserId = UUID.fromString(jwt.getSubject());
        userService.deleteStaffAccount(currentUserId, staffId);
        return ResponseEntity.noContent().build();
    }
}
