package com.ishaxnn.eventregistration;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.ishaxnn.eventregistration.user.LoginAttemptTracker;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpStatus;

import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
		"spring.datasource.url=jdbc:h2:mem:event_registration_test;MODE=MySQL;DB_CLOSE_DELAY=-1",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"spring.datasource.driver-class-name=org.h2.Driver",
		"spring.jpa.hibernate.ddl-auto=create-drop",
		"app.jwt.secret=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=",
		"app.admin.email=admin@example.com",
		"app.admin.password=admin-integration-password-123",
		"app.mail.enabled=false"
})
class EventRegistrationPlatformApplicationTests {

	@LocalServerPort
	private int port;
	private final HttpClient http = HttpClient.newHttpClient();
	private final ObjectMapper json = new ObjectMapper();

	@Test
	void contextLoads() {
	}

	@Test
	void capacityWaitlistPromotionQrAndAdminAnalyticsWorkTogether() {
		String adminToken = login("admin@example.com", "admin-integration-password-123");
		assertThat(adminToken).isNotBlank();

		ApiResponse firstAttendee = post("/api/auth/register", Map.of(
				"fullName", "Attendee One", "email", "one@example.com", "password", "attendee-password-123"), null);
		ApiResponse secondAttendee = post("/api/auth/register", Map.of(
				"fullName", "Attendee Two", "email", "two@example.com", "password", "attendee-password-123"), null);
		assertThat(firstAttendee.status()).isEqualTo(201);
		assertThat(secondAttendee.status()).isEqualTo(201);

		ApiResponse eventResponse = post("/api/events", Map.of(
				"title", "Capacity Integration Test",
				"description", "One seat for the test.",
				"location", "Test Hall",
				"startsAt", OffsetDateTime.now().plusDays(30).toString(),
				"capacity", 1), adminToken);
		assertThat(eventResponse.status()).isEqualTo(201);
		long eventId = ((Number) eventResponse.json().get("id")).longValue();

		String firstToken = login("one@example.com", "attendee-password-123");
		String secondToken = login("two@example.com", "attendee-password-123");
		ApiResponse firstRegistration = post("/api/events/" + eventId + "/registrations", Map.of(), firstToken);
		ApiResponse secondRegistration = post("/api/events/" + eventId + "/registrations", Map.of(), secondToken);
		assertThat(firstRegistration.status()).isEqualTo(201);
		assertThat(firstRegistration.json().get("status")).isEqualTo("CONFIRMED");
		assertThat(firstRegistration.json().get("ticketCode")).isNotNull();
		assertThat(secondRegistration.json().get("status")).isEqualTo("WAITLISTED");
		assertThat(secondRegistration.json().get("waitlistPosition")).isEqualTo(1);

		String firstCode = (String) firstRegistration.json().get("ticketCode");
		ApiResponse qr = request("GET", "/api/tickets/" + firstCode + "/qr", null, firstToken);
		assertThat(qr.status()).isEqualTo(200);
		assertThat(qr.contentType()).startsWith("image/png");
		assertThat(qr.body()).isNotEmpty();

		long registrationId = ((Number) firstRegistration.json().get("registrationId")).longValue();
		ApiResponse cancelled = request("DELETE", "/api/registrations/" + registrationId, null, firstToken);
		assertThat(cancelled.status()).isEqualTo(204);

		ApiResponse promoted = request("GET", "/api/me/registrations", null, secondToken);
		ApiResponse validation = request("GET", "/api/admin/tickets/" + firstCode, null, adminToken);
		ApiResponse analytics = request("GET", "/api/admin/events/" + eventId + "/analytics", null, adminToken);
		assertThat(promoted.status()).isEqualTo(200);
		assertThat(new String(promoted.body(), StandardCharsets.UTF_8)).contains("CONFIRMED");
		assertThat(validation.status()).isEqualTo(200);
		assertThat(analytics.status()).isEqualTo(200);
		assertThat(analytics.json().get("confirmedCount")).isEqualTo(1);
		assertThat(analytics.json().get("waitlistedCount")).isEqualTo(0);
	}

	@Test
	void anonymousUsersCannotCreateEvents() {
		ApiResponse response = post("/api/events", Map.of(
				"title", "Forbidden", "location", "Hall",
				"startsAt", OffsetDateTime.now().plusDays(30).toString(), "capacity", 1), null);
		assertThat(response.status()).isEqualTo(HttpStatus.UNAUTHORIZED.value());
	}

	private String login(String email, String password) {
		ApiResponse response = post("/api/auth/login", Map.of("email", email, "password", password), null);
		assertThat(response.status()).isEqualTo(200);
		return (String) response.json().get("accessToken");
	}

	private ApiResponse post(String path, Object body, String token) {
		return request("POST", path, body, token);
	}

	private ApiResponse request(String method, String path, Object body, String token) {
		try {
			HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path));
			if (body != null) builder.header("Content-Type", "application/json");
			if (token != null) builder.header("Authorization", "Bearer " + token);
			HttpRequest request = body == null
					? builder.method(method, HttpRequest.BodyPublishers.noBody()).build()
					: builder.method(method, HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body))).build();
			HttpResponse<byte[]> response = http.send(request, HttpResponse.BodyHandlers.ofByteArray());
			return new ApiResponse(response.statusCode(), response.headers().firstValue("content-type").orElse(""), response.body());
		} catch (Exception exception) {
			throw new AssertionError("HTTP request failed: " + method + " " + path, exception);
		}
	}

	private record ApiResponse(int status, String contentType, byte[] body) {
		@SuppressWarnings("unchecked")
		Map<String, Object> json() {
			try {
				return new ObjectMapper().readValue(body, Map.class);
			} catch (Exception exception) {
				throw new AssertionError("Response was not valid JSON.", exception);
			}
		}
	}

	@TestConfiguration
	static class TestLoginAttemptConfiguration {
		@Bean
		@Primary
		LoginAttemptTracker testLoginAttemptTracker() {
			return new LoginAttemptTracker() {
				private final ConcurrentHashMap<String, Integer> failures = new ConcurrentHashMap<>();
				@Override public void rejectIfBlocked(String email) {
					if (failures.getOrDefault(email, 0) >= 5) {
						throw new org.springframework.web.server.ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS);
					}
				}
				@Override public void recordFailure(String email) { failures.merge(email, 1, Integer::sum); }
				@Override public void clear(String email) { failures.remove(email); }
			};
		}
	}
}
