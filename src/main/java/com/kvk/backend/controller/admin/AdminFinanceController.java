package com.kvk.backend.controller.admin;

import com.kvk.backend.model.finance.WalletEntry;
import com.kvk.backend.model.finance.WalletEntryType;
import com.kvk.backend.model.finance.WithdrawalRequest;
import com.kvk.backend.model.finance.WithdrawalRequestStatus;
import com.kvk.backend.repository.finance.WalletEntryRepository;
import com.kvk.backend.repository.finance.WithdrawalRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.transaction.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController("adminFinanceController")
@RequestMapping("/api/admin/finance")
@RequiredArgsConstructor
public class AdminFinanceController {

    private final WithdrawalRequestRepository withdrawalRequestRepository;
    private final WalletEntryRepository walletEntryRepository;

    @GetMapping("/withdrawals")
    public ResponseEntity<List<Map<String, Object>>> getWithdrawals() {
        List<WithdrawalRequest> requests = withdrawalRequestRepository.findAllWithContractorOrderByCreatedAtDesc();
        List<Map<String, Object>> result = requests.stream().map(r -> {
            Map<String, Object> dto = new HashMap<>();
            dto.put("id", r.getId().toString());
            dto.put("contractorName", r.getContractor() != null ? r.getContractor().getFullName() : "");
            dto.put("contractorEmail", r.getContractor() != null ? r.getContractor().getEmail() : "");
            dto.put("amount", r.getAmount());
            dto.put("requestedAt", r.getCreatedAt() != null ? r.getCreatedAt().toString() : "");
            dto.put("status", r.getStatus().name().toLowerCase());
            dto.put("rejectReason", r.getRejectReason());
            return dto;
        }).collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    @Transactional
    @PostMapping("/withdrawals/{id}/approve")
    public ResponseEntity<String> approveWithdrawal(@PathVariable UUID id) {
        WithdrawalRequest request = withdrawalRequestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Withdrawal request not found: " + id));
        request.setStatus(WithdrawalRequestStatus.APPROVED);
        request.setResolvedAt(LocalDateTime.now());
        withdrawalRequestRepository.save(request);
        return ResponseEntity.ok("Approved");
    }

    @Transactional
    @PostMapping("/withdrawals/{id}/reject")
    public ResponseEntity<String> rejectWithdrawal(@PathVariable UUID id, @RequestBody Map<String, String> body) {
        WithdrawalRequest request = withdrawalRequestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Withdrawal request not found: " + id));
        request.setStatus(WithdrawalRequestStatus.REJECTED);
        request.setRejectReason(body.getOrDefault("reason", ""));
        request.setResolvedAt(LocalDateTime.now());
        withdrawalRequestRepository.save(request);
        return ResponseEntity.ok("Rejected");
    }

    @GetMapping("/escrows")
    public ResponseEntity<List<Map<String, Object>>> getEscrows() {
        List<WalletEntry> entries = walletEntryRepository.findAll().stream()
                .filter(e -> e.getType() == WalletEntryType.ESCROW)
                .sorted(Comparator.comparing(WalletEntry::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .collect(Collectors.toList());

        List<Map<String, Object>> result = entries.stream().map(e -> {
            Map<String, Object> dto = new HashMap<>();
            dto.put("id", e.getId().toString());
            dto.put("projectTitle", e.getProject() != null ? e.getProject().getTitle() : "");
            dto.put("stageTitle", e.getStage() != null ? e.getStage().getTitle() : "");
            dto.put("amount", e.getAmount());
            dto.put("status", "held");
            dto.put("createdAt", e.getCreatedAt() != null ? e.getCreatedAt().toString() : "");
            return dto;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }
}
