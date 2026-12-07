package com.ishaxnn.eventregistration.event;

import java.time.OffsetDateTime;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateEventRequest(
		@NotBlank @Size(max = 120) String title,
		@Size(max = 1000) String description,
		@NotBlank @Size(max = 200) String location,
		@NotNull @Future OffsetDateTime startsAt,
		@NotNull @Min(1) Integer capacity) {
}
