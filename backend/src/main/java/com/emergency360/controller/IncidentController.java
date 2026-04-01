package com.emergency360.controller;

import com.emergency360.dto.*;
import com.emergency360.enums.IncidentStatus;
import com.emergency360.enums.Priority;
import com.emergency360.service.IncidentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * REST controller for all incident-related operations.
 *
 * ┌────────────────────────────────────────────────────────────────────┐
 * │  Method │ URL                             │ Who can call           │
 * ├────────────────────────────────────────────────────────────────────┤
 * │  POST   │ /incidents                      │ USER, RESPONDER, ADMIN │
 * │  GET    │ /incidents                      │ USER, RESPONDER, ADMIN │
 * │  PUT    │ /incidents/{id}/status          │ RESPONDER, ADMIN       │
 * │  PUT    │ /incidents/{id}/assign          │ ADMIN                  │
 * │  GET    │ /incidents/dashboard            │ RESPONDER, ADMIN       │
 * │  GET    │ /incidents/daily-summary        │ ADMIN                  │
 * └────────────────────────────────────────────────────────────────────┘
 *
 * Role enforcement is handled in SecurityConfig – the controller itself
 * stays clean and focused on request/response handling.
 */
@RestController
@RequestMapping("/incidents")
@RequiredArgsConstructor
public class IncidentController {

    private final IncidentService incidentService;

    // ── POST /incidents ───────────────────────────────────────────────────────
    /**
     * Report a new incident.
     *
     * Request body:
     * {
     *   "category": "FIRE",
     *   "location": "Building A, Floor 3",
     *   "priority": "HIGH"
     * }
     */
    @PostMapping
    public ResponseEntity<IncidentResponse> createIncident(
            @Valid @RequestBody CreateIncidentRequest request) {

        IncidentResponse response = incidentService.createIncident(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ── GET /incidents ────────────────────────────────────────────────────────
    /**
     * List all incidents. All query params are optional and can be combined.
     *
     * Examples:
     *   GET /incidents
     *   GET /incidents?status=REPORTED
     *   GET /incidents?priority=HIGH&category=FIRE
     *   GET /incidents?responderId=3
     */
    @GetMapping
    public ResponseEntity<List<IncidentResponse>> getIncidents(
            @RequestParam(required = false) String         category,
            @RequestParam(required = false) IncidentStatus status,
            @RequestParam(required = false) Priority       priority,
            @RequestParam(required = false) Long           responderId) {

        List<IncidentResponse> incidents =
                incidentService.getIncidents(category, status, priority, responderId);
        return ResponseEntity.ok(incidents);
    }

    // ── PUT /incidents/{id}/status ────────────────────────────────────────────
    /**
     * Update the status of an incident.
     *
     * Request body:
     * { "status": "IN_PROGRESS" }
     *
     * Valid statuses: REPORTED | ASSIGNED | IN_PROGRESS | RESOLVED | CLOSED
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<IncidentResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateStatusRequest request) {

        IncidentResponse response = incidentService.updateStatus(id, request);
        return ResponseEntity.ok(response);
    }

    // ── PUT /incidents/{id}/assign ────────────────────────────────────────────
    /**
     * Assign a responder to an incident.
     *
     * Request body:
     * { "responderId": 5 }
     *
     * The user with the given ID must have role = RESPONDER.
     * If the incident is still REPORTED, it is automatically moved to ASSIGNED.
     */
    @PutMapping("/{id}/assign")
    public ResponseEntity<IncidentResponse> assignResponder(
            @PathVariable Long id,
            @Valid @RequestBody AssignResponderRequest request) {

        IncidentResponse response = incidentService.assignResponder(id, request);
        return ResponseEntity.ok(response);
    }

    // ── GET /incidents/dashboard ──────────────────────────────────────────────
    /**
     * Returns a high-level summary of all incidents.
     *
     * Response includes:
     *   - totalIncidents, activeIncidents, resolvedIncidents, closedIncidents
     *   - breakdown by priority (HIGH / MEDIUM / LOW)
     *   - breakdown by status
     */
    @GetMapping("/dashboard")
    public ResponseEntity<DashboardResponse> getDashboard() {
        return ResponseEntity.ok(incidentService.getDashboard());
    }

    // ── GET /incidents/daily-summary ──────────────────────────────────────────
    /**
     * Returns a summary of all incidents reported on a given date.
     *
     * Query param:
     *   date=2025-04-15   (defaults to today if omitted)
     *
     * Example:
     *   GET /incidents/daily-summary?date=2025-04-15
     */
    @GetMapping("/daily-summary")
    public ResponseEntity<DailySummaryResponse> getDailySummary(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        // Default to today if no date is provided
        if (date == null) {
            date = LocalDate.now();
        }

        return ResponseEntity.ok(incidentService.getDailySummary(date));
    }
}
