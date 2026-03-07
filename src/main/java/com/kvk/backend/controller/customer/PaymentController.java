package com.kvk.backend.controller.customer;

import com.kvk.backend.service.finance.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController("customerPaymentController")
@RequestMapping("/api/customer/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/escrow")
    public ResponseEntity<String> holdEscrow() {
        return ResponseEntity.ok("Payment Escrowed");
    }

    @PostMapping("/release")
    public ResponseEntity<String> releaseEscrow() {
        return ResponseEntity.ok("Payment Released");
    }
}
