<%@ page contentType="text/html;charset=UTF-8" language="java" %>
  <%@ taglib prefix="c" uri="jakarta.tags.core" %>
    <!doctype html>
    <html lang="en">

    <head>
      <meta charset="UTF-8" />
      <meta name="viewport" content="width=device-width, initial-scale=1.0" />
      <title>The Internet Airline - Billing Information</title>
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

      <main style="max-width: 600px;">
        <h2>Hello,
          <c:out value="${customer.name}" />!
        </h2>
        <p>Please enter your payment details to proceed to the reservation confirmation.</p>

        <c:if test="${not empty errorMessage}">
          <div class="alert alert-danger">
            <c:out value="${errorMessage}" />
          </div>
        </c:if>

        <form action="${pageContext.request.contextPath}/billing" method="post">
          <div class="form-group">
            <label for="cc-number">Credit Card Number (13 to 19 digits):</label>
            <input id="cc-number" name="cardNumber" type="text" inputmode="numeric" value="${enteredCardNumber}"
              class="<c:if test='${errorCardNumber}'>input-error</c:if>" placeholder="e.g. 4111 2222 3333 4444"
              maxlength="19" required autocomplete="cc-number" />
            <c:if test="${errorCardNumber}">
              <small style="color: var(--danger); font-weight: 600;">Invalid card number. Must be 13-19 digits.</small>
            </c:if>
          </div>

          <div class="form-grid">
            <div class="form-group">
              <label for="cc-expmonth">Expiration Month (1 - 12):</label>
              <input id="cc-expmonth" name="cardMonth" type="number" min="1" max="12" value="${enteredCardMonth}"
                class="<c:if test='${errorCardMonth}'>input-error</c:if>" placeholder="MM (e.g. 08)" required
                autocomplete="cc-exp-month" />
              <c:if test="${errorCardMonth}">
                <small style="color: var(--danger); font-weight: 600;">Invalid month (1 - 12).</small>
              </c:if>
            </div>

            <div class="form-group">
              <label for="cc-expyear">Expiration Year (YYYY or YY):</label>
              <input id="cc-expyear" name="cardYear" type="number" min="2026" max="2050" value="${enteredCardYear}"
                class="<c:if test='${errorCardYear}'>input-error</c:if>" placeholder="YYYY (e.g. 2028)" required
                autocomplete="cc-exp-year" />
              <c:if test="${errorCardYear}">
                <small style="color: var(--danger); font-weight: 600;">Invalid or expired year.</small>
              </c:if>
            </div>
          </div>

          <div class="btn-group">
            <button type="submit" class="btn btn-primary">Review & Confirm Reservation</button>
            <a href="${pageContext.request.contextPath}/quantity" class="btn btn-outline">Back to Quantity</a>
          </div>
        </form>
      </main>

      <footer>
        <p>&copy; 2026 The Internet Airline - DB-PNW, Inc. All rights reserved.</p>
      </footer>
    </body>

    </html>