package com.kvk.backend.controller.supervisor;

import com.kvk.backend.dto.user.ContractorSummaryDto;
import com.kvk.backend.service.user.ContractorVerificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController("supervisorContractorController")
@RequestMapping("/api/supervisor/contractors")
@RequiredArgsConstructor
public class ContractorController {

    private final ContractorVerificationService contractorVerificationService;

    /** Contractors with status=VERIFIED — awaiting supervisor approval. */
    @GetMapping("/pending")
    public ResponseEntity<List<ContractorSummaryDto>> getPending() {
        return ResponseEntity.ok(contractorVerificationService.getPendingContractors());
    }

    /** Already-activated contractors. */
    @GetMapping
    public ResponseEntity<List<ContractorSummaryDto>> getActive() {
        return ResponseEntity.ok(contractorVerificationService.getActiveContractors());
    }

    /** Approve contractor: VERIFIED → ACTIVE. */
    @PostMapping("/{id}/approve")
    public ResponseEntity<ContractorSummaryDto> approve(@PathVariable UUID id) {
        return ResponseEntity.ok(contractorVerificationService.approveContractor(id));
    }

    /** Reject contractor: VERIFIED → PENDING (can resubmit documents). */
    @PostMapping("/{id}/reject")
    public ResponseEntity<ContractorSummaryDto> reject(@PathVariable UUID id) {
        return ResponseEntity.ok(contractorVerificationService.rejectContractor(id));
    }
}
