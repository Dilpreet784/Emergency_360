package com.emergency360.dto;

import com.emergency360.enums.Priority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** Body for POST /incidents. */
@Data
public class CreateIncidentRequest {

    @NotBlank(message = "Category is required")
    private String category;

    @NotBlank(message = "Location is required")
    private String location;

    @NotNull(message = "Priority is required (HIGH, MEDIUM, LOW)")
    private Priority priority;
}
