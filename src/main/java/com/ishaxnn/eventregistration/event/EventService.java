package com.ishaxnn.eventregistration.event;

import java.util.List;

import org.springframework.stereotype.Service;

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
