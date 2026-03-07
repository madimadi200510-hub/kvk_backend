package com.kvk.backend.repository.dispute;

import com.kvk.backend.model.dispute.Dispute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DisputeRepository extends JpaRepository<Dispute, UUID> {
    List<Dispute> findByProject_IdOrderByCreatedAtDesc(UUID projectId);

    List<Dispute> findByInitiator_Id(UUID initiatorId);
}
