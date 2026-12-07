package com.ishaxnn.eventregistration.user;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

import com.ishaxnn.eventregistration.security.JwtService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;
	private final LoginAttemptTracker loginAttemptTracker;

	public AuthService(
			UserRepository userRepository,
			PasswordEncoder passwordEncoder,
			JwtService jwtService,
			LoginAttemptTracker loginAttemptTracker) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.jwtService = jwtService;
		this.loginAttemptTracker = loginAttemptTracker;
	}

	@Transactional
	public UserResponse register(RegisterUserRequest request) {
		String email = normalizeEmail(request.email());
		if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password must be 72 UTF-8 bytes or shorter.");
		}
		if (userRepository.existsByEmailIgnoreCase(email)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with this email already exists.");
		}
		UserEntity user = new UserEntity(
				email,
				request.fullName().trim(),
				passwordEncoder.encode(request.password()),
				UserRole.ATTENDEE);
		try {
			return toResponse(userRepository.saveAndFlush(user));
		} catch (DataIntegrityViolationException exception) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with this email already exists.", exception);
		}
	}

	@Transactional(readOnly = true)
	public LoginResponse login(LoginRequest request) {
		String email = normalizeEmail(request.email());
		loginAttemptTracker.rejectIfBlocked(email);
		UserEntity user = userRepository.findByEmailIgnoreCase(email).orElse(null);
		if (user == null || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
			loginAttemptTracker.recordFailure(email);
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password.");
		}
		loginAttemptTracker.clear(email);
		return new LoginResponse(jwtService.issueToken(user), "Bearer", JwtService.TOKEN_LIFETIME_SECONDS);
	}

	private UserResponse toResponse(UserEntity user) {
		return new UserResponse(user.getId(), user.getFullName(), user.getEmail(), user.getRole());
	}

	public static String normalizeEmail(String email) {
		return email.trim().toLowerCase(Locale.ROOT);
	}
}
