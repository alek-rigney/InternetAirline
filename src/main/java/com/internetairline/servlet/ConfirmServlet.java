package com.internetairline.servlet;

import com.internetairline.dao.CustomerDAO;
import com.internetairline.dao.FlightDAO;

import com.internetairline.model.Customer;
import com.internetairline.model.Flight;
import com.internetairline.model.Reservation;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet(urlPatterns = { "/confirm", "/confirm.html" })
public class ConfirmServlet extends HttpServlet {
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final FlightDAO flightDAO = new FlightDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("customerId") == null ||
                session.getAttribute("selectedDepartureFlightId") == null ||
                session.getAttribute("ticketQuantity") == null ||
                session.getAttribute("cardNum") == null) {
            // if any data is missing, redirect to home page
            response.sendRedirect(request.getContextPath() + "/index.html");
            return;
        }

        // load all necessary data into local variables
        int cid = (Integer) session.getAttribute("customerId");
        int dFlightId = (Integer) session.getAttribute("selectedDepartureFlightId");
        Integer rFlightId = (Integer) session.getAttribute("selectedReturnFlightId");
        boolean isRoundTrip = Boolean.TRUE.equals(session.getAttribute("isRoundTrip"));
        int quantity = (Integer) session.getAttribute("ticketQuantity");
        String cardNum = (String) session.getAttribute("cardNum");
        int cardMonth = (Integer) session.getAttribute("cardMonth");
        int cardYear = (Integer) session.getAttribute("cardYear");

        // find the customer and flights with DAO loading sql table into objects
        // SELECT cname, email, address FROM Customer WHERE cid = <cid>
        Customer customer = customerDAO.getById(cid);

        // SELECT fnumber, fdate, ftime, class, price FROM Flight WHERE fid = <dFlight>
        Flight departureFlight = flightDAO.getById(dFlightId);

        // SELECT fnumber, fdate, ftime, class, price FROM Flight WHERE fid = <rFlight>
        Flight returnFlight = null;
        if (isRoundTrip && rFlightId != null && rFlightId > 0) {
            returnFlight = flightDAO.getById(rFlightId);
        }

        double totalPrice = flightDAO.calculatePrice(departureFlight, returnFlight, quantity, isRoundTrip);
        session.setAttribute("totalPrice", totalPrice);

        Reservation preview = new Reservation(
                0,
                cid,
                dFlightId,
                rFlightId,
                quantity,
                cardNum,
                cardMonth,
                cardYear,
                null);

        // finally, set all attributes of object for populating page
        preview.setDepartureFlight(departureFlight);
        preview.setReturnFlight(returnFlight);
        preview.setCustomer(customer);
        preview.setTotalPrice(totalPrice);

        request.setAttribute("reservation", preview);
        request.setAttribute("customer", customer);
        request.setAttribute("departureFlight", departureFlight);
        request.setAttribute("returnFlight", returnFlight);
        request.setAttribute("isRoundTrip", isRoundTrip);
        request.setAttribute("quantity", quantity);
        request.setAttribute("totalPrice", totalPrice);

        request.getRequestDispatcher("/confirm.jsp").forward(request, response);
    }
}
