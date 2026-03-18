package com.kvk.backend.controller.supervisor;

import com.kvk.backend.dto.dispute.DisputeResponseDto;
import com.kvk.backend.dto.dispute.DisputeResolveRequestDto;
import com.kvk.backend.service.dispute.DisputeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController("supervisorDisputeController")
@RequestMapping("/api/supervisor")
@RequiredArgsConstructor
public class DisputeController {

    private final DisputeService disputeService;

    @GetMapping("/disputes")
    public ResponseEntity<List<DisputeResponseDto>> getAllOpenDisputes() {
        return ResponseEntity.ok(disputeService.getAllOpenDisputes());
    }

    @PostMapping("/disputes/{disputeId}/resolve")
    public ResponseEntity<DisputeResponseDto> resolveDispute(
            @PathVariable UUID disputeId,
            @RequestBody DisputeResolveRequestDto dto,
            @AuthenticationPrincipal UserDetails userDetails) {
        UUID supervisorId = UUID.fromString(userDetails.getUsername());
        return ResponseEntity.ok(disputeService.resolveDispute(disputeId, dto, supervisorId));
    }
}
