package com.ishaxnn.eventregistration.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class TicketNotificationListener {

	private static final Logger logger = LoggerFactory.getLogger(TicketNotificationListener.class);
	private final TicketNotificationService notificationService;

	public TicketNotificationListener(TicketNotificationService notificationService) {
		this.notificationService = notificationService;
	}

	@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
	public void onTicketIssued(TicketIssuedNotification notification) {
		try {
			notificationService.sendTicket(notification);
		} catch (RuntimeException exception) {
			logger.error("Ticket email could not be sent for a confirmed registration.", exception);
		}
	}
}
