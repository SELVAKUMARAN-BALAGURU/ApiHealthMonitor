package com.apisentinel.repository;

import com.apisentinel.entity.ApiStatus;
import com.apisentinel.entity.MonitoredApi;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MonitoredApiRepository extends JpaRepository<MonitoredApi, UUID> {
    List<MonitoredApi> findByOrganizationId(UUID organizationId);
    List<MonitoredApi> findByOrganizationIdAndCurrentStatus(UUID organizationId, ApiStatus status);
    List<MonitoredApi> findByOrganizationIdAndIsActive(UUID organizationId, Boolean isActive);
    Optional<MonitoredApi> findByIdAndOrganizationId(UUID id, UUID organizationId);
    
    List<MonitoredApi> findAllByIsActiveTrue();
    
    long countByOrganizationId(UUID organizationId);
    long countByOrganizationIdAndCurrentStatus(UUID organizationId, ApiStatus status);
}
