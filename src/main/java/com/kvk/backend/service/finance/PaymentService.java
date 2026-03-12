package com.kvk.backend.service.finance;

import com.kvk.backend.model.finance.Payment;
import com.kvk.backend.repository.finance.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

import com.kvk.backend.integration.paylink.client.PayLinkClient;
import com.kvk.backend.integration.paylink.dto.*;
import com.kvk.backend.model.finance.PaymentStatus;
import com.kvk.backend.model.finance.TransactionType;
import com.kvk.backend.auth.repository.UserRepository;
import com.kvk.backend.auth.repository.UserCardRepository;
import com.kvk.backend.auth.model.user.UserCard;
import com.kvk.backend.repository.project.ProjectRepository;
import com.kvk.backend.auth.model.user.User;
import com.kvk.backend.model.project.Project;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final PayLinkClient payLinkClient;
    private final UserRepository userRepository;
    private final UserCardRepository userCardRepository;
    private final ProjectRepository projectRepository;

    @Value("${paylink.api.key}")
    private String apiKey;

    public List<Payment> getPaymentsBySender(UUID senderId) {
        return paymentRepository.findBySender_IdOrderByCreatedAtDesc(senderId);
    }

    public List<Payment> getPaymentsByReceiver(UUID receiverId) {
        return paymentRepository.findByReceiver_IdOrderByCreatedAtDesc(receiverId);
    }

    @Transactional
    public PayLinkInvoiceResponse initPayment(UUID senderId, UUID receiverId, UUID projectId, Double amount,
            TransactionType transactionType) {
        User sender = userRepository.findById(senderId).orElse(null);
        User receiver = receiverId == null ? null
                : userRepository.findById(receiverId)
                        .orElseThrow(() -> new RuntimeException("Receiver not found"));
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        Payment payment = new Payment();
        payment.setSender(sender);
        payment.setReceiver(receiver);
        payment.setProject(project);
        payment.setAmount(amount);
        payment.setStatus(PaymentStatus.PENDING);

        // Generate tracking ID
        String trackingId = "ORDER-" + UUID.randomUUID().toString().substring(0, 8);
        payment.setTrackingId(trackingId);

        payment = paymentRepository.save(payment);

        UUID requestId = UUID.randomUUID();
        CustomerDto customer = new CustomerDto(
                sender != null ? sender.getId().toString() : null,
                sender != null ? sender.getFullName() : null,
                sender != null ? sender.getFullName() : null,
                sender != null ? sender.getPhone() : null,
                sender != null ? sender.getEmail() : null);

        PayLinkInvoiceRequest request = new PayLinkInvoiceRequest(
                BigDecimal.valueOf(amount),
                "KZT",
                requestId,
                trackingId,
                "Payment for project " + project.getTitle(),
                "https://kvk-remont.kz/api/v1/payments/callback",
                "https://kvk-remont.kz/payment/success",
                "https://kvk-remont.kz/payment/failure",
                transactionType.name(),
                true,
                customer);

        PayLinkInvoiceResponse response = payLinkClient.createInvoice(apiKey, request);
        log.info("PayLink response: uid={}, paymentUrl={}", response.uid(), response.paymentUrl());

        payment.setPaylinkUid(response.uid());
        payment.setPaymentUrl(response.paymentUrl());
        payment = paymentRepository.save(payment);
        log.info("Saved payment with paylinkUid: {}, ID: {}", payment.getPaylinkUid(), payment.getId());

        return response;
    }

    @Transactional
    public void processCallback(UUID paylinkUid, String status, String token) {
        log.info("Processing callback for paylinkUid: {}, status: {}", paylinkUid, status);
        Optional<Payment> paymentOpt = paymentRepository.findByPaylinkUid(paylinkUid);
        if (paymentOpt.isPresent()) {
            Payment payment = paymentOpt.get();
            log.info("Found payment with ID: {}, current status: {}", payment.getId(), payment.getStatus());
            if ("SUCCESSFUL".equalsIgnoreCase(status) || "SUCCESS".equalsIgnoreCase(status)) {
                log.info("Setting status to SUCCESSFUL");
                payment.setStatus(PaymentStatus.SUCCESSFUL);
                if (token != null && !token.isEmpty() && payment.getSender() != null) {
                    log.info("Saving card token for user: {}", payment.getSender().getId());
                    User sender = payment.getSender();
                    UserCard userCard = new UserCard();
                    userCard.setUser(sender);
                    userCard.setCardToken(token);
                    userCardRepository.save(userCard);
                }
            } else if ("FAILED".equalsIgnoreCase(status) || "FAILURE".equalsIgnoreCase(status)) {
                log.info("Setting status to FAILED");
                payment.setStatus(PaymentStatus.FAILED);
            } else {
                log.warn("Unknown status received in callback: {}", status);
            }
            paymentRepository.save(payment);
            log.info("Payment saved with new status: {}", payment.getStatus());
        } else {
            log.error("Payment not found for paylinkUid: {}", paylinkUid);
            log.info("Listing all payments for debugging:");
            paymentRepository.findAll().forEach(p -> 
                log.info("DB Payment: id={}, trackingId={}, paylinkUid={}, status={}", 
                    p.getId(), p.getTrackingId(), p.getPaylinkUid(), p.getStatus())
            );
        }
    }

    public CommissionResponse calculateCommission(UUID paylinkUid, String bin8) {
        return payLinkClient.calculateCommission(apiKey, paylinkUid, bin8);
    }

    @Transactional
    public VoidResponse voidTransaction(UUID paylinkUid) {
        return payLinkClient.voidTransaction(apiKey, paylinkUid, new IdempotencyRequest(UUID.randomUUID()));
    }

    @Transactional
    public CaptureResponse captureTransaction(UUID paylinkUid, BigDecimal amount) {
        return payLinkClient.captureTransaction(apiKey, paylinkUid, new CaptureRequest(UUID.randomUUID(), amount));
    }

    @Transactional
    public PayoutResponse singlePhasePayoutByAlias(String phone, BigDecimal amount, String description) {
        CardAliasInfo aliasInfo = payLinkClient.resolveAliasByPhone(apiKey, phone);
        PayoutTransactionData txData = new PayoutTransactionData(amount, "KZT", description, UUID.randomUUID());
        return payLinkClient.singlePhasePayout(apiKey, new PayoutAliasRequest(aliasInfo.token(), txData));
    }

    @Transactional
    public PayoutInitResponse initPayoutByAlias(String phone, BigDecimal amount, String description) {
        CardAliasInfo aliasInfo = payLinkClient.resolveAliasByPhone(apiKey, phone);
        PayoutTransactionData txData = new PayoutTransactionData(amount, "KZT", description, UUID.randomUUID());
        return payLinkClient.initPayoutByAlias(apiKey, new PayoutAliasRequest(aliasInfo.token(), txData));
    }

    @Transactional
    public PayoutCompleteResponse completePayout(UUID payoutUid) {
        return payLinkClient.completePayoutByAlias(apiKey, payoutUid, new PayoutCompleteRequest(UUID.randomUUID()));
    }

    public BalanceResponse getPayoutBalance() {
        return payLinkClient.getPayoutBalance(apiKey);
    }
}
