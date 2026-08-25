package com.Kernova.ERP.domain.model;

import java.time.LocalDate;
import java.util.List;

public record ReviewFilter(
        Long employeeId,
        Long departmentId,
        Long positionId,
        Long reviewerId,
        List<PerformanceStatus> statuses,
        String reviewPeriod,
        LocalDate dateFrom,
        LocalDate dateTo
) {
}
