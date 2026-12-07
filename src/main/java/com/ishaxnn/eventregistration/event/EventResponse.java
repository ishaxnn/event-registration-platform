package com.ishaxnn.eventregistration.event;

import java.time.OffsetDateTime;

public record EventResponse(
		long id,
		String title,
		String description,
		String location,
		OffsetDateTime startsAt,
		int capacity,
		int registeredCount,
		int availableSeats) {
}
