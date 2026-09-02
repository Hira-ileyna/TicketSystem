package com.ticketsystem.service;

import com.ticketsystem.dto.dashboard.DashboardMetricsDTO;

/** EN: Provides aggregated analytics for the COMPANY_ADMIN dashboard. / TR: COMPANY_ADMIN dashboard'u için toplu analitik veriler sağlar. */
public interface DashboardService {
    DashboardMetricsDTO getMetrics();
}
