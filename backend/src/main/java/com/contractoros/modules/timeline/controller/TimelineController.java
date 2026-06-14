package com.contractoros.modules.timeline.controller;

import com.contractoros.common.dto.ApiResponse;
import com.contractoros.modules.timeline.dto.TimelineEventResponse;
import com.contractoros.modules.timeline.service.TimelineService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class TimelineController {

    private final TimelineService timelineService;

    public TimelineController(TimelineService timelineService) {
        this.timelineService = timelineService;
    }

    @GetMapping("/api/projects/{projectId}/timeline")
    public ApiResponse<List<TimelineEventResponse>> getProjectTimeline(@PathVariable Long projectId) {
        return ApiResponse.ok(timelineService.getProjectTimeline(projectId));
    }

    @GetMapping("/api/timeline")
    public ApiResponse<List<TimelineEventResponse>> getRecentTimeline() {
        return ApiResponse.ok(timelineService.getRecentTimelineForOwner());
    }
}
