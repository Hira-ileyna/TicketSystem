package com.ticketsystem.controller;

import com.ticketsystem.dto.dashboard.DashboardMetricsDTO;
import com.ticketsystem.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * EN: COMPANY_ADMIN analytics dashboard endpoint.
 * TR: COMPANY_ADMIN analitik dashboard uç noktası.
 */
@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Company analytics and metrics")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('COMPANY_ADMIN')")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/metrics")
    @Operation(summary = "Get aggregated ticket metrics and employee workload for your company")
    public ResponseEntity<DashboardMetricsDTO> getMetrics() {
        return ResponseEntity.ok(dashboardService.getMetrics());
    }
}
