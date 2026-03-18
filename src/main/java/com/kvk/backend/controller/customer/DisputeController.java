package com.kvk.backend.controller.customer;

import com.kvk.backend.dto.dispute.DisputeCreateRequestDto;
import com.kvk.backend.dto.dispute.DisputeResponseDto;
import com.kvk.backend.service.dispute.DisputeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController("customerDisputeController")
@RequestMapping("/api/customer")
@RequiredArgsConstructor
public class DisputeController {

    private final DisputeService disputeService;

    @PostMapping("/projects/{projectId}/disputes")
    public ResponseEntity<DisputeResponseDto> openDispute(
            @PathVariable UUID projectId,
            @RequestBody DisputeCreateRequestDto dto,
            @AuthenticationPrincipal UserDetails userDetails) {
        UUID initiatorId = UUID.fromString(userDetails.getUsername());
        return ResponseEntity.ok(disputeService.createDispute(projectId, dto, initiatorId));
    }

    @GetMapping("/projects/{projectId}/disputes")
    public ResponseEntity<List<DisputeResponseDto>> getProjectDisputes(@PathVariable UUID projectId) {
        return ResponseEntity.ok(disputeService.getProjectDisputes(projectId));
    }
}
