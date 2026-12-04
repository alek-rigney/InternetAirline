package com.internetairline.servlet;

import com.internetairline.dao.CustomerDAO;
import com.internetairline.dao.FlightDAO;
import com.internetairline.model.Customer;
import com.internetairline.model.Flight;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet(urlPatterns = { "/quantity", "/quantity.html" })
public class QuantityServlet extends HttpServlet {
    private final FlightDAO flightDAO = new FlightDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // get departure id, return id, and roundtrip bool from request, and set
        // variables to display
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("selectedDepartureFlightId") == null) {
            response.sendRedirect(request.getContextPath() + "/departure");
            return;
        }

        int dFlightId = (Integer) session.getAttribute("selectedDepartureFlightId");
        Flight departureFlight = flightDAO.getById(dFlightId);

        Integer rFlightId = (Integer) session.getAttribute("selectedReturnFlightId");
        Flight returnFlight = null;
        boolean isRoundTrip = Boolean.TRUE.equals(session.getAttribute("isRoundTrip"));
        if (isRoundTrip && rFlightId != null) {
            returnFlight = flightDAO.getById(rFlightId);
        }

        request.setAttribute("departureFlight", departureFlight);
        request.setAttribute("returnFlight", returnFlight);
        request.setAttribute("isRoundTrip", isRoundTrip);

        // calculate unit price
        double unitPrice = flightDAO.calculatePrice(departureFlight, returnFlight, 1, isRoundTrip);
        request.setAttribute("unitPrice", unitPrice);

        request.getRequestDispatcher("/quantity.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // send num tickets and price to next page, check for login
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("selectedDepartureFlightId") == null) {
            response.sendRedirect(request.getContextPath() + "/departure");
            return;
        }

        String quantityStr = request.getParameter("tickets");
        if (quantityStr == null || quantityStr.trim().isEmpty()) {
            quantityStr = request.getParameter("quantity");
        }

        int quantity = 1;
        try {
            if (quantityStr != null) {
                // make sure num between 1-10, if error, set quantity 1
                quantity = Integer.parseInt(quantityStr.trim());
                if (quantity < 1)
                    quantity = 1;
                if (quantity > 10)
                    quantity = 10;
            }
        } catch (NumberFormatException e) {
            quantity = 1;
        }

        int dFlightId = (Integer) session.getAttribute("selectedDepartureFlightId");
        Flight departureFlight = flightDAO.getById(dFlightId);

        Integer rFlightId = (Integer) session.getAttribute("selectedReturnFlightId");
        Flight returnFlight = null;
        boolean isRoundTrip = Boolean.TRUE.equals(session.getAttribute("isRoundTrip"));
        if (isRoundTrip && rFlightId != null) {
            returnFlight = flightDAO.getById(rFlightId);
        }

        double totalPrice = flightDAO.calculatePrice(departureFlight, returnFlight, quantity, isRoundTrip);

        session.setAttribute("ticketQuantity", quantity);
        session.setAttribute("totalPrice", totalPrice);

        // Check if user is already logged in (via session or cookie)
        Object customerId = session.getAttribute("customerId");
        if (customerId == null && request.getCookies() != null) {
            for (Cookie c : request.getCookies()) {
                if ("airline_cid".equals(c.getName())) {
                    try {
                        int cid = Integer.parseInt(c.getValue());
                        Customer cObj = new CustomerDAO().getById(cid);
                        if (cObj != null) {
                            customerId = cid;
                            session.setAttribute("customerId", cid);
                            session.setAttribute("customer", cObj);
                            session.setAttribute("sessionUser", cObj.getName());
                        }
                    } catch (Exception ignored) {
                    }
                }
            }
        }

        if (customerId != null) {
            response.sendRedirect(request.getContextPath() + "/billing");
        } else {
            // Direct to Page 5: Login Page
            response.sendRedirect(request.getContextPath() + "/login");
        }
    }
}
