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

@WebServlet(urlPatterns = { "/create-account", "/create_acct.html" })
public class CreateAccountServlet extends HttpServlet {
    private final CustomerDAO customerDAO = new CustomerDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/create_acct.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // doPost triggered by button type="submit"
        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String street = request.getParameter("street");
        String city = request.getParameter("city");
        String state = request.getParameter("state");
        String zip = request.getParameter("zip");
        String country = request.getParameter("country");
        String address = request.getParameter("address");

        if (address == null || address.trim().isEmpty()) {
            // takes the user entered info (separated fields) and out them in one string for
            // SQL schema
            StringBuilder sb = new StringBuilder();
            if (street != null && !street.trim().isEmpty())
                sb.append(street.trim());
            if (city != null && !city.trim().isEmpty()) {
                if (sb.length() > 0)
                    sb.append(", ");
                sb.append(city.trim());
            }
            if (state != null && !state.trim().isEmpty()) {
                if (sb.length() > 0)
                    sb.append(", ");
                sb.append(state.trim());
            }
            if (zip != null && !zip.trim().isEmpty()) {
                if (sb.length() > 0)
                    sb.append(" ");
                sb.append(zip.trim());
            }
            if (country != null && !country.trim().isEmpty()) {
                if (sb.length() > 0)
                    sb.append(", ");
                sb.append(country.trim());
            }
            address = sb.toString();
        }

        request.setAttribute("enteredName", name);
        request.setAttribute("enteredEmail", email);
        request.setAttribute("enteredAddress", address);
        request.setAttribute("enteredStreet", street);
        request.setAttribute("enteredCity", city);
        request.setAttribute("enteredState", state);
        request.setAttribute("enteredZip", zip);
        request.setAttribute("enteredCountry", country);

        // Validation
        if (isBlank(name) || isBlank(email) || isBlank(password) || isBlank(address)) {
            request.setAttribute("errorMessage", "All fields are required. Please fill in the missing information.");
            request.getRequestDispatcher("/create_acct.jsp").forward(request, response);
            return;
        }

        if (password.trim().length() < 8) {
            request.setAttribute("errorMessage", "Password is too short. It must be at least 8 characters long.");
            request.getRequestDispatcher("/create_acct.jsp").forward(request, response);
            return;
        }

        if (password.trim().length() > 16) {
            request.setAttribute("errorMessage", "Password cannot exceed 16 characters.");
            request.getRequestDispatcher("/create_acct.jsp").forward(request, response);
            return;
        }

        // Check duplicate email
        if (customerDAO.emailExists(email.trim())) {
            request.setAttribute("errorMessage", "An account with the email '" + email.trim()
                    + "' already exists. Please log in or choose another email.");
            request.getRequestDispatcher("/create_acct.jsp").forward(request, response);
            return;
        }

        // Create Customer
        Customer customer = new Customer();
        customer.setName(name.trim());
        customer.setEmail(email.trim().toLowerCase());
        customer.setPassword(password.trim());
        customer.setAddress(address.trim());

        int cid = customerDAO.createCustomer(customer);
        if (cid <= 0) {
            request.setAttribute("errorMessage", "Failed to create account due to a database error. Please try again.");
            request.getRequestDispatcher("/create_acct.jsp").forward(request, response);
            return;
        }

        customer.setCid(cid);

        // Auto-login: Create cookies & session
        Cookie userCookie = new Cookie("airline_cid", String.valueOf(cid));
        userCookie.setPath(request.getContextPath().isEmpty() ? "/" : request.getContextPath());
        userCookie.setMaxAge(30 * 24 * 60 * 60); // valid for one month
        response.addCookie(userCookie);

        String encodedName = URLEncoder.encode(customer.getName(), StandardCharsets.UTF_8.name());
        Cookie nameCookie = new Cookie("sessionUser", encodedName);
        nameCookie.setPath(request.getContextPath().isEmpty() ? "/" : request.getContextPath());
        nameCookie.setMaxAge(30 * 24 * 60 * 60);
        response.addCookie(nameCookie);

        HttpSession session = request.getSession();
        session.setAttribute("customer", customer);
        session.setAttribute("customerId", cid);
        session.setAttribute("sessionUser", customer.getName());

        // Redirect to Billing Information if booking in progress, else Home
        if (session.getAttribute("selectedDepartureFlightId") != null
                && session.getAttribute("ticketQuantity") != null) {
            response.sendRedirect(request.getContextPath() + "/billing");
        } else {
            response.sendRedirect(request.getContextPath() + "/index.html");
        }
    }

    private boolean isBlank(String val) {
        return val == null || val.trim().isEmpty();
    }
}
