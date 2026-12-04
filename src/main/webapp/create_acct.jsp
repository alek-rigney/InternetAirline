<%@ page contentType="text/html;charset=UTF-8" language="java" %>
  <%@ taglib prefix="c" uri="jakarta.tags.core" %>
    <!doctype html>
    <html lang="en">

    <head>
      <meta charset="UTF-8" />
      <meta name="viewport" content="width=device-width, initial-scale=1.0" />
      <title>The Internet Airline - Create Account</title>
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

      <main style="max-width: 650px;">
        <h2>Create New Customer Account</h2>
        <p>Please enter your information below. An account is required to place your flight reservation.</p>

        <c:if test="${not empty errorMessage}">
          <div class="alert alert-danger">
            <c:out value="${errorMessage}" />
          </div>
        </c:if>

        <form action="${pageContext.request.contextPath}/create-account" method="post">
          <div class="form-grid">
            <div class="form-group">
              <label for="name-create-box">Full Name:</label>
              <input type="text" id="name-create-box" name="name" value="${enteredName}" placeholder="e.g. John Doe"
                maxlength="80" required autocomplete="name" />
            </div>

            <div class="form-group">
              <label for="email-create-box">Email Address (Login ID):</label>
              <input type="email" id="email-create-box" name="email" value="${enteredEmail}"
                placeholder="e.g. john.doe@example.com" maxlength="80" required autocomplete="email" />
            </div>
          </div>

          <div class="form-group">
            <label for="password-create-box">Password (8 to 16 characters):</label>
            <input type="password" id="password-create-box" name="password" minlength="8" maxlength="16"
              placeholder="At least 8 characters" required autocomplete="new-password" />
          </div>

          <h4 style="margin-top: 1.5rem;">Mailing / Hard-Copy Ticket Delivery Address:</h4>

          <div class="form-group">
            <label for="street-address">Street Address:</label>
            <input type="text" id="street-address" name="street" value="${enteredStreet}"
              placeholder="e.g. 123 Main Street, Apt 4B" maxlength="100" required autocomplete="street-address" />
          </div>

          <div class="form-grid">
            <div class="form-group">
              <label for="city">City:</label>
              <input type="text" id="city" name="city" value="${enteredCity}" placeholder="e.g. Seattle" maxlength="50"
                required autocomplete="address-level2" />
            </div>

            <div class="form-group">
              <label for="state">State / Province:</label>
              <input type="text" id="state" name="state" value="${enteredState}" placeholder="e.g. WA" maxlength="20"
                required autocomplete="address-level1" />
            </div>
          </div>

          <div class="form-grid">
            <div class="form-group">
              <label for="postal-code">ZIP / Postal Code:</label>
              <input type="text" id="postal-code" name="zip" value="${enteredZip}" placeholder="e.g. 98101"
                maxlength="20" required autocomplete="postal-code" />
            </div>

            <div class="form-group">
              <label for="country">Country:</label>
              <input type="text" id="country" name="country" value="${enteredCountry != null ? enteredCountry : 'USA'}"
                placeholder="e.g. USA" maxlength="50" required autocomplete="country-name" />
            </div>
          </div>

          <div class="btn-group">
            <button type="submit" class="btn btn-primary" id="create-acct-button">Create Account & Proceed</button>
            <a href="${pageContext.request.contextPath}/login" class="btn btn-outline">Already have an account? Sign
              In</a>
          </div>
        </form>
      </main>

      <footer>
        <p>&copy; 2026 The Internet Airline - DB-PNW, Inc. All rights reserved.</p>
      </footer>
    </body>

    </html>