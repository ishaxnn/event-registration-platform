package com.ishaxnn.eventregistration.event;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EventRepository extends JpaRepository<EventEntity, Long> {

	List<EventEntity> findAllByOrderByStartsAtAsc();

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select event from EventEntity event where event.id = :id")
	Optional<EventEntity> findByIdForUpdate(@Param("id") Long id);

	@Query("select coalesce(sum(event.capacity), 0) from EventEntity event")
	long sumCapacity();
}
