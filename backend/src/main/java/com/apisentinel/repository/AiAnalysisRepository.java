package com.apisentinel.repository;

import com.apisentinel.entity.AiAnalysis;
import com.apisentinel.entity.Incident;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface AiAnalysisRepository extends JpaRepository<AiAnalysis, UUID> {
    Optional<AiAnalysis> findByIncident(Incident incident);

    boolean existsByIncident(Incident incident);

    void deleteByIncident(Incident incident);
    void deleteByIncidentId(UUID incidentId);
}
