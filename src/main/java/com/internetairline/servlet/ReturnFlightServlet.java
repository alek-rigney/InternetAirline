package com.internetairline.servlet;

import com.internetairline.dao.FlightDAO;

import com.internetairline.model.Flight;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

@WebServlet(urlPatterns = { "/return", "/return.html" })
public class ReturnFlightServlet extends HttpServlet {
    private final FlightDAO flightDAO = new FlightDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("selectedDepartureFlightId") == null) {
            response.sendRedirect(request.getContextPath() + "/departure");
            return;
        }

        int dFlightId = (Integer) session.getAttribute("selectedDepartureFlightId");
        Flight departureFlight = flightDAO.getById(dFlightId);
        String returnDate = (String) session.getAttribute("returnDate");

        List<Flight> returnFlights = Collections.emptyList();
        if (returnDate != null && !returnDate.trim().isEmpty()) {
            returnFlights = flightDAO.searchReturnFlights(dFlightId, returnDate);
        }

        request.setAttribute("departureFlight", departureFlight);
        request.setAttribute("returnFlights", returnFlights);
        request.setAttribute("returnDate", returnDate);

        request.getRequestDispatcher("/return.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String returnChoice = request.getParameter("returnChoice");
        HttpSession session = request.getSession();

        if (returnChoice == null || returnChoice.trim().isEmpty() || "none".equalsIgnoreCase(returnChoice)) {
            session.removeAttribute("selectedReturnFlightId");
            session.setAttribute("isRoundTrip", false);
        } else {
            try {
                int rFlightId = Integer.parseInt(returnChoice);
                session.setAttribute("selectedReturnFlightId", rFlightId);
                session.setAttribute("isRoundTrip", true);
            } catch (NumberFormatException e) {
                session.removeAttribute("selectedReturnFlightId");
                session.setAttribute("isRoundTrip", false);
            }
        }

        // Redirect to Page 4: Select Ticket Quantity
        response.sendRedirect(request.getContextPath() + "/quantity");
    }
}
