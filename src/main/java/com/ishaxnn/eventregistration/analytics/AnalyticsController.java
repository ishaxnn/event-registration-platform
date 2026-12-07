package com.ishaxnn.eventregistration.analytics;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AnalyticsController {

	private final AnalyticsService analyticsService;

	public AnalyticsController(AnalyticsService analyticsService) {
		this.analyticsService = analyticsService;
	}

	@GetMapping("/analytics")
	public PlatformAnalyticsResponse platformSummary() {
		return analyticsService.platformSummary();
	}

	@GetMapping("/events/{eventId}/analytics")
	public EventAnalyticsResponse eventSummary(@PathVariable long eventId) {
		return analyticsService.eventSummary(eventId);
	}
}
