package com.internetairline.servlet;

import com.internetairline.dao.FlightDAO;

import com.internetairline.model.City;
import com.internetairline.model.Flight;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

@WebServlet(urlPatterns = { "/departure", "/departure.html" })
public class DepartureServlet extends HttpServlet {
    private final FlightDAO flightDAO = new FlightDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("originCityId") == null
                || session.getAttribute("destinationCityId") == null) {
            response.sendRedirect(request.getContextPath() + "/index.html");
            return;
        }

        // load browser info into local vars
        int originId = (Integer) session.getAttribute("originCityId");
        int destId = (Integer) session.getAttribute("destinationCityId");
        String departureDate = (String) session.getAttribute("departureDate");

        // perform search
        List<Flight> departures = flightDAO.searchDepartureFlights(originId, destId, departureDate);
        City origCity = flightDAO.getCityById(originId);
        City destCity = flightDAO.getCityById(destId);

        // set attributes for departure table
        request.setAttribute("departures", departures);
        request.setAttribute("origCity", origCity);
        request.setAttribute("destCity", destCity);
        request.setAttribute("departureDate", departureDate);

        request.getRequestDispatcher("/departure.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // confirm selection, check for errors, set attributes, and redirect
        String choice = request.getParameter("choice");
        if (choice == null || choice.trim().isEmpty()) {
            request.setAttribute("errorMessage", "Please select a departure flight to proceed.");
            doGet(request, response);
            return;
        }

        try {
            int departureFlightId = Integer.parseInt(choice);
            Flight selectedFlight = flightDAO.getById(departureFlightId);
            if (selectedFlight == null) {
                request.setAttribute("errorMessage", "Selected flight was not found.");
                doGet(request, response);
                return;
            }

            HttpSession session = request.getSession();
            session.setAttribute("selectedDepartureFlightId", departureFlightId);

            // Redirect to Select Return Flight
            response.sendRedirect(request.getContextPath() + "/return");

        } catch (NumberFormatException e) {
            request.setAttribute("errorMessage", "Invalid flight selection.");
            doGet(request, response);
        }
    }
}
