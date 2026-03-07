package com.kvk.backend.controller.admin;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController("adminDisputeController")
@RequestMapping("/api/admin/disputes")
@RequiredArgsConstructor
public class DisputeController {

    @GetMapping
    public ResponseEntity<String> getAllDisputes() {
        return ResponseEntity.ok("All Disputes List");
    }

    @PostMapping("/{disputeId}/resolve")
    public ResponseEntity<String> overrideResolveDispute() {
        return ResponseEntity.ok("Dispute Overridden and Resolved by Admin");
    }
}
