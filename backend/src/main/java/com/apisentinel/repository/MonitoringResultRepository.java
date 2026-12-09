package com.apisentinel.repository;

import com.apisentinel.entity.ApiStatus;
import com.apisentinel.entity.MonitoringResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface MonitoringResultRepository extends JpaRepository<MonitoringResult, Long> {
    Page<MonitoringResult> findByApiIdOrderByCheckedAtDesc(UUID apiId, Pageable pageable);
    
    List<MonitoringResult> findByApiIdAndCheckedAtAfterOrderByCheckedAtAsc(UUID apiId, LocalDateTime after);
    
    List<MonitoringResult> findTop30ByApiIdOrderByCheckedAtDesc(UUID apiId);

    long countByApiId(UUID apiId);
    
    long countByApiIdAndStatus(UUID apiId, ApiStatus status);

    @Query("SELECT r FROM MonitoringResult r WHERE r.api.organization.id = :orgId AND r.checkedAt >= :since ORDER BY r.checkedAt ASC")
    List<MonitoringResult> findRecentResultsByOrg(@Param("orgId") UUID orgId, @Param("since") LocalDateTime since);

    @Query("SELECT AVG(r.responseTimeMs) FROM MonitoringResult r WHERE r.api.id = :apiId AND r.checkedAt >= :since")
    Double getAvgResponseTime(@Param("apiId") UUID apiId, @Param("since") LocalDateTime since);

    @Query("SELECT MIN(r.responseTimeMs) FROM MonitoringResult r WHERE r.api.id = :apiId AND r.checkedAt >= :since")
    Integer getMinResponseTime(@Param("apiId") UUID apiId, @Param("since") LocalDateTime since);

    @Query("SELECT MAX(r.responseTimeMs) FROM MonitoringResult r WHERE r.api.id = :apiId AND r.checkedAt >= :since")
    Integer getMaxResponseTime(@Param("apiId") UUID apiId, @Param("since") LocalDateTime since);

    @Modifying
    @Query("DELETE FROM MonitoringResult r WHERE r.api.id = :apiId")
    void deleteByApiId(@Param("apiId") UUID apiId);
}
