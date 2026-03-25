package com.kvk.backend.controller.supervisor;

import com.kvk.backend.auth.model.user.User;
import com.kvk.backend.auth.repository.UserRepository;
import com.kvk.backend.dto.finance.FineCreateRequestDto;
import com.kvk.backend.dto.finance.FineDto;
import com.kvk.backend.dto.finance.SupervisorEarningEntryDto;
import com.kvk.backend.dto.finance.WalletSummaryDto;
import com.kvk.backend.model.finance.WithdrawalRequest;
import com.kvk.backend.repository.finance.WithdrawalRequestRepository;
import com.kvk.backend.service.finance.FineService;
import com.kvk.backend.service.finance.SupervisorWalletService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController("supervisorWalletController")
@RequestMapping("/api/supervisor/wallet")
@RequiredArgsConstructor
public class WalletController {

    private final SupervisorWalletService supervisorWalletService;
    private final FineService fineService;
    private final UserRepository userRepository;
    private final WithdrawalRequestRepository withdrawalRequestRepository;

    @GetMapping("/summary")
    public ResponseEntity<WalletSummaryDto> getSummary() {
        return ResponseEntity.ok(supervisorWalletService.getSummary());
    }

    @GetMapping("/history")
    public ResponseEntity<List<SupervisorEarningEntryDto>> getHistory() {
        return ResponseEntity.ok(supervisorWalletService.getHistory());
    }

    @PostMapping("/fines")
    public ResponseEntity<FineDto> createFine(
            @RequestBody FineCreateRequestDto request,
            @AuthenticationPrincipal UserDetails userDetails) {
        UUID supervisorId = UUID.fromString(userDetails.getUsername());
        return ResponseEntity.ok(fineService.createFine(supervisorId, request));
    }

    @GetMapping("/fines")
    public ResponseEntity<List<FineDto>> getFines(
            @AuthenticationPrincipal UserDetails userDetails) {
        UUID supervisorId = UUID.fromString(userDetails.getUsername());
        return ResponseEntity.ok(fineService.getFinesBySupervisor(supervisorId));
    }

    @PostMapping("/withdraw")
    public ResponseEntity<String> requestWithdrawal(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody Map<String, Object> body) {
        UUID userId = UUID.fromString(userDetails.getUsername());
        User supervisor = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        double amount = ((Number) body.getOrDefault("amount", 0.0)).doubleValue();
        WithdrawalRequest request = WithdrawalRequest.builder()
                .contractor(supervisor)
                .amount(amount)
                .build();
        withdrawalRequestRepository.save(request);
        return ResponseEntity.ok("Withdrawal request created");
    }
}
