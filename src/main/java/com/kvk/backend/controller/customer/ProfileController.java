package com.kvk.backend.controller.customer;

import com.kvk.backend.auth.controller.dto.UserResponse;
import com.kvk.backend.auth.service.AuthService;
import com.kvk.backend.auth.service.UserService;
import com.kvk.backend.dto.profile.UpdateAvatarDto;
import com.kvk.backend.exception.InputException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController("customerProfileController")
@RequestMapping("/api/customer/profile")
@RequiredArgsConstructor
@Tag(name = "Customer Profile", description = "Управление профилем заказчика")
public class ProfileController {

    private final AuthService authService;
    private final UserService userService;

    @GetMapping("/me")
    @Operation(summary = "Получить профиль заказчика")
    public ResponseEntity<UserResponse> getMyProfile(@AuthenticationPrincipal UserDetails userDetails) {
        UUID userId = UUID.fromString(userDetails.getUsername());
        return ResponseEntity.ok(authService.getCurrentUser(userId));
    }

    @PatchMapping("/me/avatar")
    @Operation(summary = "Обновить аватар заказчика")
    public ResponseEntity<String> updateAvatar(@AuthenticationPrincipal UserDetails userDetails,
            @RequestBody UpdateAvatarDto dto) throws InputException {
        UUID userId = UUID.fromString(userDetails.getUsername());
        userService.updateAvatar(userId, dto.getMinioFileId());
        return ResponseEntity.ok("Avatar updated");
    }
}
