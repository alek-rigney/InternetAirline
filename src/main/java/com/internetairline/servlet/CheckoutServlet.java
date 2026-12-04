package com.internetairline.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.time.YearMonth;

@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String cardNumber = request.getParameter("cardNumber");
        String cardMonth = request.getParameter("cardMonth");
        String cardYear = request.getParameter("cardYear");

        // Validate card is just numbers
        if (!isValidCardNumber(cardNumber)) {
            request.setAttribute("errorMessage", "Credit card number must contain numbers only.");
            request.getRequestDispatcher("/billing.jsp").forward(request, response);
            return;
        }

        // Validate month and year are valid calendar dates
        if (!isValidExpirationDate(cardMonth, cardYear)) {
            request.setAttribute("errorMessage",
                    "Expiration date must be a valid calendar month (1-12) and not in the past.");
            request.getRequestDispatcher("/billing.jsp").forward(request, response);
            return;
        }

        String cleanedCard = cardNumber.replaceAll("[\\s-]+", "");
        int month = Integer.parseInt(cardMonth.trim());
        int year = normalizeYear(Integer.parseInt(cardYear.trim()));

        HttpSession session = request.getSession(true);
        session.setAttribute("cardNum", cleanedCard);
        session.setAttribute("cardMonth", month);
        session.setAttribute("cardYear", year);

        response.sendRedirect(request.getContextPath() + "/confirm");
    }

    // check the card number is only digits
    public static boolean isValidCardNumber(String cardNumber) {
        if (cardNumber == null) {
            return false;
        }
        // Remove spaces and dashes commonly entered by users
        String cleaned = cardNumber.replaceAll("[\\s-]+", "");
        // Must contain at least one character and be digits only
        return !cleaned.isEmpty() && cleaned.matches("^\\d+$");
    }

    // check exipartion month is 1-12
    public static boolean isValidMonth(int month) {
        return month >= 1 && month <= 12;
    }

    // normalize a 2 digit year to a 4 digit year
    public static int normalizeYear(int year) {
        if (year < 100) {
            return 2000 + year;
        }
        return year;
    }

    // runs checks on card expiration date
    public static boolean isValidExpirationDate(String cardMonthStr, String cardYearStr) {
        if (cardMonthStr == null || cardYearStr == null) {
            return false;
        }
        try {
            int month = Integer.parseInt(cardMonthStr.trim());
            int year = Integer.parseInt(cardYearStr.trim());

            if (!isValidMonth(month)) {
                return false;
            }

            year = normalizeYear(year);
            YearMonth current = YearMonth.now();
            YearMonth cardExpiry = YearMonth.of(year, month);

            // Must not be before the current month/year and within reasonable future limit
            // (25 years)
            return !cardExpiry.isBefore(current) && year <= current.getYear() + 25;
        } catch (Exception e) {
            return false;
        }
    }
}
