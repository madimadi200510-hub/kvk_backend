package com.kvk.backend.controller.common;

import com.kvk.backend.service.finance.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PayLinkWebhookController {

    private final PaymentService paymentService;

    @PostMapping("/callback")
    public ResponseEntity<String> handleCallback(@RequestBody Map<String, Object> body) {
        log.error("starting callback body: " + body.toString());

        Object uidObj = body.get("uid");
        Object statusObj = body.get("status");
        Object tokenObj = body.get("token");
        Object orderIdObj = body.get("order_id");
        Object trackingIdObj = body.get("tracking_id");

        log.error("Extracted fields: uid={}, status={}, order_id={}, tracking_id={}",
                uidObj, statusObj, orderIdObj, trackingIdObj);

        if (uidObj != null && statusObj != null) {
            try {
                UUID uid = UUID.fromString(uidObj.toString());
                String status = statusObj.toString();
                String token = tokenObj != null ? tokenObj.toString() : null;
                paymentService.processCallback(uid, status, token);
            } catch (Exception e) {
                log.error("Error processing callback", e);
            }
        }
        return ResponseEntity.ok("OK");
    }
}
