package com.kvk.backend.dto.admin;

import com.kvk.backend.auth.model.user.UserStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserUpdateStatusDto {
    private UserStatus status;
}
