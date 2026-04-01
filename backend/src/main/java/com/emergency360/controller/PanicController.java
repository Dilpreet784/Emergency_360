package com.emergency360.controller;

import com.emergency360.dto.IncidentResponse;
import com.emergency360.dto.PanicRequest;
import com.emergency360.service.IncidentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Panic Button endpoint.
 *
 * POST /panic  →  instantly creates a HIGH-priority REPORTED incident.
 *
 * The client only needs to send the current location.
 * Category is set to "PANIC", priority to HIGH, status to REPORTED.
 *
 * Example request body:
 * {
 *   "location": "Lat: 30.7046, Lng: 76.7179"
 * }
 */
@RestController
@RequestMapping("/panic")
@RequiredArgsConstructor
public class PanicController {

    private final IncidentService incidentService;

    @PostMapping
    public ResponseEntity<IncidentResponse> triggerPanic(
            @Valid @RequestBody PanicRequest request) {

        IncidentResponse response = incidentService.triggerPanic(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
