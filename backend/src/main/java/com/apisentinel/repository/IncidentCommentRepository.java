package com.apisentinel.repository;

import com.apisentinel.entity.IncidentComment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface IncidentCommentRepository extends JpaRepository<IncidentComment, UUID> {
    List<IncidentComment> findByIncidentIdOrderByCreatedAtDesc(UUID incidentId);
    void deleteByIncidentId(UUID incidentId);
}
