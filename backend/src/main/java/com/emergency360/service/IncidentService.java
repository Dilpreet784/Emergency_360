package com.emergency360.service;

import com.emergency360.dto.*;
import com.emergency360.entity.Incident;
import com.emergency360.entity.User;
import com.emergency360.enums.IncidentStatus;
import com.emergency360.enums.Priority;
import com.emergency360.enums.Role;
import com.emergency360.exception.BadRequestException;
import com.emergency360.exception.ResourceNotFoundException;
import com.emergency360.repository.IncidentRepository;
import com.emergency360.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Contains all business logic for incident management.
 *
 * Flow:
 *  Controller  →  IncidentService  →  IncidentRepository / UserRepository
 *                      ↓
 *                 returns DTOs (never raw entities)
 */
@Service
@RequiredArgsConstructor
public class IncidentService {

    private final IncidentRepository incidentRepository;
    private final UserRepository     userRepository;

    // ── 1. Create incident ────────────────────────────────────────────────────

    @Transactional
    public IncidentResponse createIncident(CreateIncidentRequest request) {
        Incident incident = Incident.builder()
                .category(request.getCategory())
                .location(request.getLocation())
                .priority(request.getPriority())
                .timestamp(LocalDateTime.now())
                .status(IncidentStatus.REPORTED)
                .build();

        // Add the first history entry
        incident.getHistoryLog().add(logEntry("Incident created with status REPORTED"));

        return toResponse(incidentRepository.save(incident));
    }

    // ── 2. List incidents (with optional filters) ─────────────────────────────

    public List<IncidentResponse> getIncidents(
            String category,
            IncidentStatus status,
            Priority priority,
            Long responderId) {

        return incidentRepository
                .findWithFilters(category, status, priority, responderId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // ── 3. Update status ──────────────────────────────────────────────────────

    @Transactional
    public IncidentResponse updateStatus(Long incidentId, UpdateStatusRequest request) {
        Incident incident = findIncidentOrThrow(incidentId);

        IncidentStatus oldStatus = incident.getStatus();
        IncidentStatus newStatus = request.getStatus();

        if (oldStatus == newStatus) {
            throw new BadRequestException(
                    "Incident is already in status: " + newStatus);
        }

        incident.setStatus(newStatus);
        incident.getHistoryLog().add(
                logEntry("Status changed from " + oldStatus + " to " + newStatus));

        return toResponse(incidentRepository.save(incident));
    }

    // ── 4. Assign responder ───────────────────────────────────────────────────

    @Transactional
    public IncidentResponse assignResponder(Long incidentId, AssignResponderRequest request) {
        Incident incident = findIncidentOrThrow(incidentId);

        User responder = userRepository.findById(request.getResponderId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with id: " + request.getResponderId()));

        // Only users with RESPONDER role can be assigned
        if (responder.getRole() != Role.RESPONDER) {
            throw new BadRequestException(
                    "User " + responder.getName() + " does not have the RESPONDER role");
        }

        incident.setAssignedResponder(responder);

        // Auto-advance status to ASSIGNED if still REPORTED
        if (incident.getStatus() == IncidentStatus.REPORTED) {
            incident.setStatus(IncidentStatus.ASSIGNED);
            incident.getHistoryLog().add(logEntry("Status auto-changed to ASSIGNED"));
        }

        incident.getHistoryLog().add(
                logEntry("Responder assigned: " + responder.getName()
                        + " (id=" + responder.getId() + ")"));

        return toResponse(incidentRepository.save(incident));
    }

    // ── 5. Dashboard ──────────────────────────────────────────────────────────

    public DashboardResponse getDashboard() {
        List<Incident> all = incidentRepository.findAll();

        // Count by status
        Map<String, Long> byStatus = all.stream()
                .collect(Collectors.groupingBy(
                        i -> i.getStatus().name(),
                        Collectors.counting()));

        // Count by priority
        Map<String, Long> byPriority = all.stream()
                .collect(Collectors.groupingBy(
                        i -> i.getPriority().name(),
                        Collectors.counting()));

        long resolved = byStatus.getOrDefault(IncidentStatus.RESOLVED.name(), 0L);
        long closed   = byStatus.getOrDefault(IncidentStatus.CLOSED.name(),   0L);
        long active   = all.size() - resolved - closed;

        return DashboardResponse.builder()
                .totalIncidents(all.size())
                .activeIncidents(active)
                .resolvedIncidents(resolved)
                .closedIncidents(closed)
                .byPriority(byPriority)
                .byStatus(byStatus)
                .build();
    }

    // ── 6. Panic button ───────────────────────────────────────────────────────

    @Transactional
    public IncidentResponse triggerPanic(PanicRequest request) {
        Incident incident = Incident.builder()
                .category("PANIC")
                .location(request.getLocation())
                .priority(Priority.HIGH)
                .timestamp(LocalDateTime.now())
                .status(IncidentStatus.REPORTED)
                .build();

        incident.getHistoryLog().add(
                logEntry("PANIC BUTTON triggered – HIGH priority incident auto-created"));

        return toResponse(incidentRepository.save(incident));
    }

    // ── 7. Daily summary (Admin) ──────────────────────────────────────────────

    public DailySummaryResponse getDailySummary(LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end   = date.plusDays(1).atStartOfDay();

        List<Incident> incidents = incidentRepository.findByTimestampBetween(start, end);

        long resolved   = incidents.stream()
                .filter(i -> i.getStatus() == IncidentStatus.RESOLVED
                          || i.getStatus() == IncidentStatus.CLOSED)
                .count();

        Map<String, Long> byCategory = incidents.stream()
                .collect(Collectors.groupingBy(
                        Incident::getCategory, Collectors.counting()));

        Map<String, Long> byPriority = incidents.stream()
                .collect(Collectors.groupingBy(
                        i -> i.getPriority().name(), Collectors.counting()));

        List<IncidentResponse> incidentDtos = incidents.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());

        return DailySummaryResponse.builder()
                .date(date.toString())
                .total(incidents.size())
                .resolved(resolved)
                .unresolved(incidents.size() - resolved)
                .byCategory(byCategory)
                .byPriority(byPriority)
                .incidents(incidentDtos)
                .build();
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    /** Fetch incident or throw 404. */
    private Incident findIncidentOrThrow(Long id) {
        return incidentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Incident not found with id: " + id));
    }

    /**
     * Builds a timestamped log entry string.
     * Format: "2025-04-15T10:30:00 | <message>"
     */
    private String logEntry(String message) {
        String ts = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"));
        return ts + " | " + message;
    }

    /** Maps an Incident entity to an IncidentResponse DTO. */
    private IncidentResponse toResponse(Incident incident) {
        User responder = incident.getAssignedResponder();

        return IncidentResponse.builder()
                .id(incident.getId())
                .category(incident.getCategory())
                .location(incident.getLocation())
                .priority(incident.getPriority())
                .timestamp(incident.getTimestamp())
                .status(incident.getStatus())
                .historyLog(incident.getHistoryLog())
                .assignedResponderId(responder != null ? responder.getId()   : null)
                .assignedResponderName(responder != null ? responder.getName() : null)
                .build();
    }
}
