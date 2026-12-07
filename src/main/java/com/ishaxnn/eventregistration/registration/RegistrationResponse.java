package com.ishaxnn.eventregistration.registration;

import java.time.OffsetDateTime;

public record RegistrationResponse(
		long registrationId,
		long eventId,
		String eventTitle,
		OffsetDateTime startsAt,
		RegistrationStatus status,
		Integer waitlistPosition,
		String ticketCode,
		String qrCodeUrl) {
}
