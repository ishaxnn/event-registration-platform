package com.ishaxnn.eventregistration.registration;

import java.time.Instant;

import com.ishaxnn.eventregistration.event.EventEntity;
import com.ishaxnn.eventregistration.user.UserEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "registrations", uniqueConstraints = @UniqueConstraint(
		name = "uk_registration_event_user", columnNames = {"event_id", "user_id"}))
public class RegistrationEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "event_id", nullable = false)
	private EventEntity event;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false)
	private UserEntity user;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private RegistrationStatus status;

	@Column(nullable = false)
	private Instant createdAt;

	protected RegistrationEntity() {
	}

	public RegistrationEntity(EventEntity event, UserEntity user, RegistrationStatus status) {
		this.event = event;
		this.user = user;
		this.status = status;
		this.createdAt = Instant.now();
	}

	public Long getId() {
		return id;
	}

	public EventEntity getEvent() {
		return event;
	}

	public UserEntity getUser() {
		return user;
	}

	public RegistrationStatus getStatus() {
		return status;
	}

	public void setStatus(RegistrationStatus status) {
		this.status = status;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}
}
