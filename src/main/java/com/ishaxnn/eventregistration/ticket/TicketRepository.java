package com.ishaxnn.eventregistration.ticket;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketRepository extends JpaRepository<TicketEntity, Long> {
	Optional<TicketEntity> findByCode(String code);
	Optional<TicketEntity> findByRegistration_Id(Long registrationId);
}
