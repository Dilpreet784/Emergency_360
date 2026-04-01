package com.emergency360.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/** Body for POST /panic. Only the current location is needed from the client. */
@Data
public class PanicRequest {

    @NotBlank(message = "Location is required")
    private String location;
}
