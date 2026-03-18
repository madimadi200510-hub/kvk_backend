package com.kvk.backend.controller.contractor;

import com.kvk.backend.dto.bid.BidCounterRequestDto;
import com.kvk.backend.dto.bid.BidCreateRequestDto;
import com.kvk.backend.dto.bid.BidResponseDto;
import com.kvk.backend.service.bid.BidService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController("contractorBidController")
@RequestMapping("/api/contractor")
@RequiredArgsConstructor
@Slf4j
public class BidController {

    private final BidService bidService;

    @GetMapping("/projects/{projectId}/bids")
    public ResponseEntity<List<BidResponseDto>> getBidsForProject(
            @PathVariable UUID projectId,
            @AuthenticationPrincipal UserDetails userDetails) {
        UUID contractorId = UUID.fromString(userDetails.getUsername());
        log.info(">>> BidController (Contractor): Fetching bids for project {} and contractor {}", projectId, contractorId);
        return ResponseEntity.ok(bidService.getBidsForProjectAndContractor(projectId, contractorId));
    }

    @PostMapping("/projects/{projectId}/bids")
    public ResponseEntity<BidResponseDto> submitBid(
            @PathVariable UUID projectId,
            @RequestBody BidCreateRequestDto dto,
            @AuthenticationPrincipal UserDetails userDetails) {
        UUID contractorId = UUID.fromString(userDetails.getUsername());
        log.info(">>> BidController (Contractor): Submitting bid for project {} by contractor {}", projectId, contractorId);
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

    @PostMapping("/bids/{bidId}/accept-counter")
    public ResponseEntity<BidResponseDto> acceptCounter(
            @PathVariable UUID bidId,
            @AuthenticationPrincipal UserDetails userDetails) {
        UUID contractorId = UUID.fromString(userDetails.getUsername());
        log.info(">>> BidController (Contractor): Accepting counter for bid {} by contractor {}", bidId, contractorId);
        return ResponseEntity.ok(bidService.contractorAcceptCounter(bidId, contractorId));
    }
}
