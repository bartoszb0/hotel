package com.bd.hotelapp.user.mapper;

import com.bd.hotelapp.user.domain.command.CreateStaffCommand;
import com.bd.hotelapp.user.domain.dto.CreateStaffRequest;
import com.bd.hotelapp.user.domain.dto.UserResponse;
import com.bd.hotelapp.user.domain.entity.User;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserResponse toResponse(User user);

    List<UserResponse> toResponse(List<User> users);

    CreateStaffCommand toCommand(CreateStaffRequest createStaffRequest);
}
