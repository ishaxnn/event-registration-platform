package com.ishaxnn.eventregistration.event;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class EventService {

	private final EventRepository eventRepository;

	public EventService(EventRepository eventRepository) {
		this.eventRepository = eventRepository;
	}

	public EventResponse createEvent(CreateEventRequest request) {
		EventEntity event = new EventEntity(
				request.title(),
				request.description(),
				request.location(),
				request.startsAt(),
				request.capacity());

		return toResponse(eventRepository.save(event));
	}

	public List<EventResponse> listEvents() {
		return eventRepository.findAllByOrderByStartsAtAsc().stream()
				.map(this::toResponse)
				.toList();
	}

	@Transactional(readOnly = true)
	public EventResponse getEvent(long eventId) {
		EventEntity event = eventRepository.findById(eventId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found."));
		return toResponse(event);
	}

	private EventResponse toResponse(EventEntity event) {
		return new EventResponse(
				event.getId(),
				event.getTitle(),
				event.getDescription(),
				event.getLocation(),
				event.getStartsAt(),
				event.getCapacity(),
				event.getRegisteredCount(),
				event.getCapacity() - event.getRegisteredCount());
	}
}
