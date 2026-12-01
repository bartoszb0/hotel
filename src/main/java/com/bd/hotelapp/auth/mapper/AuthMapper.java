package com.bd.hotelapp.auth.mapper;

import com.bd.hotelapp.auth.domain.command.LoginCommand;
import com.bd.hotelapp.auth.domain.command.RegisterCommand;
import com.bd.hotelapp.auth.domain.dto.ChangePasswordRequest;
import com.bd.hotelapp.auth.domain.dto.LoginRequest;
import com.bd.hotelapp.auth.domain.dto.RegisterRequest;
import com.bd.hotelapp.user.domain.command.ChangePasswordCommand;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface AuthMapper {
    RegisterCommand toCommand(RegisterRequest registerRequest);

    LoginCommand toCommand(LoginRequest loginRequest);

    ChangePasswordCommand toCommand(ChangePasswordRequest changePasswordRequest, UUID userId);
}
