package com.ishaxnn.eventregistration.analytics;

public record EventAnalyticsResponse(
		long eventId,
		String eventTitle,
		int capacity,
		long confirmedCount,
		long waitlistedCount,
		long cancelledCount,
		long availableSeats) {
}
