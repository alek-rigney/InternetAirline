<%@ page contentType="text/html;charset=UTF-8" language="java" %>
  <%@ taglib prefix="c" uri="jakarta.tags.core" %>
    <%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
      <!doctype html>
      <html lang="en">

      <head>
        <meta charset="UTF-8" />
        <meta name="viewport" content="width=device-width, initial-scale=1.0" />
        <title>The Internet Airline - Confirm Reservation</title>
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
          <h2>Step 5: Confirm Your Reservation</h2>
          <p>Please carefully review your flight details, ticket delivery addresses, and payment information before
            placing your order.</p>

          <div class="order-summary">
            <h4>Flight Itinerary:</h4>
            <div class="summary-row">
              <span><strong>Departure Flight:</strong> #${departureFlight.fnumber} (${departureFlight.className})</span>
              <span>${departureFlight.origCity.displayName} &rarr; ${departureFlight.destCity.displayName}</span>
              <span>${departureFlight.fdate} at ${departureFlight.ftime}</span>
              <span>${departureFlight.formattedPrice}</span>
            </div>

            <c:if test="${isRoundTrip && not empty returnFlight}">
              <div class="summary-row">
                <span><strong>Return Flight:</strong> #${returnFlight.fnumber} (${returnFlight.className})</span>
                <span>${returnFlight.origCity.displayName} &rarr; ${returnFlight.destCity.displayName}</span>
                <span>${returnFlight.fdate} at ${returnFlight.ftime}</span>
                <span>${returnFlight.formattedPrice}</span>
              </div>
              <div class="summary-row" style="color: var(--accent); font-weight: 600;">
                <span>Round-Trip Special Discount</span>
                <span>40% Discount Applied</span>
                <span></span>
                <span>Included</span>
              </div>
            </c:if>

            <div class="summary-row">
              <span><strong>Number of Tickets:</strong></span>
              <span>${quantity} passenger<c:if test="${quantity > 1}">s</c:if></span>
              <span></span>
              <span></span>
            </div>

            <div class="summary-row total-row">
              <span>Total Reservation Price:</span>
              <span>
                <fmt:formatNumber value="${totalPrice}" type="currency" currencySymbol="$" />
              </span>
            </div>
          </div>

          <div class="order-summary">
            <h4>Passenger & Delivery Information:</h4>
            <div class="summary-row">
              <strong>Customer Name:</strong>
              <span>
                <c:out value="${customer.name}" />
              </span>
            </div>
            <div class="summary-row">
              <strong>E-Ticket Delivery Email:</strong>
              <span>
                <c:out value="${customer.email}" /> (Electronic confirmation will be sent here)
              </span>
            </div>
            <div class="summary-row">
              <strong>Hard-Copy Delivery Address:</strong>
              <span>
                <c:out value="${customer.address}" /> (Physical tickets mailed here)
              </span>
            </div>
            <div class="summary-row">
              <strong>Payment Method:</strong>
              <span>Credit Card (${reservation.maskedCardNumber})</span>
            </div>
          </div>

          <form action="${pageContext.request.contextPath}/reserve" method="post" style="margin-top: 1.5rem;">
            <input type="hidden" name="cid" value="${customer.cid}" />
            <input type="hidden" name="dfid" value="${departureFlight.fid}" />
            <c:if test="${isRoundTrip && not empty returnFlight}">
              <input type="hidden" name="rfid" value="${returnFlight.fid}" />
            </c:if>
            <input type="hidden" name="qty" value="${quantity}" />

            <div class="btn-group">
              <button type="submit" class="btn btn-primary" id="confirm-purchase"
                style="font-size: 1.1rem; padding: 0.85rem 2rem;">
                Place Reservation Order
              </button>
              <a href="${pageContext.request.contextPath}/billing" class="btn btn-outline">Edit Billing Info</a>
            </div>
          </form>
        </main>

        <footer>
          <p>&copy; 2026 The Internet Airline - DB-PNW, Inc. All rights reserved.</p>
        </footer>
      </body>

      </html>