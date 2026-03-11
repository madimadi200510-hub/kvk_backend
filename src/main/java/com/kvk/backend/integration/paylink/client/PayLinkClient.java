package com.kvk.backend.integration.paylink.client;

import com.kvk.backend.integration.paylink.dto.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@FeignClient(name = "paylinkClient", url = "${paylink.api.url}")
public interface PayLinkClient {

    @PostMapping("/api/v1/invoices")
    PayLinkInvoiceResponse createInvoice(
            @RequestHeader("X-API-KEY") String apiKey,
            @RequestBody PayLinkInvoiceRequest request);

    @GetMapping("/api/v1/invoices/{uid}")
    PayLinkInvoiceInfo getInvoiceStatus(
            @RequestHeader("X-API-KEY") String apiKey,
            @PathVariable("uid") UUID uid);

    @PostMapping("/api/v1/transactions/{uid}/refund")
    PayLinkRefundResponse refund(
            @RequestHeader("X-API-KEY") String apiKey,
            @PathVariable("uid") UUID uid,
            @RequestBody PayLinkRefundRequest request);

    @GetMapping("/api/v1/invoices/{uid}/calculate-commission")
    CommissionResponse calculateCommission(
            @RequestHeader("X-API-KEY") String apiKey,
            @PathVariable("uid") UUID uid,
            @RequestParam("bin8") String bin8);

    @PostMapping("/api/v1/transactions/{uid}/void")
    VoidResponse voidTransaction(
            @RequestHeader("X-API-KEY") String apiKey,
            @PathVariable("uid") UUID uid,
            @RequestBody IdempotencyRequest request);

    @PostMapping("/api/v1/transactions/{uid}/capture")
    CaptureResponse captureTransaction(
            @RequestHeader("X-API-KEY") String apiKey,
            @PathVariable("uid") UUID uid,
            @RequestBody CaptureRequest request);

    @PostMapping("/api/v1/transactions/payout/alias")
    PayoutResponse singlePhasePayout(
            @RequestHeader("X-API-KEY") String apiKey,
            @RequestBody PayoutAliasRequest request);

    @PostMapping("/api/v1/transactions/payout/alias/resolve")
    CardAliasInfo resolveAliasByPhone(
            @RequestHeader("X-API-KEY") String apiKey,
            @RequestParam("phoneNumber") String phoneNumber);

    @PostMapping("/api/v1/transactions/payout/alias/balance")
    BalanceResponse getPayoutBalance(
            @RequestHeader("X-API-KEY") String apiKey);

    @PostMapping("/api/v1/transactions/payout/alias/init")
    PayoutInitResponse initPayoutByAlias(
            @RequestHeader("X-API-KEY") String apiKey,
            @RequestBody PayoutAliasRequest request);

    @PostMapping("/api/v1/transactions/payout/alias/complete/{uid}")
    PayoutCompleteResponse completePayoutByAlias(
            @RequestHeader("X-API-KEY") String apiKey,
            @PathVariable("uid") UUID uid,
            @RequestBody PayoutCompleteRequest request);
}
