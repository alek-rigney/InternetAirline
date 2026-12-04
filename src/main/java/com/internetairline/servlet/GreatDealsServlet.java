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
import java.util.List;

@WebServlet(urlPatterns = { "/great-deals", "/great_deals.html" })
public class GreatDealsServlet extends HttpServlet {
    private final FlightDAO flightDAO = new FlightDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Flight> deals = flightDAO.getGreatDeals();
        request.setAttribute("deals", deals);
        request.getRequestDispatcher("/great_deals.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String dealFidStr = request.getParameter("dealFid");
        if (dealFidStr == null || dealFidStr.trim().isEmpty()) {
            doGet(request, response);
            return;
        }

        try {
            int dealFid = Integer.parseInt(dealFidStr.trim());
            Flight flight = flightDAO.getById(dealFid);
            if (flight == null) {
                request.setAttribute("errorMessage", "Selected deal was not found.");
                doGet(request, response);
                return;
            }

            HttpSession session = request.getSession();
            session.setAttribute("selectedDepartureFlightId", dealFid);
            session.setAttribute("originCityId", flight.getOrig());
            session.setAttribute("destinationCityId", flight.getDest());
            session.setAttribute("departureDate", flight.getFdate());

            // redirect if user clicks a flight
            response.sendRedirect(request.getContextPath() + "/return");

        } catch (NumberFormatException e) {
            doGet(request, response);
        }
    }
}
