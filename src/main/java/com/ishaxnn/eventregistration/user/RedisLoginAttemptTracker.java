package com.ishaxnn.eventregistration.user;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.HexFormat;
import java.util.Locale;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RedisLoginAttemptTracker implements LoginAttemptTracker {

	private static final String KEY_PREFIX = "auth:login-failures:";
	private static final DefaultRedisScript<Long> RECORD_FAILURE_SCRIPT = new DefaultRedisScript<>(
			"local failures = redis.call('INCR', KEYS[1]); "
					+ "if failures == 1 then redis.call('PEXPIRE', KEYS[1], ARGV[1]); end; "
					+ "return failures;",
			Long.class);
	private final StringRedisTemplate redis;
	private final long failureLimit;
	private final Duration window;

	public RedisLoginAttemptTracker(
			StringRedisTemplate redis,
			@Value("${app.auth.login-failure-limit:5}") long failureLimit,
			@Value("${app.auth.login-window:PT15M}") Duration window) {
		this.redis = redis;
		this.failureLimit = failureLimit;
		this.window = window;
	}

	@Override
	public void rejectIfBlocked(String email) {
		String failures = redis.opsForValue().get(key(email));
		if (failures != null && Long.parseLong(failures) >= failureLimit) {
			throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
					"Too many failed logins. Try again after the login limit expires.");
		}
	}

	@Override
	public void recordFailure(String email) {
		redis.execute(RECORD_FAILURE_SCRIPT, List.of(key(email)), Long.toString(window.toMillis()));
	}

	@Override
	public void clear(String email) {
		redis.delete(key(email));
	}

	private String key(String email) {
		try {
			byte[] digest = MessageDigest.getInstance("SHA-256")
					.digest(email.trim().toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8));
			return KEY_PREFIX + HexFormat.of().formatHex(digest);
		} catch (NoSuchAlgorithmException exception) {
			throw new IllegalStateException("SHA-256 is not available.", exception);
		}
	}
}
