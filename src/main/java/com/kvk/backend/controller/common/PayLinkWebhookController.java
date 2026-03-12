package com.kvk.backend.controller.common;

import com.kvk.backend.integration.paylink.dto.PayLinkCallbackRequest;
import com.kvk.backend.service.finance.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PayLinkWebhookController {

    private final PaymentService paymentService;

    @PostMapping("/callback")
    public ResponseEntity<String> handleCallback(@RequestBody PayLinkCallbackRequest request) {
        log.info("Starting callback: {}", request);

        if (request.invoiceUid() != null && request.status() != null) {
            paymentService.processCallback(request);
        } else {
            log.warn("Callback received with missing invoiceUid or status: {}", request);
        }
        
        return ResponseEntity.ok("OK");
    }
}
