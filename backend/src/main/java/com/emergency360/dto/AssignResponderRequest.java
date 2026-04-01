package com.emergency360.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** Body for PUT /incidents/{id}/assign. */
@Data
public class AssignResponderRequest {
    @NotNull(message = "Responder ID is required")
    private Long responderId;
}
