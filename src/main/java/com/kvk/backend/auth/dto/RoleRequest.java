package com.kvk.backend.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RoleRequest {

    @NotBlank(message = "Роль обязательна")
    private String role; // CUSTOMER, CONTRACTOR, SUPERVISOR
}
