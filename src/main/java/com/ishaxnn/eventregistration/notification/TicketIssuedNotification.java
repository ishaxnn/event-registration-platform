package com.ishaxnn.eventregistration.notification;

import java.time.OffsetDateTime;

public record TicketIssuedNotification(
		String attendeeName,
		String attendeeEmail,
		String eventTitle,
		OffsetDateTime startsAt,
		String location,
		String ticketCode) {
}
