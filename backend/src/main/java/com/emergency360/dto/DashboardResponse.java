package com.emergency360.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/** Summary counts returned by GET /incidents/dashboard. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardResponse {
    private long totalIncidents;
    private long activeIncidents;    // not RESOLVED or CLOSED
    private long resolvedIncidents;
    private long closedIncidents;

    /** e.g. { "HIGH": 5, "MEDIUM": 3, "LOW": 1 } */
    private Map<String, Long> byPriority;

    /** e.g. { "REPORTED": 4, "IN_PROGRESS": 2, ... } */
    private Map<String, Long> byStatus;
}
