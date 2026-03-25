package com.kvk.backend.repository.project;

import com.kvk.backend.model.project.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ProjectRepository extends JpaRepository<Project, UUID> {
    @Query("SELECT DISTINCT p FROM Project p " +
            "WHERE p.client.id = :userId " +
            "OR p.contractor.id = :userId " +
            "OR p.supervisor.id = :userId " +
            "OR EXISTS (SELECT b FROM Bid b WHERE b.project = p AND b.contractor.id = :userId) " +
            "ORDER BY p.createdAt DESC")
    List<Project> findByParticipantId(@Param("userId") UUID userId);

    List<Project> findByClient_IdOrderByCreatedAtDesc(UUID clientId);

    List<Project> findByStatusOrderByCreatedAtDesc(com.kvk.backend.model.project.ProjectStatus status);

    List<Project> findByStatusAndContractorIsNullOrderByCreatedAtDesc(
            com.kvk.backend.model.project.ProjectStatus status);

    long countBySupervisor_Id(UUID supervisorId);
}
