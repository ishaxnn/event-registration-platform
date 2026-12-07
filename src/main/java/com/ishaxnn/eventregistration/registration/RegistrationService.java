package com.ishaxnn.eventregistration.registration;

import java.util.List;

import com.ishaxnn.eventregistration.event.EventEntity;
import com.ishaxnn.eventregistration.event.EventRepository;
import com.ishaxnn.eventregistration.security.AuthPrincipal;
import com.ishaxnn.eventregistration.ticket.TicketEntity;
import com.ishaxnn.eventregistration.ticket.TicketRepository;
import com.ishaxnn.eventregistration.ticket.TicketService;
import com.ishaxnn.eventregistration.user.UserEntity;
import com.ishaxnn.eventregistration.user.UserRepository;
import com.ishaxnn.eventregistration.user.UserRole;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RegistrationService {

	private final EventRepository eventRepository;
	private final RegistrationRepository registrationRepository;
	private final UserRepository userRepository;
	private final TicketRepository ticketRepository;
	private final TicketService ticketService;

	public RegistrationService(
			EventRepository eventRepository,
			RegistrationRepository registrationRepository,
			UserRepository userRepository,
			TicketRepository ticketRepository,
			TicketService ticketService) {
		this.eventRepository = eventRepository;
		this.registrationRepository = registrationRepository;
		this.userRepository = userRepository;
		this.ticketRepository = ticketRepository;
		this.ticketService = ticketService;
	}

	@Transactional
	public RegistrationResponse register(long eventId, AuthPrincipal principal) {
		EventEntity event = eventRepository.findByIdForUpdate(eventId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found."));
		if (registrationRepository.existsByEvent_IdAndUser_Id(eventId, principal.userId())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "You already have a registration for this event.");
		}
		UserEntity user = userRepository.findById(principal.userId())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Account no longer exists."));

		RegistrationStatus status;
		if (event.getRegisteredCount() < event.getCapacity()) {
			event.reserveSeat();
			status = RegistrationStatus.CONFIRMED;
		} else {
			status = RegistrationStatus.WAITLISTED;
		}
		eventRepository.save(event);
		RegistrationEntity registration = registrationRepository.save(new RegistrationEntity(event, user, status));
		if (status == RegistrationStatus.CONFIRMED) {
			issueTicket(registration);
		}
		return toResponse(registration);
	}

	@Transactional(readOnly = true)
	public List<RegistrationResponse> listMine(AuthPrincipal principal) {
		return registrationRepository.findByUser_IdOrderByCreatedAtDesc(principal.userId()).stream()
				.map(this::toResponse)
				.toList();
	}

	@Transactional
	public void cancel(long registrationId, AuthPrincipal principal) {
		long eventId = registrationRepository.findEventIdById(registrationId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Registration not found."));
		EventEntity event = eventRepository.findByIdForUpdate(eventId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found."));
		RegistrationEntity registration = registrationRepository.findById(registrationId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Registration not found."));
		if (!registration.getUser().getId().equals(principal.userId()) && principal.role() != UserRole.ADMIN) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only cancel your own registration.");
		}
		if (registration.getStatus() == RegistrationStatus.CANCELLED) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Registration is already cancelled.");
		}

		boolean wasConfirmed = registration.getStatus() == RegistrationStatus.CONFIRMED;
		registration.setStatus(RegistrationStatus.CANCELLED);
		if (wasConfirmed) {
			event.releaseSeat();
			promoteNextWaitlisted(event);
		}
		eventRepository.save(event);
	}

	private void promoteNextWaitlisted(EventEntity event) {
		registrationRepository.findFirstByEvent_IdAndStatusOrderByCreatedAtAscIdAsc(
					event.getId(), RegistrationStatus.WAITLISTED)
				.ifPresent(waitlisted -> {
					waitlisted.setStatus(RegistrationStatus.CONFIRMED);
					event.reserveSeat();
					issueTicket(waitlisted);
				});
	}

	private void issueTicket(RegistrationEntity registration) {
		ticketService.issueFor(registration);
	}

	private RegistrationResponse toResponse(RegistrationEntity registration) {
		EventEntity event = registration.getEvent();
		Integer waitlistPosition = null;
		String ticketCode = null;
		String qrCodeUrl = null;
		if (registration.getStatus() == RegistrationStatus.WAITLISTED) {
			List<RegistrationEntity> waitlist = registrationRepository.findByEvent_IdAndStatusOrderByCreatedAtAscIdAsc(
					event.getId(), RegistrationStatus.WAITLISTED);
			for (int index = 0; index < waitlist.size(); index++) {
				if (waitlist.get(index).getId().equals(registration.getId())) {
					waitlistPosition = index + 1;
					break;
				}
			}
		} else if (registration.getStatus() == RegistrationStatus.CONFIRMED) {
			ticketCode = ticketRepository.findByRegistration_Id(registration.getId())
					.map(TicketEntity::getCode)
					.orElse(null);
			if (ticketCode != null) {
				qrCodeUrl = "/api/tickets/" + ticketCode + "/qr";
			}
		}
		return new RegistrationResponse(
				registration.getId(), event.getId(), event.getTitle(), event.getStartsAt(),
				registration.getStatus(), waitlistPosition, ticketCode, qrCodeUrl);
	}
}
