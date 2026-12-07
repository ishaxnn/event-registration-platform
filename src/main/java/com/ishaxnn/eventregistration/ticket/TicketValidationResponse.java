package com.ishaxnn.eventregistration.ticket;

import java.time.OffsetDateTime;

public record TicketValidationResponse(
		String ticketCode,
		boolean valid,
		String attendeeName,
		String eventTitle,
		OffsetDateTime startsAt) {
}
