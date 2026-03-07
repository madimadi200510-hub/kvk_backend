package com.kvk.backend.repository.project;

import com.kvk.backend.model.project.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ProjectRepository extends JpaRepository<Project, UUID> {
    List<Project> findByClient_IdOrderByCreatedAtDesc(UUID clientId);

    List<Project> findByContractor_IdOrderByCreatedAtDesc(UUID contractorId);

    List<Project> findBySupervisor_IdOrderByCreatedAtDesc(UUID supervisorId);
}
