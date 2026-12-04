<%@ page contentType="text/html;charset=UTF-8" language="java" %>
  <%@ taglib prefix="c" uri="jakarta.tags.core" %>
    <!doctype html>
    <html lang="en">

    <head>
      <meta charset="UTF-8" />
      <meta name="viewport" content="width=device-width, initial-scale=1.0" />
      <title>The Internet Airline - Select Return Flight</title>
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

      <main>
        <h2>Step 2: Select Return Flight</h2>

        <div class="alert alert-info">
          <strong>Special Offer:</strong> Save <strong>40% off</strong> all tickets when booking a round-trip flight!
        </div>

        <div class="order-summary" style="margin-bottom: 1.5rem;">
          <h4>Selected Departure Flight:</h4>
          <div class="summary-row">
            <span>Flight #${departureFlight.fnumber} (${departureFlight.className})</span>
            <span>${departureFlight.origCity.displayName} &rarr; ${departureFlight.destCity.displayName}</span>
            <span>${departureFlight.fdate} at ${departureFlight.ftime}</span>
            <strong>${departureFlight.formattedPrice}</strong>
          </div>
        </div>

        <form action="${pageContext.request.contextPath}/return" method="post">
          <h3>Choose your return option:</h3>

          <!-- Option: No return flight (One-way) -->
          <label class="flight-radio-card" style="border-left: 4px solid #64748b;">
            <input type="radio" name="returnChoice" value="none" <c:if test="${empty returnFlights}">checked</c:if> />
            <div class="flight-card-details">
              <div>
                <strong>No Return Flight (One-Way Trip)</strong><br />
                <small>Continue with departure flight only (standard pricing applies)</small>
              </div>
              <div></div>
              <div></div>
              <div class="flight-card-price" style="font-size: 1rem; color: #64748b;">
                One-Way
              </div>
            </div>
          </label>

          <!-- Return Flight List -->
          <c:if test="${not empty returnFlights}">
            <p style="margin-top: 1rem; font-weight: 600;">Available Return Flights on ${returnDate} (40% discount
              applies!):</p>
            <c:forEach var="rf" items="${returnFlights}" varStatus="status">
              <label class="flight-radio-card" style="border-left: 4px solid var(--accent);">
                <input type="radio" name="returnChoice" value="${rf.fid}" <c:if test="${status.first}">checked
          </c:if> />
          <div class="flight-card-details">
            <div>
              <strong>Flight #${rf.fnumber}</strong><br />
              <small>Class: ${rf.className}</small>
            </div>
            <div>
              <strong>Time: ${rf.ftime}</strong><br />
              <small>Date: ${rf.fdate}</small>
            </div>
            <div>
              <small>${rf.origCity.displayName} &rarr; ${rf.destCity.displayName}</small><br />
              <small>Seats: ${rf.available} available</small>
            </div>
            <div class="flight-card-price">
              ${rf.formattedPrice}
            </div>
          </div>
          </label>
          </c:forEach>
          </c:if>

          <c:if test="${empty returnFlights}">
            <p style="color: #64748b; font-style: italic; margin: 1rem 0;">
              No scheduled return flights found for the specified return date. You may proceed with a one-way flight.
            </p>
          </c:if>

          <div class="btn-group">
            <button type="submit" class="btn btn-primary">Continue to Quantity & Pricing</button>
            <a href="${pageContext.request.contextPath}/departure" class="btn btn-outline">Back to Departure
              Selection</a>
          </div>
        </form>
      </main>

      <footer>
        <p>&copy; 2026 The Internet Airline - DB-PNW, Inc. All rights reserved.</p>
      </footer>
    </body>

    </html>