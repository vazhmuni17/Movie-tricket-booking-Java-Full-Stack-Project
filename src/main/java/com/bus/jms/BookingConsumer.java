package com.bus.jms;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

import com.bus.service.EmailService;

@Component
public class BookingConsumer {

    @Autowired
    private EmailService emailService;

    @JmsListener(destination = "booking.queue")
    public void consumeMessage(String message) {
        System.out.println("📬 Processing booking JMS message: " + message);
        try {
            // ── New full e-ticket payload ──────────────────────────────────────
            if (message.contains("EMAIL:") && message.contains("NAME:") && message.contains("MOVIE:")) {

                String email       = extract(message, "EMAIL:", " | NAME:");
                String name        = extract(message, "NAME:",  " | MOVIE:");
                String movie       = extract(message, "MOVIE:", " | SEATS:");
                String seats       = extract(message, "SEATS:", " | DATE:");
                String date        = extract(message, "DATE:",  " | TIME:");
                String time        = extract(message, "TIME:",  " | PAY:");
                String pay         = extract(message, "PAY:",   " | TOTAL:");
                String total       = extract(message, "TOTAL:", " | BID:");
                String bookingId   = extractLast(message, "BID:");

                System.out.println("🎟️ Sending HTML e-ticket to: " + email + " [" + movie + "]");
                emailService.sendHtmlETicket(email, name, movie, seats, date, time, pay, total, bookingId);

            // ── Legacy plain-text payload  (EMAIL: | SUB: | MSG:) ─────────────
            } else if (message.contains("EMAIL:") && message.contains("SUB:") && message.contains("MSG:")) {

                String email   = extract(message, "EMAIL:", " | SUB:");
                String subject = extract(message, "SUB:",   " | MSG:");
                String content = extractLast(message, "MSG:");
                emailService.sendBookingEmail(email, subject, content);

            } else {
                System.err.println("⚠️ Unknown JMS payload format: " + message);
            }

        } catch (Exception e) {
            System.err.println("❌ JMS Consumer Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    /** Extract text between 'key' and 'nextKey'. Trims whitespace. */
    private String extract(String msg, String key, String nextKey) {
        try {
            int start = msg.indexOf(key) + key.length();
            int end   = msg.indexOf(nextKey, start);
            return (end > start) ? msg.substring(start, end).trim() : "";
        } catch (Exception e) {
            return "";
        }
    }

    /** Extract everything after the last key. */
    private String extractLast(String msg, String key) {
        try {
            int start = msg.indexOf(key) + key.length();
            return msg.substring(start).trim();
        } catch (Exception e) {
            return "";
        }
    }
}
