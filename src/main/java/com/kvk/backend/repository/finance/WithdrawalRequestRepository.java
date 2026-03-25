package com.kvk.backend.repository.finance;

import com.kvk.backend.model.finance.WithdrawalRequest;
import com.kvk.backend.model.finance.WithdrawalRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface WithdrawalRequestRepository extends JpaRepository<WithdrawalRequest, UUID> {

    @Query("SELECT r FROM WithdrawalRequest r JOIN FETCH r.contractor ORDER BY r.createdAt DESC")
    List<WithdrawalRequest> findAllWithContractorOrderByCreatedAtDesc();

    List<WithdrawalRequest> findByContractor_IdOrderByCreatedAtDesc(UUID contractorId);
    List<WithdrawalRequest> findByStatusOrderByCreatedAtDesc(WithdrawalRequestStatus status);
}
