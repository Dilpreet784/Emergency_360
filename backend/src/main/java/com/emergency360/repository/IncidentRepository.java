package com.emergency360.repository;

import com.emergency360.entity.Incident;
import com.emergency360.enums.IncidentStatus;
import com.emergency360.enums.Priority;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface IncidentRepository extends JpaRepository<Incident, Long> {

    // ── Basic filters ─────────────────────────────────────────────────────────

    List<Incident> findByStatus(IncidentStatus status);

    List<Incident> findByPriority(Priority priority);

    List<Incident> findByCategory(String category);

    List<Incident> findByAssignedResponderId(Long responderId);

    // ── Dashboard counts ──────────────────────────────────────────────────────

    /** Active = anything not RESOLVED or CLOSED */
    @Query("SELECT COUNT(i) FROM Incident i WHERE i.status NOT IN ('RESOLVED', 'CLOSED')")
    long countActive();

    long countByStatus(IncidentStatus status);

    // ── Dynamic filter (all params optional) ─────────────────────────────────

    @Query("""
            SELECT i FROM Incident i
            WHERE (:category IS NULL OR i.category = :category)
              AND (:status   IS NULL OR i.status   = :status)
              AND (:priority IS NULL OR i.priority = :priority)
              AND (:responderId IS NULL OR i.assignedResponder.id = :responderId)
            ORDER BY i.timestamp DESC
            """)
    List<Incident> findWithFilters(
            @Param("category")    String category,
            @Param("status")      IncidentStatus status,
            @Param("priority")    Priority priority,
            @Param("responderId") Long responderId
    );

    // ── Daily summary ─────────────────────────────────────────────────────────

    List<Incident> findByTimestampBetween(LocalDateTime start, LocalDateTime end);
}
