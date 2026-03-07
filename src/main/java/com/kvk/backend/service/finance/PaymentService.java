package com.kvk.backend.service.finance;

import com.kvk.backend.model.finance.Payment;
import com.kvk.backend.repository.finance.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;

    public List<Payment> getPaymentsBySender(UUID senderId) {
        return paymentRepository.findBySender_IdOrderByCreatedAtDesc(senderId);
    }

    public List<Payment> getPaymentsByReceiver(UUID receiverId) {
        return paymentRepository.findByReceiver_IdOrderByCreatedAtDesc(receiverId);
    }
}
