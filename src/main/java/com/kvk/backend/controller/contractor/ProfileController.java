package com.kvk.backend.controller.contractor;

import com.kvk.backend.auth.service.UserService;
import com.kvk.backend.dto.profile.UpdateAvatarDto;
import com.kvk.backend.exception.InputException;
import com.kvk.backend.service.profile.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController("contractorProfileController")
@RequestMapping("/api/contractor/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;
    private final UserService userService;

    // TODO: Connect update DTOs later
    @PutMapping("/me")
    public ResponseEntity<String> updateProfile() {
        return ResponseEntity.ok("Profile Updated");
    }

    @PatchMapping("/me/avatar")
    public ResponseEntity<String> updateAvatar(@AuthenticationPrincipal UserDetails userDetails,
            @RequestBody UpdateAvatarDto dto) throws InputException {
        UUID userId = UUID.fromString(userDetails.getUsername());
        userService.updateAvatar(userId, dto.getMinioFileId());
        return ResponseEntity.ok("Contractor avatar updated");
    }
}
