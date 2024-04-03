package com.adela.warehouse.user.request;

import com.adela.warehouse.user.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PersistUserRequest {

    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private Role role;
}
