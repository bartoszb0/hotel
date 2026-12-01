package com.bd.hotelapp.user.controller;

import com.bd.hotelapp.common.web.ApiPaths;
import com.bd.hotelapp.user.domain.dto.UserResponse;
import com.bd.hotelapp.user.domain.entity.User;
import com.bd.hotelapp.user.mapper.UserMapper;
import com.bd.hotelapp.user.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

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
}
