<%@ page contentType="text/html;charset=UTF-8" language="java" %>
  <%@ taglib prefix="c" uri="jakarta.tags.core" %>
    <%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
      <!doctype html>
      <html lang="en">

      <head>
        <meta charset="UTF-8" />
        <meta name="viewport" content="width=device-width, initial-scale=1.0" />
        <title>The Internet Airline - Reservation Status</title>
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

        <main style="max-width: 750px;">
          <c:choose>
            <c:when test="${isSuccess}">
              <!-- Successful Reservation (Section III & V Page 13) -->
              <div class="alert alert-success">
                <h2 style="color: #03543f; margin-bottom: 0.5rem;">🎉 Reservation Successful!</h2>
                <p style="font-size: 1.15rem; margin-bottom: 0;">
                  Thank you, <strong>
                    <c:out value="${customer.name}" />
                  </strong>. Your airline tickets have been confirmed.
                </p>
              </div>

              <div class="order-summary">
                <h3>Reservation Receipt</h3>
                <div class="summary-row" style="font-size: 1.15rem; color: var(--primary);">
                  <strong>Order Confirmation Number:</strong>
                  <strong>#
                    <c:out value="${orderNumber}" />
                  </strong>
                </div>

                <div class="summary-row">
                  <strong>Departure Flight:</strong>
                  <span>#${reservation.departureFlight.fnumber} (${reservation.departureFlight.origCity.displayName} ➔
                    ${reservation.departureFlight.destCity.displayName})</span>
                </div>
                <div class="summary-row">
                  <strong>Departure Date & Time:</strong>
                  <span>${reservation.departureFlight.fdate} at ${reservation.departureFlight.ftime}</span>
                </div>

                <c:if test="${reservation.roundTrip && not empty reservation.returnFlight}">
                  <div class="summary-row">
                    <strong>Return Flight:</strong>
                    <span>#${reservation.returnFlight.fnumber} (${reservation.returnFlight.origCity.displayName} ➔
                      ${reservation.returnFlight.destCity.displayName})</span>
                  </div>
                  <div class="summary-row">
                    <strong>Return Date & Time:</strong>
                    <span>${reservation.returnFlight.fdate} at ${reservation.returnFlight.ftime}</span>
                  </div>
                </c:if>

                <div class="summary-row">
                  <strong>Number of Passengers:</strong>
                  <span>${reservation.quantity} ticket<c:if test="${reservation.quantity > 1}">s</c:if></span>
                </div>

                <div class="summary-row">
                  <strong>Billed Payment Card:</strong>
                  <span>${reservation.maskedCardNumber}</span>
                </div>

                <div class="summary-row total-row">
                  <span>Total Amount Paid:</span>
                  <span>${reservation.formattedTotalPrice}</span>
                </div>
              </div>

              <div class="order-summary" style="background-color: #f0fdf4; border-color: #bbf7d0;">
                <h4>Delivery Status</h4>
                <p>
                  <strong>E-Ticket Confirmation:</strong> Generated and dispatched to <strong>
                    <c:out value="${customer.email}" />
                  </strong>.
                </p>
                <p style="margin-bottom: 0;">
                  <strong>Hard-Copy Tickets:</strong> Will be mailed to: <strong>
                    <c:out value="${customer.address}" />
                  </strong>.
                </p>
              </div>

              <div class="btn-group" style="margin-top: 2rem;">
                <a href="${pageContext.request.contextPath}/index.html?reset=true" class="btn btn-primary">Book Another
                  Flight</a>
                <button onclick="window.print()" class="btn btn-outline">Print Order Receipt</button>
              </div>
            </c:when>

            <c:otherwise>
              <!-- Transaction Aborted (Section III & V Page 13) -->
              <div class="alert alert-danger">
                <h2 style="color: var(--danger); margin-bottom: 0.5rem;"> Transaction Aborted</h2>
                <p style="font-size: 1.05rem; margin-bottom: 0;">
                  <c:out value="${errorMessage}" />
                </p>
              </div>

              <p>
                The seats you requested could not be reserved because another transaction just claimed the last
                remaining seats,
                or the selected flight has reached maximum capacity. No charges were made to your payment card.
              </p>

              <div class="btn-group" style="margin-top: 2rem;">
                <a href="${pageContext.request.contextPath}/index.html?reset=true" class="btn btn-primary">Search for
                  Different Flights</a>
                <a href="${pageContext.request.contextPath}/great_deals.html" class="btn btn-secondary">Browse Great
                  Deals</a>
              </div>
            </c:otherwise>
          </c:choose>
        </main>

        <footer>
          <p>&copy; 2026 The Internet Airline - DB-PNW, Inc. All rights reserved.</p>
        </footer>
      </body>

      </html>