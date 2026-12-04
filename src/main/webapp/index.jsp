<%@ page contentType="text/html;charset=UTF-8" language="java" %>
  <%@ taglib prefix="c" uri="jakarta.tags.core" %>
    <!doctype html>
    <html lang="en">

    <head>
      <meta charset="UTF-8" />
      <meta name="viewport" content="width=device-width, initial-scale=1.0" />
      <title>The Internet Airline - Home</title>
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
            <li><a href="${pageContext.request.contextPath}/index.html?reset=true" class="active">Start Over</a></li>
            <li><a href="${pageContext.request.contextPath}/great_deals.html">Great Deals</a></li>
            <li><a href="${pageContext.request.contextPath}/help_info.html">Help/Information</a></li>
            <li><a href="${pageContext.request.contextPath}/contact.html">Contact Us</a></li>
          </ul>
        </nav>
      </header>

      <main>
        <h2>Welcome to The Internet Airline</h2>
        <p>Your convenient and easy-to-use system for booking airline tickets at the best prices.</p>

        <c:if test="${not empty errorMessage}">
          <div class="alert alert-danger">
            <c:out value="${errorMessage}" />
          </div>
        </c:if>

        <form class="flight-select" action="${pageContext.request.contextPath}/index.html" method="post">
          <div class="form-grid">
            <div class="form-group">
              <label for="origin">Starting City (Origin):</label>
              <select name="origin" id="origin" required>
                <option value="">-- Please choose starting city --</option>
                <c:forEach var="city" items="${cities}">
                  <option value="${city.cityId}" <c:if test="${sessionScope.originCityId == city.cityId}">selected
                    </c:if>>
                    <c:out value="${city.title}" />,
                    <c:out value="${city.state}" />
                  </option>
                </c:forEach>
              </select>
            </div>

            <div class="form-group">
              <label for="destination">Destination City:</label>
              <select name="destination" id="destination" required>
                <option value="">-- Please choose ending city --</option>
                <c:forEach var="city" items="${cities}">
                  <option value="${city.cityId}" <c:if test="${sessionScope.destinationCityId == city.cityId}">selected
                    </c:if>>
                    <c:out value="${city.title}" />,
                    <c:out value="${city.state}" />
                  </option>
                </c:forEach>
              </select>
            </div>
          </div>

          <div class="form-grid">
            <div class="form-group">
              <label for="departureDate">Departure Date:</label>
              <select name="departureDate" id="departureDate" required>
                <c:forEach var="date" items="${dates}">
                  <option value="${date}" <c:if test="${date == today}">selected</c:if>>
                    <c:out value="${date}" />
                    <c:if test="${date == today}"> (Today)</c:if>
                  </option>
                </c:forEach>
              </select>
            </div>

            <div class="form-group">
              <label for="returnDate">Return Date (Optional for Round-Trip):</label>
              <select name="returnDate" id="returnDate">
                <option value="">One-way flight (no return date)</option>
                <c:forEach var="date" items="${dates}">
                  <option value="${date}">
                    <c:out value="${date}" />
                  </option>
                </c:forEach>
              </select>
            </div>
          </div>

          <div class="btn-group">
            <button type="submit" class="btn btn-primary">Search Flights</button>
            <a href="${pageContext.request.contextPath}/great_deals.html" class="btn btn-secondary">View Great Deals</a>
          </div>
        </form>
      </main>

      <footer>
        <p>&copy; 2026 The Internet Airline - DB-PNW, Inc. All rights reserved.</p>
      </footer>
    </body>

    </html>