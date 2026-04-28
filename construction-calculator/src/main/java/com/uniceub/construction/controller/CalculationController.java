package com.uniceub.construction.controller;

import com.uniceub.construction.dto.CalculationDTOs.CalculationRequest;
import com.uniceub.construction.dto.CalculationDTOs.CalculationResponse;
import com.uniceub.construction.service.CalculationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller exposing the construction material calculation API.
 *
 * <p>Base URL: {@code /api/v1/calculations}
 *
 * <p>Endpoints:
 * <ul>
 *   <li>{@code POST /calculate} — Submit a floor plan graph and receive
 *       material quantity estimates.</li>
 * </ul>
 *
 * <p>CORS is open for all origins to allow the HTML/JS frontend (served
 * as a static resource or from a dev server) to communicate freely with
 * the Spring Boot backend.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/calculations")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class CalculationController {

    private final CalculationService calculationService;

    /**
     * Accepts a floor plan graph (vertices + edges) plus dimensional
     * parameters and returns the computed material quantities.
     *
     * <p>Request body: {@link CalculationRequest}
     * <p>Response body: {@link CalculationResponse}
     *
     * @param request validated inbound DTO from the interactive canvas
     * @return 200 OK with the calculation results, or 400 on validation failure
     */
    @PostMapping("/calculate")
    public ResponseEntity<CalculationResponse> calculate(
            @Valid @RequestBody CalculationRequest request) {

        log.info("Received calculation request — pillars: {}, walls: {}",
                request.getPillars().size(), request.getWalls().size());

        CalculationResponse response = calculationService.calculate(request);

        return ResponseEntity.ok(response);
    }
}
