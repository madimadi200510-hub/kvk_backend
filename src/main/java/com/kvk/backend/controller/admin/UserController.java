package com.kvk.backend.controller.admin;

import com.kvk.backend.auth.controller.dto.UserResponse;
import com.kvk.backend.auth.service.AuthService;
import com.kvk.backend.auth.service.UserService;
import com.kvk.backend.dto.admin.UserUpdateStatusDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

import java.util.UUID;

@RestController("adminUserController")
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final AuthService authService;

    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(userService.findAllUsers().stream()
                .map(authService::toUserResponse)
                .collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable UUID id) {
        return ResponseEntity.ok(authService.getCurrentUser(id)); // Leverage authService mapping logic
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<String> updateUserStatus(@PathVariable UUID id, @RequestBody UserUpdateStatusDto dto) {
        userService.updateUserStatus(id, dto.getStatus());
        return ResponseEntity.ok("User status updated to " + dto.getStatus().name());
    }
}
