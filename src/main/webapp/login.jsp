<%@ page contentType="text/html;charset=UTF-8" language="java" %>
  <%@ taglib prefix="c" uri="jakarta.tags.core" %>
    <!doctype html>
    <html lang="en">

    <head>
      <meta charset="UTF-8" />
      <meta name="viewport" content="width=device-width, initial-scale=1.0" />
      <title>The Internet Airline - Customer Login</title>
      <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css" />
    </head>

    <body>
      <header>
        <div class="site-brand">
          <h1> The Internet Airline</h1>
          <div class="user-badge">
            <c:choose>
              <c:when test="${not empty sessionScope.sessionUser}">
                <span>Signed in as: <strong>
                    <c:out value="${sessionScope.sessionUser}" />
                  </strong></span>
                <a href="${pageContext.request.contextPath}/logout" class="logout-link">Sign Out</a>
              </c:when>
              <c:otherwise>
                <a href="${pageContext.request.contextPath}/login" class="logout-link">Sign In</a>
              </c:otherwise>
            </c:choose>
          </div>
        </div>
        <nav class="navbar">
          <ul class="nav-list">
            <li><a href="${pageContext.request.contextPath}/index.html?reset=true">Start Over</a></li>
            <li><a href="${pageContext.request.contextPath}/great_deals.html">Great Deals</a></li>
            <li><a href="${pageContext.request.contextPath}/help_info.html">Help/Information</a></li>
            <li><a href="${pageContext.request.contextPath}/contact.html">Contact Us</a></li>
          </ul>
        </nav>
      </header>

      <main style="max-width: 500px;">
        <h2>Sign In to Your Account</h2>
        <p>Please log in with your email address and password to complete your reservation.</p>

        <c:if test="${not empty errorMessage}">
          <div class="alert alert-danger">
            <c:out value="${errorMessage}" />
          </div>
        </c:if>

        <form action="${pageContext.request.contextPath}/login" method="post">
          <div class="form-group">
            <label for="email-enter-box">Email Address:</label>
            <input type="email" id="email-enter-box" name="email" value="${enteredEmail}"
              placeholder="e.g. user@airline.com" required autocomplete="email" />
          </div>

          <div class="form-group">
            <label for="password-enter-box">Password:</label>
            <input type="password" id="password-enter-box" name="password" placeholder="Enter your password" required
              autocomplete="current-password" />
          </div>

          <div class="btn-group" style="flex-direction: column;">
            <button type="submit" class="btn btn-primary" id="submit-login-button">Log In & Proceed</button>
            <a href="${pageContext.request.contextPath}/create-account" class="btn btn-secondary"
              style="text-align: center;">
              Don't have an account? Create New Account
            </a>
          </div>
        </form>
      </main>

      <footer>
        <p>&copy; 2026 The Internet Airline - DB-PNW, Inc. All rights reserved.</p>
      </footer>
    </body>

    </html>