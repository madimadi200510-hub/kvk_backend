package com.kvk.backend.repository.bid;

import com.kvk.backend.model.bid.Bid;
import com.kvk.backend.model.bid.BidStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface BidRepository extends JpaRepository<Bid, UUID> {
    List<Bid> findByProject_IdOrderByCreatedAtDesc(UUID projectId);

    List<Bid> findByProject_Id(UUID projectId);

    List<Bid> findByProject_IdAndContractor_IdOrderByCreatedAtDesc(UUID projectId, UUID contractorId);

    List<Bid> findByContractor_IdOrderByCreatedAtDesc(UUID contractorId);

    boolean existsByProject_IdAndContractor_IdAndStatusIn(UUID projectId, UUID contractorId, List<BidStatus> statuses);

    java.util.Optional<Bid> findFirstByParentBid_IdOrderByCreatedAtDesc(UUID parentBidId);
}
