package com.emergency360.dto;

import com.emergency360.enums.IncidentStatus;
import com.emergency360.enums.Priority;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/** Full incident view returned to the client. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IncidentResponse {
    private Long           id;
    private String         category;
    private String         location;
    private Priority       priority;
    private LocalDateTime  timestamp;
    private IncidentStatus status;
    private List<String>   historyLog;

    // Responder info – null when not yet assigned
    private Long   assignedResponderId;
    private String assignedResponderName;
}
