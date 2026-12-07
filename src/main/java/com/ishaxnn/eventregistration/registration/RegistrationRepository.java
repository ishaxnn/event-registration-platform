package com.ishaxnn.eventregistration.registration;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RegistrationRepository extends JpaRepository<RegistrationEntity, Long> {
	boolean existsByEvent_IdAndUser_Id(Long eventId, Long userId);

	@Query("select registration.event.id from RegistrationEntity registration where registration.id = :id")
	Optional<Long> findEventIdById(@Param("id") Long id);

	@EntityGraph(attributePaths = "event")
	List<RegistrationEntity> findByUser_IdOrderByCreatedAtDesc(Long userId);

	List<RegistrationEntity> findByEvent_IdAndStatusOrderByCreatedAtAscIdAsc(
			Long eventId, RegistrationStatus status);

	Optional<RegistrationEntity> findFirstByEvent_IdAndStatusOrderByCreatedAtAscIdAsc(
			Long eventId, RegistrationStatus status);

	long countByStatus(RegistrationStatus status);
	long countByEvent_IdAndStatus(Long eventId, RegistrationStatus status);
}
