package com.ishaxnn.eventregistration.analytics;

public record PlatformAnalyticsResponse(
		long eventCount,
		long registrationCount,
		long confirmedCount,
		long waitlistedCount,
		long cancelledCount,
		long totalCapacity,
		long availableSeats) {
}
