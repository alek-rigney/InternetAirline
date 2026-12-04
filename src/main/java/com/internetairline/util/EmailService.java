package com.internetairline.util;

import com.internetairline.model.Customer;
import com.internetairline.model.Reservation;

import java.util.logging.Logger;

public class EmailService {
    /*
     * simulates formatted email to send with all information, log ticket to console
     * with all info
     */
    private static final Logger LOGGER = Logger.getLogger(EmailService.class.getName());

    public static boolean sendConfirmationEmail(Customer customer, Reservation reservation) {
        if (customer == null || reservation == null) {
            return false;
        }

        String recipient = customer.getEmail();
        String subject = "Your E-Ticket Confirmation - The Internet Airline (Order #" + reservation.getOrdernum() + ")";

        StringBuilder body = new StringBuilder();
        body.append("Dear ").append(customer.getName()).append(",\n\n");
        body.append("Thank you for purchasing your tickets with The Internet Airline!\n\n");
        body.append("Order Number: ").append(reservation.getOrdernum()).append("\n");
        body.append("Order Date: ").append(reservation.getOrderDate() != null ? reservation.getOrderDate() : "Today")
                .append("\n");
        body.append("Number of Tickets: ").append(reservation.getQuantity()).append("\n");
        body.append("Total Charged: ").append(reservation.getFormattedTotalPrice()).append("\n");
        body.append("Payment Method: ").append(reservation.getMaskedCardNumber()).append("\n\n");

        if (reservation.getDepartureFlight() != null) {
            body.append("--- DEPARTURE FLIGHT ---\n");
            body.append("Flight Number: #").append(reservation.getDepartureFlight().getFnumber()).append("\n");
            body.append("Route: ").append(reservation.getDepartureFlight().getOrigCity().getDisplayName())
                    .append(" -> ").append(reservation.getDepartureFlight().getDestCity().getDisplayName())
                    .append("\n");
            body.append("Date: ").append(reservation.getDepartureFlight().getFdate()).append("\n");
            body.append("Time: ").append(reservation.getDepartureFlight().getFtime()).append("\n");
            body.append("Class: ").append(reservation.getDepartureFlight().getClassName()).append("\n\n");
        }

        if (reservation.isRoundTrip() && reservation.getReturnFlight() != null) {
            body.append("--- RETURN FLIGHT (40% Discount Applied) ---\n");
            body.append("Flight Number: #").append(reservation.getReturnFlight().getFnumber()).append("\n");
            body.append("Route: ").append(reservation.getReturnFlight().getOrigCity().getDisplayName())
                    .append(" -> ").append(reservation.getReturnFlight().getDestCity().getDisplayName()).append("\n");
            body.append("Date: ").append(reservation.getReturnFlight().getFdate()).append("\n");
            body.append("Time: ").append(reservation.getReturnFlight().getFtime()).append("\n");
            body.append("Class: ").append(reservation.getReturnFlight().getClassName()).append("\n\n");
        }

        body.append("--- SHIPPING INFORMATION ---\n");
        body.append("E-Ticket sent to: ").append(recipient).append("\n");
        body.append("Paper Ticket hard copy mailed to: ").append(customer.getAddress()).append("\n\n");
        body.append("Have a safe flight with The Internet Airline!");

        LOGGER.info("\n========== [DISPATCHING CONFIRMATION EMAIL VIA SMTP] ==========\n" +
                "To: " + recipient + "\n" +
                "Subject: " + subject + "\n" +
                body.toString() + "\n" +
                "===============================================================");

        return true;
    }
}
