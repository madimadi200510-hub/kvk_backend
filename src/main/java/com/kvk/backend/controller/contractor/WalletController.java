package com.kvk.backend.controller.contractor;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController("contractorWalletController")
@RequestMapping("/api/contractor/wallet")
@RequiredArgsConstructor
public class WalletController {

    // TODO: Implement Wallet DTO returns based on blueprint
    @GetMapping("/summary")
    public ResponseEntity<String> getSummary() {
        return ResponseEntity.ok("Wallet Summary");
    }

    @GetMapping("/history")
    public ResponseEntity<String> getHistory() {
        return ResponseEntity.ok("Wallet History");
    }
}
