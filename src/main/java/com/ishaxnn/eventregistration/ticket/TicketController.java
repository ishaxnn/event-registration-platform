package com.ishaxnn.eventregistration.ticket;

import com.ishaxnn.eventregistration.security.AuthPrincipal;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TicketController {

	private final TicketService ticketService;

	public TicketController(TicketService ticketService) {
		this.ticketService = ticketService;
	}

	@GetMapping(value = "/api/tickets/{code}/qr", produces = MediaType.IMAGE_PNG_VALUE)
	public ResponseEntity<byte[]> qrCode(
			@PathVariable String code,
			@AuthenticationPrincipal AuthPrincipal principal) {
		return ResponseEntity.ok()
				.contentType(MediaType.IMAGE_PNG)
				.cacheControl(CacheControl.noStore())
				.body(ticketService.qrCodeFor(code, principal));
	}

	@GetMapping("/api/admin/tickets/{code}")
	public TicketValidationResponse validate(@PathVariable String code) {
		return ticketService.validateForAdmin(code);
	}
}
