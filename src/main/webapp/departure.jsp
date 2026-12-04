<%@ page contentType="text/html;charset=UTF-8" language="java" %>
  <%@ taglib prefix="c" uri="jakarta.tags.core" %>
    <!doctype html>
    <html lang="en">

    <head>
      <meta charset="UTF-8" />
      <meta name="viewport" content="width=device-width, initial-scale=1.0" />
      <title>The Internet Airline - Select Departure Flight</title>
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
        <h2>Step 1: Select Departure Flight</h2>
        <p>
          Route: <strong>
            <c:out value="${origCity.displayName}" />
          </strong> &rarr;
          <strong>
            <c:out value="${destCity.displayName}" />
          </strong> | Date: <strong>
            <c:out value="${departureDate}" />
          </strong>
        </p>

        <c:if test="${not empty errorMessage}">
          <div class="alert alert-danger">
            <c:out value="${errorMessage}" />
          </div>
        </c:if>

        <c:choose>
          <c:when test="${empty departures}">
            <div class="alert alert-info">
              <p><strong>No flights found matching your search criteria.</strong></p>
              <p>Please try searching for another date or different cities.</p>
              <div style="margin-top: 1rem;">
                <a href="${pageContext.request.contextPath}/index.html" class="btn btn-primary">Modify Search</a>
                <a href="${pageContext.request.contextPath}/great_deals.html" class="btn btn-secondary">Browse Great
                  Deals</a>
              </div>
            </div>
          </c:when>

          <c:otherwise>
            <form action="${pageContext.request.contextPath}/departure" method="post">
              <p>Select your desired departure flight:</p>

              <c:forEach var="flight" items="${departures}" varStatus="status">
                <label class="flight-radio-card">
                  <input type="radio" name="choice" value="${flight.fid}" <c:if test="${status.first}">checked</c:if> />
                  <div class="flight-card-details">
                    <div>
                      <strong>Flight #${flight.fnumber}</strong><br />
                      <small>Class: ${flight.className}</small>
                    </div>
                    <div>
                      <strong>Time: ${flight.ftime}</strong><br />
                      <small>Date: ${flight.fdate}</small>
                    </div>
                    <div>
                      <small>Seats: ${flight.available} left of ${flight.capacity}</small>
                    </div>
                    <div class="flight-card-price">
                      ${flight.formattedPrice}
                    </div>
                  </div>
                </label>
              </c:forEach>

              <div class="btn-group">
                <button type="submit" class="btn btn-primary">Select Flight & Continue</button>
                <a href="${pageContext.request.contextPath}/index.html" class="btn btn-outline">Back to Search</a>
              </div>
            </form>
          </c:otherwise>
        </c:choose>
      </main>

      <footer>
        <p>&copy; 2026 The Internet Airline - DB-PNW, Inc. All rights reserved.</p>
      </footer>
    </body>

    </html>