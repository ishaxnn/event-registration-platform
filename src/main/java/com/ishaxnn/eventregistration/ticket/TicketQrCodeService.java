package com.ishaxnn.eventregistration.ticket;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.qrcode.QRCodeWriter;
import org.springframework.stereotype.Service;

@Service
public class TicketQrCodeService {

	public byte[] createPng(String ticketCode) {
		try {
			var matrix = new QRCodeWriter().encode(ticketCode, BarcodeFormat.QR_CODE, 320, 320);
			ByteArrayOutputStream output = new ByteArrayOutputStream();
			MatrixToImageWriter.writeToStream(matrix, "PNG", output);
			return output.toByteArray();
		} catch (WriterException | IOException exception) {
			throw new IllegalStateException("Could not create the ticket QR code.", exception);
		}
	}
}
