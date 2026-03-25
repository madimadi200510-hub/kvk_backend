package com.kvk.backend.controller.admin;

import com.kvk.backend.auth.model.role.Role;
import com.kvk.backend.auth.model.user.User;
import com.kvk.backend.auth.model.user.UserStatus;
import com.kvk.backend.auth.repository.UserRepository;
import com.kvk.backend.auth.service.UserService;
import com.kvk.backend.repository.project.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController("adminSupervisorsController")
@RequestMapping("/api/admin/supervisors")
@RequiredArgsConstructor
public class AdminSupervisorsController {

    private final UserRepository userRepository;
    private final UserService userService;
    private final ProjectRepository projectRepository;

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getSupervisors() {
        List<User> supervisors = userRepository.findByUserRole_Role(Role.SUPERVISOR);

        List<Map<String, Object>> result = supervisors.stream().map(u -> {
            long activeProjects = projectRepository.countBySupervisor_Id(u.getId());

            Map<String, Object> dto = new HashMap<>();
            dto.put("id", u.getId().toString());
            dto.put("name", u.getFullName() != null ? u.getFullName() : "");
            dto.put("phone", u.getPhone() != null ? u.getPhone() : "");
            dto.put("city", "");
            dto.put("activeProjects", (int) activeProjects);
            dto.put("rating", 0.0);
            dto.put("totalEarnings", 0.0);
            dto.put("payoutPending", 0.0);
            String statusStr = (u.getStatus() == UserStatus.BANNED) ? "disabled" : "active";
            dto.put("status", statusStr);
            dto.put("licenseNumber", "");
            return dto;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }

    @PostMapping("/{id}/toggle-status")
    @Transactional
    public ResponseEntity<String> toggleSupervisorStatus(@PathVariable UUID id) {
        User user = userService.findById(id);
        UserStatus newStatus = user.getStatus() == UserStatus.BANNED ? UserStatus.ACTIVE : UserStatus.BANNED;
        userService.updateUserStatus(id, newStatus);
        return ResponseEntity.ok("Status changed to " + newStatus.name());
    }
}
