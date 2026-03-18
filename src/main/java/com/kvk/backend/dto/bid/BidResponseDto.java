package com.kvk.backend.dto.bid;

import com.kvk.backend.model.bid.BidStatus;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BidResponseDto {
    private UUID id;
    private UUID projectId;
    private UUID contractorId;
    private String contractorName;
    private String contractorPhoto;
    private Double contractorRating;
    private Double amount;
    private String message;
    private BidStatus status;
    private Integer round;
    private UUID parentBidId;
    private LocalDateTime createdAt;
    // The latest counter-offer in the chain (populated when status == COUNTERED).
    // latestCounterContractorId is the contractor field of whoever submitted the latest counter
    // (may be a customer UUID if the customer countered). Mobile uses this to determine whose turn it is.
    private Double latestCounterAmount;
    private String latestCounterMessage;
    private UUID latestCounterContractorId;
}
