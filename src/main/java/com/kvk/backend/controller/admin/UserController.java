package com.kvk.backend.controller.admin;

import com.kvk.backend.auth.controller.dto.UserResponse;
import com.kvk.backend.auth.model.role.Role;
import com.kvk.backend.auth.model.user_role.UserRole;
import com.kvk.backend.auth.repository.UserRoleRepository;
import com.kvk.backend.auth.service.AuthService;
import com.kvk.backend.auth.service.UserService;
import com.kvk.backend.dto.admin.ChangeRoleDto;
import com.kvk.backend.dto.admin.UserUpdateStatusDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController("adminUserController")
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final AuthService authService;
    private final UserRoleRepository userRoleRepository;

    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(userService.findAllUsers().stream()
                .map(authService::toUserResponse)
                .collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable UUID id) {
        return ResponseEntity.ok(authService.getCurrentUser(id));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<String> updateUserStatus(@PathVariable UUID id, @RequestBody UserUpdateStatusDto dto) {
        userService.updateUserStatus(id, dto.getStatus());
        return ResponseEntity.ok("User status updated to " + dto.getStatus().name());
    }

    @PostMapping("/{id}/role")
    @Transactional
    public ResponseEntity<String> changeUserRole(@PathVariable UUID id, @RequestBody ChangeRoleDto dto) {
        Role role = Role.valueOf(dto.getRole().toUpperCase());
        userRoleRepository.findByUserId(id).ifPresentOrElse(
            ur -> {
                ur.setRole(role);
                userRoleRepository.save(ur);
            },
            () -> {
                com.kvk.backend.auth.model.user.User user = userService.findById(id);
                UserRole newRole = UserRole.builder()
                        .user(user)
                        .role(role)
                        .build();
                userRoleRepository.save(newRole);
            }
        );
        return ResponseEntity.ok("Role changed to " + role.name());
    }
}
