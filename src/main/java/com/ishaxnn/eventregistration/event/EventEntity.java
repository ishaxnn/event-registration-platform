package com.ishaxnn.eventregistration.event;

import java.time.OffsetDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "events")
public class EventEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 120)
	private String title;

	@Column(length = 1000)
	private String description;

	@Column(nullable = false, length = 200)
	private String location;

	@Column(nullable = false)
	private OffsetDateTime startsAt;

	@Column(nullable = false)
	private int capacity;

	@Column(nullable = false)
	private int registeredCount;

	protected EventEntity() {
	}

	public EventEntity(String title, String description, String location, OffsetDateTime startsAt, int capacity) {
		this.title = title;
		this.description = description;
		this.location = location;
		this.startsAt = startsAt;
		this.capacity = capacity;
		this.registeredCount = 0;
	}

	public Long getId() {
		return id;
	}

	public String getTitle() {
		return title;
	}

	public String getDescription() {
		return description;
	}

	public String getLocation() {
		return location;
	}

	public OffsetDateTime getStartsAt() {
		return startsAt;
	}

	public int getCapacity() {
		return capacity;
	}

	public int getRegisteredCount() {
		return registeredCount;
	}

	public void reserveSeat() {
		if (registeredCount >= capacity) {
			throw new IllegalStateException("Event capacity has been reached.");
		}
		registeredCount++;
	}

	public void releaseSeat() {
		if (registeredCount > 0) {
			registeredCount--;
		}
	}
}
