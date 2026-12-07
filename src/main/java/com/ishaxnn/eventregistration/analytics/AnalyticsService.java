package com.ishaxnn.eventregistration.analytics;

import com.ishaxnn.eventregistration.event.EventEntity;
import com.ishaxnn.eventregistration.event.EventRepository;
import com.ishaxnn.eventregistration.registration.RegistrationRepository;
import com.ishaxnn.eventregistration.registration.RegistrationStatus;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AnalyticsService {

	private final EventRepository eventRepository;
	private final RegistrationRepository registrationRepository;

	public AnalyticsService(EventRepository eventRepository, RegistrationRepository registrationRepository) {
		this.eventRepository = eventRepository;
		this.registrationRepository = registrationRepository;
	}

	@Transactional(readOnly = true)
	public PlatformAnalyticsResponse platformSummary() {
		long confirmed = registrationRepository.countByStatus(RegistrationStatus.CONFIRMED);
		long capacity = eventRepository.sumCapacity();
		return new PlatformAnalyticsResponse(
				eventRepository.count(),
				registrationRepository.count(),
				confirmed,
				registrationRepository.countByStatus(RegistrationStatus.WAITLISTED),
				registrationRepository.countByStatus(RegistrationStatus.CANCELLED),
				capacity,
				Math.max(0, capacity - confirmed));
	}

	@Transactional(readOnly = true)
	public EventAnalyticsResponse eventSummary(long eventId) {
		EventEntity event = eventRepository.findById(eventId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found."));
		long confirmed = registrationRepository.countByEvent_IdAndStatus(eventId, RegistrationStatus.CONFIRMED);
		return new EventAnalyticsResponse(
				event.getId(),
				event.getTitle(),
				event.getCapacity(),
				confirmed,
				registrationRepository.countByEvent_IdAndStatus(eventId, RegistrationStatus.WAITLISTED),
				registrationRepository.countByEvent_IdAndStatus(eventId, RegistrationStatus.CANCELLED),
				Math.max(0, event.getCapacity() - confirmed));
	}
}
