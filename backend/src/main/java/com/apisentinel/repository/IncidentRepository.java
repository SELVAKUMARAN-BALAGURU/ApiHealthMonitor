package com.apisentinel.repository;

import com.apisentinel.entity.Incident;
import com.apisentinel.entity.IncidentSeverity;
import com.apisentinel.entity.IncidentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IncidentRepository extends JpaRepository<Incident, UUID> {
    List<Incident> findByApiOrganizationIdOrderByCreatedAtDesc(UUID organizationId);
    
    List<Incident> findByApiIdOrderByCreatedAtDesc(UUID apiId);
    
    List<Incident> findTop3ByApiOrganizationIdOrderByCreatedAtDesc(UUID organizationId);
    
    Optional<Incident> findByIdAndApiOrganizationId(UUID id, UUID organizationId);
    
    // To avoid duplicate incidents, find any incident for this API that is NOT resolved
    Optional<Incident> findFirstByApiIdAndStatusIn(UUID apiId, List<IncidentStatus> statuses);

    long countByApiOrganizationIdAndStatus(UUID organizationId, IncidentStatus status);
    
    long countByApiOrganizationIdAndSeverity(UUID organizationId, IncidentSeverity severity);

    @Query("SELECT i FROM Incident i WHERE i.api.organization.id = :orgId " +
           "AND (:status IS NULL OR i.status = :status) " +
           "AND (:severity IS NULL OR i.severity = :severity) " +
           "AND (:keyword IS NULL OR LOWER(i.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(i.api.name) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "ORDER BY i.createdAt DESC")
    List<Incident> searchIncidents(
            @Param("orgId") UUID orgId,
            @Param("status") IncidentStatus status,
            @Param("severity") IncidentSeverity severity,
            @Param("keyword") String keyword
    );
}
