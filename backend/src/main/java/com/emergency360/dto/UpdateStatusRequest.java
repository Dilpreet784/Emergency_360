package com.emergency360.dto;

import com.emergency360.enums.IncidentStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** Body for PUT /incidents/{id}/status. */
@Data
public class UpdateStatusRequest {
    @NotNull(message = "Status is required")
    private IncidentStatus status;
}
