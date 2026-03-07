package com.kvk.backend.repository.bid;

import com.kvk.backend.model.bid.Bid;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface BidRepository extends JpaRepository<Bid, UUID> {
    List<Bid> findByProject_IdOrderByCreatedAtDesc(UUID projectId);

    List<Bid> findByContractor_IdOrderByCreatedAtDesc(UUID contractorId);
}
