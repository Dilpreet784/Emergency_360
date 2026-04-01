package com.emergency360.entity;

import com.emergency360.enums.IncidentStatus;
import com.emergency360.enums.Priority;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Core entity – represents a single emergency incident.
 *
 * historyLog → List of free-text entries (e.g. "2025-01-01 10:00 | Status changed to IN_PROGRESS")
 * assignedResponder → nullable FK to a User with RESPONDER role
 */
@Entity
@Table(name = "incidents")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Incident {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Category is required")
    private String category;

    @NotBlank(message = "Location is required")
    private String location;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Priority priority;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private IncidentStatus status;

    /**
     * Ordered log of status changes.
     * Each entry format: "YYYY-MM-DDTHH:mm | <message>"
     */
    @ElementCollection
    @CollectionTable(name = "incident_history", joinColumns = @JoinColumn(name = "incident_id"))
    @Column(name = "log_entry", length = 512)
    @OrderColumn(name = "entry_order")
    @Builder.Default
    private List<String> historyLog = new ArrayList<>();

    /** The responder currently handling this incident (nullable). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_responder_id")
    private User assignedResponder;
}
