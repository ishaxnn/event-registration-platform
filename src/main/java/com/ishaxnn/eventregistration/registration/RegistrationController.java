package com.ishaxnn.eventregistration.registration;

import java.util.List;

import com.ishaxnn.eventregistration.security.AuthPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RegistrationController {

	private final RegistrationService registrationService;

	public RegistrationController(RegistrationService registrationService) {
		this.registrationService = registrationService;
	}

	@PostMapping("/api/events/{eventId}/registrations")
	@ResponseStatus(HttpStatus.CREATED)
	public RegistrationResponse register(
			@PathVariable long eventId,
			@AuthenticationPrincipal AuthPrincipal principal) {
		return registrationService.register(eventId, principal);
	}

	@GetMapping("/api/me/registrations")
	public List<RegistrationResponse> listMine(@AuthenticationPrincipal AuthPrincipal principal) {
		return registrationService.listMine(principal);
	}

	@DeleteMapping("/api/registrations/{registrationId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void cancel(
			@PathVariable long registrationId,
			@AuthenticationPrincipal AuthPrincipal principal) {
		registrationService.cancel(registrationId, principal);
	}
}
