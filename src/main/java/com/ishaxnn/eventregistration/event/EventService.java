package com.ishaxnn.eventregistration.event;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Service;

@Service
public class EventService {

	private final AtomicLong nextId = new AtomicLong(1);
	private final ConcurrentMap<Long, EventResponse> events = new ConcurrentHashMap<>();

	public EventResponse createEvent(CreateEventRequest request) {
		long id = nextId.getAndIncrement();
		EventResponse event = new EventResponse(
				id,
				request.title(),
				request.description(),
				request.location(),
				request.startsAt(),
				request.capacity(),
				0,
				request.capacity());

		events.put(id, event);
		return event;
	}

	public List<EventResponse> listEvents() {
		return events.values().stream()
				.sorted(Comparator.comparing(EventResponse::startsAt))
				.toList();
	}
}
