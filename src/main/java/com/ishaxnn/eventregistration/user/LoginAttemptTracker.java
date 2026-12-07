package com.ishaxnn.eventregistration.user;

public interface LoginAttemptTracker {
	void rejectIfBlocked(String email);
	void recordFailure(String email);
	void clear(String email);
}
