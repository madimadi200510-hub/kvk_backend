package com.kvk.backend.controller.common;

import com.kvk.backend.service.finance.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PayLinkWebhookController {

    private final PaymentService paymentService;

    public record PayLinkCallbackRequest(UUID uid, String status, String token) {
    }

    @PostMapping("/callback")
    public ResponseEntity<String> handleCallback(@RequestBody PayLinkCallbackRequest request) {
        if (request.uid() != null && request.status() != null) {
            paymentService.processCallback(request.uid(), request.status(), request.token());
        }
        return ResponseEntity.ok("OK");
    }
}
