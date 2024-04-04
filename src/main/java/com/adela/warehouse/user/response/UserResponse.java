package com.adela.warehouse.user.response;

import com.adela.warehouse.user.Role;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserResponse {

    private Integer id;
    private String firstName;
    private String lastName;
    private String email;
    private Role role;
}
