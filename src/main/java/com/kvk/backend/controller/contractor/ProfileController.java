package com.kvk.backend.controller.contractor;

import com.kvk.backend.service.profile.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController("contractorProfileController")
@RequestMapping("/api/contractor/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    // TODO: Connect update DTOs later
    @PutMapping("/me")
    public ResponseEntity<String> updateProfile() {
        return ResponseEntity.ok("Profile Updated");
    }
}
