package com.adela.warehouse.mapper;

import com.adela.warehouse.user.User;
import com.adela.warehouse.user.request.PersistUserRequest;
import com.adela.warehouse.user.response.UserResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface UserMapper {

   UserResponse userToUserResponse(User user);

  default String encodePassword(PersistUserRequest request, PasswordEncoder passwordEncoder) {
    return passwordEncoder.encode(request.getPassword());
  }

  @Mapping(target = "password", expression = "java(encodePassword(request, passwordEncoder))")
  @Mapping(target = "id", ignore = true)
  void updateUserFromRequest(PersistUserRequest request, PasswordEncoder passwordEncoder, @MappingTarget User user);

}
