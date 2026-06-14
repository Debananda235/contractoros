package com.contractoros.modules.dashboard.dto;

import com.contractoros.modules.timeline.dto.TimelineEventResponse;

import java.math.BigDecimal;
import java.util.List;

public record DashboardSummaryResponse(
        long activeProjects,
        BigDecimal totalOutstandingReceivable,
        BigDecimal totalPendingLabourPayments,
        List<TimelineEventResponse> recentTimelineEvents
) {
}
