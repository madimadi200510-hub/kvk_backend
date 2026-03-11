package com.kvk.backend.controller.customer;

import com.kvk.backend.integration.paylink.dto.*;
import com.kvk.backend.model.finance.TransactionType;
import com.kvk.backend.service.finance.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;

@RestController("customerPaymentController")
@RequestMapping("/api/customer/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @GetMapping("/{uid}/calculate-commission")
    public ResponseEntity<CommissionResponse> calculateCommission(
            @PathVariable UUID uid,
            @RequestParam String bin8) {
        return ResponseEntity.ok(paymentService.calculateCommission(uid, bin8));
    }

    // from here ->
    @PostMapping("/{uid}/void")
    public ResponseEntity<VoidResponse> voidTransaction(
            @PathVariable UUID uid) {
        return ResponseEntity.ok(paymentService.voidTransaction(uid));
    }

    public record CapturePaymentRequest(Double amount) {
    }

    @PostMapping("/{uid}/capture")
    public ResponseEntity<CaptureResponse> captureTransaction(
            @PathVariable UUID uid,
            @RequestBody CapturePaymentRequest request) {
        return ResponseEntity
                .ok(paymentService.captureTransaction(uid, BigDecimal.valueOf(request.amount())));
    }

    public record PayoutRequest(String phone, Double amount, String description) {
    }

    @PostMapping("/payouts/single")
    public ResponseEntity<PayoutResponse> singlePhasePayoutToPhone(
            @RequestBody PayoutRequest request) {
        return ResponseEntity.ok(paymentService.singlePhasePayoutByAlias(
                request.phone(),
                BigDecimal.valueOf(request.amount()),
                request.description()));
    }

    @PostMapping("/payouts/init")
    public ResponseEntity<PayoutInitResponse> initPayoutToPhone(
            @RequestBody PayoutRequest request) {
        return ResponseEntity.ok(paymentService.initPayoutByAlias(
                request.phone(),
                BigDecimal.valueOf(request.amount()),
                request.description()));
    }

    @PostMapping("/payouts/{uid}/complete")
    public ResponseEntity<PayoutCompleteResponse> completePayout(
            @PathVariable UUID uid) {
        return ResponseEntity.ok(paymentService.completePayout(uid));
    }

    @GetMapping("/payouts/balance")
    public ResponseEntity<BalanceResponse> getPayoutBalance() {
        return ResponseEntity.ok(paymentService.getPayoutBalance());
    }

    public record InitPaymentRequest(UUID projectId, Double amount,
            TransactionType transactionType) {
    }
    // to there these endpoints do not need!!! <--

    @PostMapping("/init")
    public ResponseEntity<PayLinkInvoiceResponse> initPayment(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody InitPaymentRequest request) {

        UUID senderId = UUID.fromString(userDetails.getUsername());
        return ResponseEntity.ok(paymentService.initPayment(
                senderId,
                null,
                request.projectId(),
                request.amount(),
                request.transactionType() != null ? request.transactionType()
                        : TransactionType.PAYMENT));
    }
}
