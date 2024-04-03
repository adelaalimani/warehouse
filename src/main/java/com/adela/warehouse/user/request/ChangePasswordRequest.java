package com.adela.warehouse.user.request;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class ChangePasswordRequest {
    @NotNull(message = "Current password required")
    private String currentPassword;

    @NotNull(message = "New password required")
    private String newPassword;
}
