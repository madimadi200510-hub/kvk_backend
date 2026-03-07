package com.kvk.backend.controller.customer;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController("customerDisputeController")
@RequestMapping("/api/customer/projects/{projectId}/disputes")
@RequiredArgsConstructor
public class DisputeController {

    @PostMapping
    public ResponseEntity<String> openDispute() {
        return ResponseEntity.ok("Dispute Opened");
    }
}
