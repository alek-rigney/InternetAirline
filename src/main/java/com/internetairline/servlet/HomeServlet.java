package com.internetairline.servlet;

import com.internetairline.dao.CustomerDAO;
import com.internetairline.dao.FlightDAO;

import com.internetairline.model.City;
import com.internetairline.model.Customer;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

@WebServlet(urlPatterns = { "/index.html", "" })
public class HomeServlet extends HttpServlet {
    private static final int DATE_RANGE_DAYS = 365;
    private final FlightDAO flightDAO = new FlightDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // reset if user clicks home button on top
        String reset = request.getParameter("reset");
        HttpSession session = request.getSession(false);
        if ("true".equalsIgnoreCase(reset) && session != null) {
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
        }
        showHomePage(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // populate information for searching flights
        String origin = request.getParameter("origin");
        String destination = request.getParameter("destination");
        String departureDate = request.getParameter("departureDate");
        String returnDate = request.getParameter("returnDate");

        if (isBlank(origin) || isBlank(destination) || isBlank(departureDate)) {
            request.setAttribute("errorMessage", "Please select origin, destination, and departure date.");
            showHomePage(request, response);
            return;
        }

        try {
            int originCityId = Integer.parseInt(origin);
            int destinationCityId = Integer.parseInt(destination);

            if (originCityId == destinationCityId) {
                request.setAttribute("errorMessage", "Origin and destination cities cannot be the same.");
                showHomePage(request, response);
                return;
            }

            LocalDate departure = LocalDate.parse(departureDate);
            LocalDate today = LocalDate.now();

            if (departure.isBefore(today)) {
                request.setAttribute("errorMessage", "Departure date cannot be in the past.");
                showHomePage(request, response);
                return;
            }

            HttpSession session = request.getSession();
            session.setAttribute("originCityId", originCityId);
            session.setAttribute("destinationCityId", destinationCityId);
            session.setAttribute("departureDate", departureDate);

            if (!isBlank(returnDate)) {
                LocalDate returnDay = LocalDate.parse(returnDate);
                if (returnDay.isBefore(departure)) {
                    request.setAttribute("errorMessage", "Return date cannot be earlier than departure date.");
                    showHomePage(request, response);
                    return;
                }
                session.setAttribute("returnDate", returnDate);
            } else {
                session.removeAttribute("returnDate");
            }

            // Redirect to departure
            response.sendRedirect(request.getContextPath() + "/departure");

        } catch (NumberFormatException | DateTimeParseException e) {
            request.setAttribute("errorMessage", "The flight search criteria contains invalid values.");
            showHomePage(request, response);
        }
    }

    private void showHomePage(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(true);
        // show homepage for logged in user
        if (session.getAttribute("customerId") == null && request.getCookies() != null) {
            for (Cookie c : request.getCookies()) {
                if ("airline_cid".equals(c.getName())) {
                    try {
                        int cid = Integer.parseInt(c.getValue());
                        Customer customer = new CustomerDAO().getById(cid);
                        if (customer != null) {
                            session.setAttribute("customerId", cid);
                            session.setAttribute("customer", customer);
                            session.setAttribute("sessionUser", customer.getName());
                        }
                    } catch (Exception ignored) {
                    }
                }
            }
        }

        try {
            List<City> cities = flightDAO.getCities();
            request.setAttribute("cities", cities);
        } catch (SQLException e) {
            throw new ServletException("Could not load cities from the database.", e);
        }

        LocalDate today = LocalDate.now();
        List<String> dates = new ArrayList<>();
        for (int day = 0; day <= DATE_RANGE_DAYS; day++) {
            dates.add(today.plusDays(day).toString());
        }

        request.setAttribute("dates", dates);
        request.setAttribute("today", today.toString());
        request.getRequestDispatcher("/index.jsp").forward(request, response);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
