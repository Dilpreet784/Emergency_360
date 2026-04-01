package com.emergency360.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/** Daily report returned to admins via GET /incidents/daily-summary. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DailySummaryResponse {
    private String date;          // e.g. "2025-04-15"
    private long   total;
    private long   resolved;
    private long   unresolved;

    /** e.g. { "FIRE": 3, "MEDICAL": 5 } */
    private Map<String, Long> byCategory;

    /** e.g. { "HIGH": 4, "MEDIUM": 2, "LOW": 1 } */
    private Map<String, Long> byPriority;

    /** Full list of incidents that occurred on this day. */
    private List<IncidentResponse> incidents;
}
