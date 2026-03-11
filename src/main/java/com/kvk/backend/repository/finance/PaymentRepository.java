package com.kvk.backend.repository.finance;

import com.kvk.backend.model.finance.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, UUID> {
    List<Payment> findBySender_IdOrderByCreatedAtDesc(UUID senderId);

    List<Payment> findByReceiver_IdOrderByCreatedAtDesc(UUID receiverId);

    List<Payment> findByProject_IdOrderByCreatedAtDesc(UUID projectId);

    java.util.Optional<Payment> findByPaylinkUid(UUID paylinkUid);
}
