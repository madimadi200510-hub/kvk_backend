package com.kvk.backend.controller.supervisor;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController("supervisorDisputeController")
@RequestMapping("/api/supervisor/disputes/{disputeId}")
@RequiredArgsConstructor
public class DisputeController {

    @PostMapping("/resolve")
    public ResponseEntity<String> resolveDispute() {
        return ResponseEntity.ok("Dispute Resolved by Supervisor");
    }
}
