package org.my.expensetrackerapi.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.my.expensetrackerapi.dto.user.UserRequest;
import org.my.expensetrackerapi.dto.user.UserResponse;
import org.my.expensetrackerapi.entity.User;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "username", ignore = true)
    @Mapping(target = "passwordHash", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "account", ignore = true)
    @Mapping(target = "records", ignore = true)
    @Mapping(target = "name", expression = "java(request.name().trim())")
    User toEntity(UserRequest request);

    UserResponse toResponse(User user);
}