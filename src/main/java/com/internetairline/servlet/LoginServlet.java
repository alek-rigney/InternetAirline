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
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@WebServlet(urlPatterns = { "/login", "/login.html" })
public class LoginServlet extends HttpServlet {
    private final CustomerDAO customerDAO = new CustomerDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("customerId") != null) {
            // Already logged in
            if (session.getAttribute("selectedDepartureFlightId") != null
                    && session.getAttribute("ticketQuantity") != null) {
                // if user was selecting a flight, send to billing
                response.sendRedirect(request.getContextPath() + "/billing");
                return;
            }
        }
        request.getRequestDispatcher("/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        if (email == null || email.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            // checking for values entered
            request.setAttribute("errorMessage", "Please enter both email and password.");
            request.setAttribute("enteredEmail", email != null ? email.trim() : "");
            request.getRequestDispatcher("/login.jsp").forward(request, response);
            return;
        }

        Customer customer = customerDAO.authenticate(email.trim(), password.trim());
        if (customer == null) {
            // if account could not be found
            request.setAttribute("errorMessage", "Invalid email or password. Please try again.");
            request.setAttribute("enteredEmail", email.trim());
            request.getRequestDispatcher("/login.jsp").forward(request, response);
            return;
        }

        // if correct login, make cookie
        Cookie userCookie = new Cookie("airline_cid", String.valueOf(customer.getCid()));
        userCookie.setPath(request.getContextPath().isEmpty() ? "/" : request.getContextPath());
        userCookie.setMaxAge(30 * 24 * 60 * 60); // 30 days
        response.addCookie(userCookie);

        String encodedName = URLEncoder.encode(customer.getName(), StandardCharsets.UTF_8.name());
        Cookie nameCookie = new Cookie("sessionUser", encodedName);
        nameCookie.setPath(request.getContextPath().isEmpty() ? "/" : request.getContextPath());
        nameCookie.setMaxAge(30 * 24 * 60 * 60);
        response.addCookie(nameCookie);

        HttpSession session = request.getSession();
        session.setAttribute("customer", customer);
        session.setAttribute("customerId", customer.getCid());
        session.setAttribute("sessionUser", customer.getName());

        // Redirect to Page 11 (Enter Billing Information Page) if booking in progress,
        // else Home
        if (session.getAttribute("selectedDepartureFlightId") != null
                && session.getAttribute("ticketQuantity") != null) {
            response.sendRedirect(request.getContextPath() + "/billing");
        } else {
            response.sendRedirect(request.getContextPath() + "/index.html");
        }
    }
}
