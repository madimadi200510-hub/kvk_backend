package com.kvk.backend.controller.contractor;

import com.kvk.backend.auth.model.user.User;
import com.kvk.backend.auth.repository.UserRepository;
import com.kvk.backend.dto.finance.WalletSummaryDto;
import com.kvk.backend.model.finance.WithdrawalRequest;
import com.kvk.backend.repository.finance.WithdrawalRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController("contractorWalletController")
@RequestMapping("/api/contractor/wallet")
@RequiredArgsConstructor
public class WalletController {

    private final UserRepository userRepository;
    private final WithdrawalRequestRepository withdrawalRequestRepository;

    @GetMapping("/summary")
    public ResponseEntity<WalletSummaryDto> getSummary() {
        return ResponseEntity.ok(WalletSummaryDto.builder()
                .earned(0.0)
                .escrowed(0.0)
                .available(0.0)
                .build());
    }

    @GetMapping("/history")
    public ResponseEntity<List<Object>> getHistory() {
        return ResponseEntity.ok(new ArrayList<>());
    }

    @PostMapping("/withdraw")
    public ResponseEntity<String> requestWithdrawal(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody Map<String, Object> body) {
        UUID userId = UUID.fromString(userDetails.getUsername());
        User contractor = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        double amount = ((Number) body.getOrDefault("amount", 0.0)).doubleValue();
        WithdrawalRequest request = WithdrawalRequest.builder()
                .contractor(contractor)
                .amount(amount)
                .build();
        withdrawalRequestRepository.save(request);
        return ResponseEntity.ok("Withdrawal request created");
    }
}
