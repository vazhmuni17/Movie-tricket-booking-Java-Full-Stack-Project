package com.bus.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import java.text.SimpleDateFormat;
import java.util.Date;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    /** Plain text fallback (kept for compatibility) */
    public void sendBookingEmail(String to, String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("vazhmuni17@gmail.com");
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);
        try {
            mailSender.send(message);
            System.out.println("Email sent successfully to: " + to);
        } catch (Exception e) {
            System.err.println("Failed to send email: " + e.getMessage());
        }
    }

    /**
     * Sends a beautiful HTML e-ticket email with all booking details.
     *
     * @param to          recipient email
     * @param customerName customer's display name
     * @param movieName   movie title
     * @param seats       comma-separated seat list  (e.g. "seat12, seat13")
     * @param showDate    show date string
     * @param showTime    show time string
     * @param paymentMethod payment method used
     * @param total       total amount paid
     * @param bookingId   unique booking reference
     */
    public void sendHtmlETicket(String to,
                                String customerName,
                                String movieName,
                                String seats,
                                String showDate,
                                String showTime,
                                String paymentMethod,
                                String total,
                                String bookingId) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            helper.setFrom("vazhmuni17@gmail.com");
            helper.setTo(to);
            helper.setSubject("🎬 Your E-Ticket – " + movieName + " | PASVKJ CINEMATIC");

            String bookedOn = new SimpleDateFormat("dd MMM yyyy, hh:mm a").format(new Date());

            String html = buildHtmlTicket(customerName, movieName, seats, showDate,
                                          showTime, paymentMethod, total, bookingId, bookedOn);
            helper.setText(html, true); // true = isHtml

            mailSender.send(mimeMessage);
            System.out.println("✅ HTML E-Ticket sent successfully to: " + to);

        } catch (MessagingException e) {
            System.err.println("❌ Failed to send HTML E-Ticket: " + e.getMessage());
            // Fallback to plain text
            sendBookingEmail(to,
                    "Booking Confirmed – " + movieName,
                    "Hi " + customerName + ",\n\nYour booking is confirmed!\n"
                    + "Movie: " + movieName + "\nSeats: " + seats
                    + "\nDate: " + showDate + " at " + showTime
                    + "\nTotal Paid: $" + total
                    + "\n\nBooking ID: " + bookingId
                    + "\n\nThank you!\nPASVKJ CINEMATIC");
        }
    }

    // -----------------------------------------------------------------------
    //  HTML Template
    // -----------------------------------------------------------------------
    private String buildHtmlTicket(String customerName,
                                   String movieName,
                                   String seats,
                                   String showDate,
                                   String showTime,
                                   String paymentMethod,
                                   String total,
                                   String bookingId,
                                   String bookedOn) {
        return "<!DOCTYPE html>"
            + "<html lang='en'><head><meta charset='UTF-8'>"
            + "<meta name='viewport' content='width=device-width,initial-scale=1'>"
            + "<title>E-Ticket – PASVKJ CINEMATIC</title>"
            + "<style>"
            + "  body{margin:0;padding:0;background:#0a0a0f;font-family:'Segoe UI',Arial,sans-serif;}"
            + "  .wrapper{max-width:620px;margin:30px auto;background:#0a0a0f;border-radius:16px;overflow:hidden;"
            + "           border:1px solid rgba(255,255,255,0.08);}"
            + "  /* ── Header ── */"
            + "  .header{background:linear-gradient(135deg,#ff007a 0%,#7c3aed 100%);padding:36px 32px;text-align:center;}"
            + "  .header h1{margin:0;color:#fff;font-size:26px;letter-spacing:3px;text-transform:uppercase;}"
            + "  .header p{margin:6px 0 0;color:rgba(255,255,255,0.75);font-size:13px;letter-spacing:1px;}"
            + "  /* ── Ticket body ── */"
            + "  .ticket{display:flex;}"
            + "  .main-info{flex:1;padding:28px 32px;border-right:2px dashed rgba(255,255,255,0.1);}"
            + "  .label{font-size:10px;color:#999;letter-spacing:2px;text-transform:uppercase;margin-bottom:4px;}"
            + "  .value{font-size:15px;color:#fff;font-weight:600;margin-bottom:20px;}"
            + "  .movie-title{font-size:26px;color:#fff;font-weight:800;margin:0 0 24px;line-height:1.2;}"
            + "  .row{display:flex;gap:40px;flex-wrap:wrap;}"
            + "  .seats-badge{display:inline-block;background:rgba(255,0,122,0.15);color:#ff007a;"
            + "               border:1px solid rgba(255,0,122,0.35);border-radius:6px;"
            + "               padding:4px 10px;font-size:13px;font-weight:700;}"
            + "  .divider{border:none;border-top:1px solid rgba(255,255,255,0.07);margin:20px 0;}"
            + "  .total-row{display:flex;justify-content:space-between;align-items:center;}"
            + "  .total-label{font-size:11px;color:#999;letter-spacing:1px;text-transform:uppercase;}"
            + "  .total-amount{font-size:22px;color:#7c3aed;font-weight:800;}"
            + "  /* ── QR side ── */"
            + "  .qr-side{width:180px;background:rgba(255,255,255,0.02);display:flex;flex-direction:column;"
            + "            align-items:center;justify-content:center;padding:24px 16px;}"
            + "  .qr-box{background:#fff;padding:10px;border-radius:10px;width:120px;height:120px;"
            + "           display:flex;align-items:center;justify-content:center;}"
            + "  .qr-box img{width:100%;height:100%;}"
            + "  .scan-text{margin-top:10px;font-size:9px;color:#888;letter-spacing:2px;text-transform:uppercase;}"
            + "  /* ── Booking ID strip ── */"
            + "  .booking-id{background:rgba(255,255,255,0.04);padding:16px 32px;border-top:2px dashed rgba(255,255,255,0.08);"
            + "               font-size:11px;color:#666;letter-spacing:1px;display:flex;justify-content:space-between;}"
            + "  /* ── Footer ── */"
            + "  .footer{background:#0d0d15;padding:24px 32px;text-align:center;}"
            + "  .footer p{margin:4px 0;font-size:12px;color:#555;}"
            + "  .footer a{color:#7c3aed;text-decoration:none;}"
            + "</style></head><body>"
            + "<div class='wrapper'>"
            // Header
            + "  <div class='header'>"
            + "    <h1>🎬 PASVKJ CINEMATIC</h1>"
            + "    <p>Your Official E-Ticket – Keep this email as your entry pass</p>"
            + "  </div>"
            // Greeting
            + "  <div style='padding:20px 32px 0;'>"
            + "    <p style='color:#ccc;font-size:14px;margin:0;'>Hi <strong style='color:#fff;'>" + customerName + "</strong>, your booking is confirmed! 🎉</p>"
            + "  </div>"
            // Ticket split
            + "  <div class='ticket'>"
            // Left side – info
            + "    <div class='main-info'>"
            + "      <div class='label'>Movie</div>"
            + "      <div class='movie-title'>" + escapeHtml(movieName) + "</div>"
            + "      <div class='row'>"
            + "        <div>"
            + "          <div class='label'>Date</div>"
            + "          <div class='value'>" + escapeHtml(showDate) + "</div>"
            + "        </div>"
            + "        <div>"
            + "          <div class='label'>Time</div>"
            + "          <div class='value'>" + escapeHtml(showTime) + "</div>"
            + "        </div>"
            + "      </div>"
            + "      <div class='label'>Seats</div>"
            + "      <div style='margin-bottom:20px;'>"
            +          buildSeatBadges(seats)
            + "      </div>"
            + "      <div class='label'>Payment Method</div>"
            + "      <div class='value'>" + escapeHtml(paymentMethod) + "</div>"
            + "      <hr class='divider'/>"
            + "      <div class='total-row'>"
            + "        <div>"
            + "          <div class='total-label'>Total Paid</div>"
            + "        </div>"
            + "        <div class='total-amount'>$" + escapeHtml(total) + "</div>"
            + "      </div>"
            + "    </div>"
            // Right side – QR placeholder
            + "    <div class='qr-side'>"
            + "      <div class='qr-box'>"
            + "        <img src='https://api.qrserver.com/v1/create-qr-code/?size=120x120&data="
            +            urlEncode("PASVKJ|" + bookingId + "|" + movieName + "|" + seats)
            + "' alt='QR Code'/>"
            + "      </div>"
            + "      <div class='scan-text'>Scan to Enter</div>"
            + "    </div>"
            + "  </div>"
            // Booking ID strip
            + "  <div class='booking-id'>"
            + "    <span>Booking ID: <strong style='color:#fff;'>" + escapeHtml(bookingId) + "</strong></span>"
            + "    <span>Booked on: " + escapeHtml(bookedOn) + "</span>"
            + "  </div>"
            // Footer
            + "  <div class='footer'>"
            + "    <p>🎟️ Present this email or QR code at the venue entrance.</p>"
            + "    <p>Support: <a href='mailto:support@vazhmunigold.com'>support@vazhmunigold.com</a></p>"
            + "    <p style='margin-top:12px;color:#333;'>© 2026 PASVKJ CINEMATIC. All rights reserved.</p>"
            + "  </div>"
            + "</div>"
            + "</body></html>";
    }

    /** Wraps each seat in a coloured badge span. */
    private String buildSeatBadges(String seats) {
        if (seats == null || seats.isBlank()) return "<span class='seats-badge'>N/A</span>";
        StringBuilder sb = new StringBuilder();
        for (String s : seats.split(",")) {
            sb.append("<span class='seats-badge' style='margin-right:6px;margin-bottom:6px;display:inline-block;'>")
              .append(escapeHtml(s.trim()))
              .append("</span>");
        }
        return sb.toString();
    }

    private String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private String urlEncode(String s) {
        try {
            return java.net.URLEncoder.encode(s, "UTF-8");
        } catch (Exception e) {
            return s;
        }
    }
}
