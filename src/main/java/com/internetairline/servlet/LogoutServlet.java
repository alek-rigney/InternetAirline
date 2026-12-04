package com.internetairline.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        handleLogout(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        handleLogout(request, response);
    }

    private void handleLogout(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession(false);
        if (session != null)
            session.invalidate();

        // force expire authentication cookies
        String cookiePath = request.getContextPath().isEmpty() ? "/" : request.getContextPath();
        // if path is empty, replace with "/" otherwise use path

        Cookie cidCookie = new Cookie("airline_cid", "");
        cidCookie.setPath(cookiePath);
        cidCookie.setMaxAge(0);
        response.addCookie(cidCookie);

        Cookie userCookie = new Cookie("sessionUser", "");
        userCookie.setPath(cookiePath);
        userCookie.setMaxAge(0);
        response.addCookie(userCookie);

        // finally redirect back to home
        response.sendRedirect(request.getContextPath() + "/index.html");
    }
}
