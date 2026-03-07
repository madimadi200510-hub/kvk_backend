package com.kvk.backend.controller.customer;

import com.kvk.backend.dto.bid.BidResponseDto;
import com.kvk.backend.service.bid.BidService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController("customerBidController")
@RequestMapping("/api/customer/bids")
@RequiredArgsConstructor
public class BidController {

    private final BidService bidService;

    @PostMapping("/{bidId}/accept")
    public ResponseEntity<BidResponseDto> acceptBid(@PathVariable UUID bidId) {
        return ResponseEntity.ok(bidService.acceptBid(bidId));
    }

    @PostMapping("/{bidId}/reject")
    public ResponseEntity<BidResponseDto> rejectBid(@PathVariable UUID bidId) {
        return ResponseEntity.ok(bidService.rejectBid(bidId));
    }
}
