package com.kvk.backend.controller.customer;

import com.kvk.backend.dto.bid.BidCounterRequestDto;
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

@RestController("customerBidController")
@RequestMapping("/api/customer")
@RequiredArgsConstructor
@Slf4j
public class BidController {

    private final BidService bidService;

    @GetMapping("/projects/{projectId}/bids")
    public ResponseEntity<List<BidResponseDto>> getBidsForProject(
            @PathVariable UUID projectId,
            @AuthenticationPrincipal UserDetails userDetails) {
        UUID customerId = UUID.fromString(userDetails.getUsername());
        log.info(">>> BidController (Customer): Fetching bids for project {} by customer {}", projectId, customerId);
        return ResponseEntity.ok(bidService.getBidsForProject(projectId, customerId));
    }

    @PostMapping("/bids/{bidId}/accept")
    public ResponseEntity<BidResponseDto> acceptBid(
            @PathVariable UUID bidId,
            @AuthenticationPrincipal UserDetails userDetails) {
        UUID customerId = UUID.fromString(userDetails.getUsername());
        log.info(">>> BidController (Customer): Accepting bid {} by customer {}", bidId, customerId);
        return ResponseEntity.ok(bidService.acceptBid(bidId, customerId));
    }

    @PostMapping("/bids/{bidId}/reject")
    public ResponseEntity<BidResponseDto> rejectBid(
            @PathVariable UUID bidId,
            @AuthenticationPrincipal UserDetails userDetails) {
        UUID customerId = UUID.fromString(userDetails.getUsername());
        log.info(">>> BidController (Customer): Rejecting bid {} by customer {}", bidId, customerId);
        return ResponseEntity.ok(bidService.rejectBid(bidId, customerId));
    }

    @PostMapping("/bids/{bidId}/counter")
    public ResponseEntity<BidResponseDto> counterBid(
            @PathVariable UUID bidId,
            @RequestBody BidCounterRequestDto dto,
            @AuthenticationPrincipal UserDetails userDetails) {
        UUID customerId = UUID.fromString(userDetails.getUsername());
        log.info(">>> BidController (Customer): Countering bid {} by customer {}", bidId, customerId);
        return ResponseEntity.ok(bidService.counterBid(bidId, dto, customerId));
    }
}
