package com.ishaxnn.eventregistration.notification;

import java.nio.charset.StandardCharsets;

import com.ishaxnn.eventregistration.ticket.TicketQrCodeService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "app.mail.enabled", havingValue = "true")
public class SmtpTicketNotificationService implements TicketNotificationService {

	private final JavaMailSender mailSender;
	private final TicketQrCodeService qrCodeService;
	private final String fromAddress;

	public SmtpTicketNotificationService(
			JavaMailSender mailSender,
			TicketQrCodeService qrCodeService,
			@Value("${app.mail.from}") String fromAddress) {
		this.mailSender = mailSender;
		this.qrCodeService = qrCodeService;
		this.fromAddress = fromAddress;
	}

	@Override
	public void sendTicket(TicketIssuedNotification notification) {
		try {
			MimeMessage message = mailSender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(message, true, StandardCharsets.UTF_8.name());
			helper.setFrom(fromAddress);
			helper.setTo(notification.attendeeEmail());
			helper.setSubject("Your ticket for " + notification.eventTitle());
			String html = "<p>Hello " + escape(notification.attendeeName()) + ",</p>"
					+ "<p>Your registration for <strong>" + escape(notification.eventTitle()) + "</strong> is confirmed.</p>"
					+ "<p>When: " + escape(notification.startsAt().toString()) + "<br>Where: "
					+ escape(notification.location()) + "</p>"
					+ "<p>Your ticket code: <code>" + notification.ticketCode() + "</code></p>"
					+ "<img src=\"cid:ticketQr\" alt=\"Ticket QR code\" width=\"320\" height=\"320\">";
			helper.setText(html, true);
			helper.addInline("ticketQr", new ByteArrayResource(qrCodeService.createPng(notification.ticketCode())), "image/png");
			mailSender.send(message);
		} catch (MessagingException exception) {
			throw new IllegalStateException("Could not prepare ticket email.", exception);
		}
	}

	private String escape(String value) {
		return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
				.replace("\"", "&quot;").replace("'", "&#39;");
	}
}
