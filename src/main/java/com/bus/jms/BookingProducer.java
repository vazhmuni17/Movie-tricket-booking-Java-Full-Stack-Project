package com.bus.jms;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Service;

import javax.jms.Queue;

@Service
public class BookingProducer {

    @Autowired
    private JmsTemplate jmsTemplate;

    @Autowired
    private Queue bookingQueue;

    /**
     * Sends full e-ticket booking info via JMS.
     *
     * @param email         recipient email
     * @param customerName  customer display name
     * @param movieName     movie title
     * @param seats         comma-separated seat list  e.g. "seat12,seat13"
     * @param showDate      show date string
     * @param showTime      show time string
     * @param paymentMethod payment method used
     * @param total         total amount as string
     * @param bookingId     unique booking reference (e.g. hId)
     */
    public void sendBookingInfo(String email,
                                String customerName,
                                String movieName,
                                String seats,
                                String showDate,
                                String showTime,
                                String paymentMethod,
                                String total,
                                String bookingId) {
        String payload = "EMAIL:" + email
                + " | NAME:" + customerName
                + " | MOVIE:" + movieName
                + " | SEATS:" + seats
                + " | DATE:" + showDate
                + " | TIME:" + showTime
                + " | PAY:" + paymentMethod
                + " | TOTAL:" + total
                + " | BID:" + bookingId;
        System.out.println("📨 Producing JMS e-ticket message: " + payload);
        jmsTemplate.convertAndSend(bookingQueue, payload);
    }

    /** Legacy overload – kept so nothing else breaks */
    public void sendBookingInfo(String email, String subject, String message) {
        String payload = "EMAIL:" + email + " | SUB:" + subject + " | MSG:" + message;
        System.out.println("Producing JMS message (legacy): " + payload);
        jmsTemplate.convertAndSend(bookingQueue, payload);
    }
}
