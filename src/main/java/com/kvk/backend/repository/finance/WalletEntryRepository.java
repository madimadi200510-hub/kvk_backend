package com.kvk.backend.repository.finance;

import com.kvk.backend.model.finance.WalletEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface WalletEntryRepository extends JpaRepository<WalletEntry, UUID> {
    List<WalletEntry> findByContractor_IdOrderByCreatedAtDesc(UUID contractorId);
}
