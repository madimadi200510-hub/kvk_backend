package com.kvk.backend.dto.finance;

import com.kvk.backend.model.finance.WalletEntryType;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WalletEntryDto {
    private UUID id;
    private String projectTitle;
    private String stageTitle;
    private Double amount;
    private WalletEntryType type;
    private LocalDateTime createdAt;
}
