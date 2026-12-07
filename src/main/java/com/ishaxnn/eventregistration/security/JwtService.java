package com.ishaxnn.eventregistration.security;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.Map;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import com.ishaxnn.eventregistration.user.UserEntity;
import com.ishaxnn.eventregistration.user.UserRole;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

	public static final long TOKEN_LIFETIME_SECONDS = 3600;
	private static final Logger logger = LoggerFactory.getLogger(JwtService.class);
	private static final Base64.Encoder URL_ENCODER = Base64.getUrlEncoder().withoutPadding();
	private static final Base64.Decoder URL_DECODER = Base64.getUrlDecoder();

	private final byte[] secret;
	private final ObjectMapper objectMapper;

	public JwtService(@Value("${app.jwt.secret:}") String configuredSecret, ObjectMapper objectMapper) {
		this.objectMapper = objectMapper;
		if (configuredSecret.isBlank()) {
			this.secret = new byte[32];
			new SecureRandom().nextBytes(this.secret);
			logger.warn("APP_JWT_SECRET is unset; using a temporary signing key for this run. Tokens will expire when the app restarts.");
		} else {
			try {
				this.secret = Base64.getDecoder().decode(configuredSecret);
			} catch (IllegalArgumentException exception) {
				throw new IllegalStateException("APP_JWT_SECRET must be a Base64-encoded 32-byte or longer secret.", exception);
			}
			if (this.secret.length < 32) {
				throw new IllegalStateException("APP_JWT_SECRET must decode to at least 32 bytes.");
			}
		}
	}

	public String issueToken(UserEntity user) {
		try {
			Instant now = Instant.now();
			String header = encodeJson(Map.of("alg", "HS256", "typ", "JWT"));
			String payload = encodeJson(Map.of(
					"sub", user.getEmail(),
					"uid", user.getId(),
					"role", user.getRole().name(),
					"iat", now.getEpochSecond(),
					"exp", now.plus(TOKEN_LIFETIME_SECONDS, ChronoUnit.SECONDS).getEpochSecond()));
			String unsignedToken = header + "." + payload;
			return unsignedToken + "." + URL_ENCODER.encodeToString(sign(unsignedToken));
		} catch (Exception exception) {
			throw new IllegalStateException("Could not create access token.", exception);
		}
	}

	public TokenClaims parseToken(String token) {
		try {
			String[] parts = token.split("\\.");
			if (parts.length != 3) {
				return null;
			}
			JsonNode header = objectMapper.readTree(URL_DECODER.decode(parts[0]));
			if (!"HS256".equals(header.path("alg").asText())) {
				return null;
			}

			String unsignedToken = parts[0] + "." + parts[1];
			byte[] expectedSignature = sign(unsignedToken);
			byte[] suppliedSignature = URL_DECODER.decode(parts[2]);
			if (!MessageDigest.isEqual(expectedSignature, suppliedSignature)) {
				return null;
			}

			JsonNode payload = objectMapper.readTree(URL_DECODER.decode(parts[1]));
			long userId = payload.path("uid").asLong(0);
			String email = payload.path("sub").asText("");
			long expiresAt = payload.path("exp").asLong(0);
			UserRole role = UserRole.valueOf(payload.path("role").asText());
			if (userId <= 0 || email.isBlank() || expiresAt <= Instant.now().getEpochSecond()) {
				return null;
			}
			return new TokenClaims(userId, email, role);
		} catch (Exception exception) {
			return null;
		}
	}

	private String encodeJson(Object value) throws Exception {
		return URL_ENCODER.encodeToString(objectMapper.writeValueAsBytes(value));
	}

	private byte[] sign(String value) throws GeneralSecurityException {
		Mac mac = Mac.getInstance("HmacSHA256");
		mac.init(new SecretKeySpec(secret, "HmacSHA256"));
		return mac.doFinal(value.getBytes(StandardCharsets.US_ASCII));
	}

	public record TokenClaims(long userId, String email, UserRole role) {
	}
}
