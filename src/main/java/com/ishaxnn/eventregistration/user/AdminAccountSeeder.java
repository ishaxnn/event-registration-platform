package com.ishaxnn.eventregistration.user;

import java.nio.charset.StandardCharsets;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class AdminAccountSeeder implements ApplicationRunner {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final String adminEmail;
	private final String adminPassword;
	private final String adminName;

	public AdminAccountSeeder(
			UserRepository userRepository,
			PasswordEncoder passwordEncoder,
			@Value("${app.admin.email:}") String adminEmail,
			@Value("${app.admin.password:}") String adminPassword,
			@Value("${app.admin.name:Platform Admin}") String adminName) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.adminEmail = adminEmail;
		this.adminPassword = adminPassword;
		this.adminName = adminName;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		if (adminEmail.isBlank() && adminPassword.isBlank()) {
			return;
		}
		if (adminEmail.isBlank() || adminPassword.isBlank()) {
			throw new IllegalStateException("Set both ADMIN_EMAIL and ADMIN_PASSWORD, or leave both unset.");
		}
		int passwordBytes = adminPassword.getBytes(StandardCharsets.UTF_8).length;
		if (passwordBytes < 12 || passwordBytes > 72) {
			throw new IllegalStateException("ADMIN_PASSWORD must be between 12 and 72 UTF-8 bytes.");
		}

		String normalizedEmail = AuthService.normalizeEmail(adminEmail);
		UserEntity admin = userRepository.findByEmailIgnoreCase(normalizedEmail)
				.orElseGet(() -> new UserEntity(
						normalizedEmail,
						adminName,
						passwordEncoder.encode(adminPassword),
						UserRole.ADMIN));
		if (admin.getRole() != UserRole.ADMIN) {
			admin.setRole(UserRole.ADMIN);
		}
		if (!passwordEncoder.matches(adminPassword, admin.getPasswordHash())) {
			admin.setPasswordHash(passwordEncoder.encode(adminPassword));
		}
		userRepository.save(admin);
	}
}
