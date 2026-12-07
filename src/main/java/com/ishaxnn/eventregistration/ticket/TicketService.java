package com.ishaxnn.eventregistration.ticket;

import com.ishaxnn.eventregistration.registration.RegistrationEntity;
import com.ishaxnn.eventregistration.registration.RegistrationStatus;
import com.ishaxnn.eventregistration.security.AuthPrincipal;
import com.ishaxnn.eventregistration.notification.TicketIssuedNotification;
import com.ishaxnn.eventregistration.user.UserRole;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TicketService {

	private final TicketRepository ticketRepository;
	private final TicketQrCodeService qrCodeService;
	private final ApplicationEventPublisher eventPublisher;

	public TicketService(
			TicketRepository ticketRepository,
			TicketQrCodeService qrCodeService,
			ApplicationEventPublisher eventPublisher) {
		this.ticketRepository = ticketRepository;
		this.qrCodeService = qrCodeService;
		this.eventPublisher = eventPublisher;
	}

	@Transactional
	public TicketEntity issueFor(RegistrationEntity registration) {
		TicketEntity ticket = ticketRepository.save(new TicketEntity(registration));
		var event = registration.getEvent();
		var attendee = registration.getUser();
		eventPublisher.publishEvent(new TicketIssuedNotification(
				attendee.getFullName(), attendee.getEmail(), event.getTitle(), event.getStartsAt(),
				event.getLocation(), ticket.getCode()));
		return ticket;
	}

	@Transactional(readOnly = true)
	public byte[] qrCodeFor(String code, AuthPrincipal principal) {
		TicketEntity ticket = ticketRepository.findByCode(code)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ticket not found."));
		if (ticket.getRegistration().getStatus() != RegistrationStatus.CONFIRMED) {
			throw new ResponseStatusException(HttpStatus.GONE, "This ticket is no longer valid.");
		}
		if (!ticket.getRegistration().getUser().getId().equals(principal.userId())
				&& principal.role() != UserRole.ADMIN) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This ticket belongs to another attendee.");
		}
		return qrCodeService.createPng(ticket.getCode());
	}

	@Transactional(readOnly = true)
	public TicketValidationResponse validateForAdmin(String code) {
		TicketEntity ticket = ticketRepository.findByCode(code)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ticket not found."));
		RegistrationStatus status = ticket.getRegistration().getStatus();
		return new TicketValidationResponse(
				ticket.getCode(),
				status == RegistrationStatus.CONFIRMED,
				ticket.getRegistration().getUser().getFullName(),
				ticket.getRegistration().getEvent().getTitle(),
				ticket.getRegistration().getEvent().getStartsAt());
	}
}
