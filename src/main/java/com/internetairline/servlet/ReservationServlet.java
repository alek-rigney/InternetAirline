package com.internetairline.servlet;

import com.internetairline.dao.FlightDAO;
import com.internetairline.dao.ReservationDAO;

import com.internetairline.model.Customer;
import com.internetairline.model.Flight;
import com.internetairline.model.Reservation;

import com.internetairline.util.EmailService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet(urlPatterns = { "/reserve", "/submit.html" })
public class ReservationServlet extends HttpServlet {
    private final ReservationDAO reservationDAO = new ReservationDAO();
    private final FlightDAO flightDAO = new FlightDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Direct access to /submit.html without POST
        Reservation confirmedReservation = (Reservation) request.getAttribute("confirmedReservation");
        if (confirmedReservation != null) {
            request.getRequestDispatcher("/submit.jsp").forward(request, response);
        } else {
            response.sendRedirect(request.getContextPath() + "/index.html");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("customerId") == null ||
                session.getAttribute("selectedDepartureFlightId") == null ||
                session.getAttribute("ticketQuantity") == null ||
                session.getAttribute("cardNum") == null) {
            // if anything went unentered, go back home
            response.sendRedirect(request.getContextPath() + "/index.html");
            return;
        }

        int cid = (Integer) session.getAttribute("customerId");
        int dFlightId = (Integer) session.getAttribute("selectedDepartureFlightId");
        Integer rFlightId = (Integer) session.getAttribute("selectedReturnFlightId");
        boolean isRoundTrip = Boolean.TRUE.equals(session.getAttribute("isRoundTrip"));
        int quantity = (Integer) session.getAttribute("ticketQuantity");
        String cardNum = (String) session.getAttribute("cardNum");
        int cardMonth = (Integer) session.getAttribute("cardMonth");
        int cardYear = (Integer) session.getAttribute("cardYear");

        Flight departureFlight = flightDAO.getById(dFlightId);
        Flight returnFlight = (isRoundTrip && rFlightId != null && rFlightId > 0) ? flightDAO.getById(rFlightId) : null;
        double totalPrice = flightDAO.calculatePrice(departureFlight, returnFlight, quantity, isRoundTrip);

        Reservation reservation = new Reservation(
                0,
                cid,
                dFlightId,
                returnFlight != null ? returnFlight.getFid() : null,
                quantity,
                cardNum,
                cardMonth,
                cardYear,
                null);
        reservation.setDepartureFlight(departureFlight);
        reservation.setReturnFlight(returnFlight);
        reservation.setTotalPrice(totalPrice);

        // Execute Transaction, submit reservation with all info from session
        ReservationDAO.ReservationResult result = reservationDAO.submitReservation(reservation);

        if (!result.isSuccess()) {
            request.setAttribute("isSuccess", false);
            request.setAttribute("errorMessage", result.getErrorMessage());
            request.getRequestDispatcher("/submit.jsp").forward(request, response);
            return;
        }

        // Transaction successful
        Customer customer = result.getCustomer();
        reservation.setOrdernum(result.getOrdernum());
        reservation.setCustomer(customer);

        // Send confirmation email
        boolean emailSent = EmailService.sendConfirmationEmail(customer, reservation);

        // Clear booking cart from session
        session.removeAttribute("originCityId");
        session.removeAttribute("destinationCityId");
        session.removeAttribute("departureDate");
        session.removeAttribute("returnDate");
        session.removeAttribute("selectedDepartureFlightId");
        session.removeAttribute("selectedReturnFlightId");
        session.removeAttribute("isRoundTrip");
        session.removeAttribute("ticketQuantity");
        session.removeAttribute("totalPrice");
        session.removeAttribute("cardNum");
        session.removeAttribute("cardMonth");
        session.removeAttribute("cardYear");

        request.setAttribute("isSuccess", true);
        request.setAttribute("reservation", reservation);
        request.setAttribute("customer", customer);
        request.setAttribute("orderNumber", result.getOrdernum());
        request.setAttribute("emailSent", emailSent);

        request.getRequestDispatcher("/submit.jsp").forward(request, response);
    }
}
