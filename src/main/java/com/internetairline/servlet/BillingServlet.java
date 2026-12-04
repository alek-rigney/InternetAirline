package com.internetairline.servlet;

import com.internetairline.dao.CustomerDAO;
import com.internetairline.model.Customer;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.time.YearMonth;

@WebServlet(urlPatterns = { "/billing", "/billing.html" })
public class BillingServlet extends HttpServlet {
    private final CustomerDAO customerDAO = new CustomerDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);

        // Check login via session or cookie
        Integer cid = null;
        if (session != null && session.getAttribute("customerId") != null) {
            // get cid from session if possible
            cid = (Integer) session.getAttribute("customerId");
        } else if (request.getCookies() != null) {
            // else check for cid in cookie
            for (Cookie c : request.getCookies()) {
                if ("airline_cid".equals(c.getName())) {
                    try {
                        cid = Integer.parseInt(c.getValue());
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        }

        if (cid == null) {
            // not logged in, redirect to login
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        if (session == null || session.getAttribute("selectedDepartureFlightId") == null
                || session.getAttribute("ticketQuantity") == null) {
            // if the user has not selected quantity or departure, return to home
            response.sendRedirect(request.getContextPath() + "/index.html");
            return;
        }

        Customer customer = customerDAO.getById(cid);
        if (customer == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        session.setAttribute("customerId", cid);
        session.setAttribute("customer", customer);
        session.setAttribute("sessionUser", customer.getName());
        request.setAttribute("customer", customer);

        request.getRequestDispatcher("/billing.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("customerId") == null) {
            // redirect to login if not logged in
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        int cid = (Integer) session.getAttribute("customerId");
        Customer customer = customerDAO.getById(cid);
        request.setAttribute("customer", customer);

        String cardNumber = request.getParameter("cardNumber");
        String cardMonthStr = request.getParameter("cardMonth");
        String cardYearStr = request.getParameter("cardYear");

        request.setAttribute("enteredCardNumber", cardNumber);
        request.setAttribute("enteredCardMonth", cardMonthStr);
        request.setAttribute("enteredCardYear", cardYearStr);

        boolean hasError = false;
        StringBuilder errorMsg = new StringBuilder();

        // Validate credit card number, 13 to 19 digits
        String cleanedCard = cardNumber != null ? cardNumber.replaceAll("[\\s-]+", "") : "";
        if (cleanedCard.isEmpty() || !cleanedCard.matches("^\\d{13,19}$")) {
            hasError = true;
            request.setAttribute("errorCardNumber", true);
            errorMsg.append("Credit card number must be between 13 and 19 digits. ");
        }

        // validate month 1-12
        int month = -1;
        try {
            if (cardMonthStr != null && !cardMonthStr.trim().isEmpty()) {
                month = Integer.parseInt(cardMonthStr.trim());
                if (month < 1 || month > 12) {
                    hasError = true;
                    request.setAttribute("errorCardMonth", true);
                    errorMsg.append("Expiration month must be between 1 and 12. ");
                }
            } else {
                hasError = true;
                request.setAttribute("errorCardMonth", true);
                errorMsg.append("Expiration month is required. ");
            }
        } catch (NumberFormatException e) {
            hasError = true;
            request.setAttribute("errorCardMonth", true);
            errorMsg.append("Expiration month must be a valid number. ");
        }

        // validate year, accepting 2 digits or 4, checking expiration date
        int year = -1;
        try {
            if (cardYearStr != null && !cardYearStr.trim().isEmpty()) {
                year = Integer.parseInt(cardYearStr.trim());
                if (year < 100) {
                    year += 2000;
                }
                int currentYear = YearMonth.now().getYear();
                if (year < currentYear || year > currentYear + 25) {
                    hasError = true;
                    request.setAttribute("errorCardYear", true);
                    errorMsg.append("Expiration year is invalid. ");
                } else if (year == currentYear && month > 0 && month < YearMonth.now().getMonthValue()) {
                    hasError = true;
                    request.setAttribute("errorCardMonth", true);
                    errorMsg.append("Card has already expired. ");
                }
            } else {
                hasError = true;
                request.setAttribute("errorCardYear", true);
                errorMsg.append("Expiration year is required. ");
            }
        } catch (NumberFormatException e) {
            hasError = true;
            request.setAttribute("errorCardYear", true);
            errorMsg.append("Expiration year must be a valid number. ");
        }

        if (hasError) {
            request.setAttribute("errorMessage", errorMsg.toString().trim());
            request.getRequestDispatcher("/billing.jsp").forward(request, response);
            return;
        }

        // Save billing information to session
        session.setAttribute("cardNum", cleanedCard);
        session.setAttribute("cardMonth", month);
        session.setAttribute("cardYear", year);

        // Redirect to Confirm Reservation
        response.sendRedirect(request.getContextPath() + "/confirm");
    }
}
