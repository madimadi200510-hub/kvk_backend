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
}
