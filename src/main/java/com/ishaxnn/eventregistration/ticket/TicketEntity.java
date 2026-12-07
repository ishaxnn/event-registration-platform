package com.ishaxnn.eventregistration.ticket;

import java.time.Instant;
import java.util.UUID;

import com.ishaxnn.eventregistration.registration.RegistrationEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "tickets")
public class TicketEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true, length = 32)
	private String code;

	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "registration_id", nullable = false, unique = true)
	private RegistrationEntity registration;

	@Column(nullable = false)
	private Instant createdAt;

	protected TicketEntity() {
	}

	public TicketEntity(RegistrationEntity registration) {
		this.code = UUID.randomUUID().toString().replace("-", "");
		this.registration = registration;
		this.createdAt = Instant.now();
	}

	public Long getId() {
		return id;
	}

	public String getCode() {
		return code;
	}

	public RegistrationEntity getRegistration() {
		return registration;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}
}
