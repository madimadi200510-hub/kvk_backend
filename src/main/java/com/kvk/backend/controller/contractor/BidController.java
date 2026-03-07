package com.kvk.backend.controller.contractor;

import com.kvk.backend.dto.bid.BidCounterRequestDto;
import com.kvk.backend.dto.bid.BidCreateRequestDto;
import com.kvk.backend.dto.bid.BidResponseDto;
import com.kvk.backend.service.bid.BidService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController("contractorBidController")
@RequestMapping("/api/contractor")
@RequiredArgsConstructor
public class BidController {

    private final BidService bidService;

    @GetMapping("/projects/{projectId}/bids")
    public ResponseEntity<List<BidResponseDto>> getBidsForProject(@PathVariable UUID projectId) {
        return ResponseEntity.ok(bidService.getBidsForProject(projectId));
    }

    @PostMapping("/projects/{projectId}/bids")
    public ResponseEntity<BidResponseDto> submitBid(
            @PathVariable UUID projectId,
            @RequestBody BidCreateRequestDto dto,
            @AuthenticationPrincipal UserDetails userDetails) {
        UUID contractorId = UUID.fromString(userDetails.getUsername());
        return ResponseEntity.ok(bidService.submitBid(projectId, dto, contractorId));
    }

    @PostMapping("/bids/{parentBidId}/counter")
    public ResponseEntity<BidResponseDto> counterBid(
            @PathVariable UUID parentBidId,
            @RequestBody BidCounterRequestDto dto,
            @AuthenticationPrincipal UserDetails userDetails) {
        UUID senderId = UUID.fromString(userDetails.getUsername());
        return ResponseEntity.ok(bidService.counterBid(parentBidId, dto, senderId));
    }
}
