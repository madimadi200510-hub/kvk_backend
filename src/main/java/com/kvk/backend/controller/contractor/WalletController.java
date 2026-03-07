package com.kvk.backend.controller.contractor;

import com.kvk.backend.dto.finance.WalletSummaryDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.ArrayList;
import java.util.List;

@RestController("contractorWalletController")
@RequestMapping("/api/contractor/wallet")
@RequiredArgsConstructor
public class WalletController {

    @GetMapping("/summary")
    public ResponseEntity<WalletSummaryDto> getSummary() {
        return ResponseEntity.ok(WalletSummaryDto.builder()
                .earned(0.0)
                .escrowed(0.0)
                .available(0.0)
                .build());
    }

    @GetMapping("/history")
    public ResponseEntity<List<Object>> getHistory() {
        return ResponseEntity.ok(new ArrayList<>());
    }
}
