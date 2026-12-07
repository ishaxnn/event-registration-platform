package com.ishaxnn.eventregistration.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "app.mail.enabled", havingValue = "false", matchIfMissing = true)
public class LoggingTicketNotificationService implements TicketNotificationService {

	private static final Logger logger = LoggerFactory.getLogger(LoggingTicketNotificationService.class);

	@Override
	public void sendTicket(TicketIssuedNotification notification) {
		logger.info("Email is disabled. Configure MAIL_ENABLED and SMTP settings to send ticket notifications.");
	}
}
