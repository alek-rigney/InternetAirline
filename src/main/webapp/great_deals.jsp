<%@ page contentType="text/html;charset=UTF-8" language="java" %>
  <%@ page import="com.internetairline.dao.FlightDAO, com.internetairline.model.Flight, java.util.List" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
      <% /* Ensure deals are loaded even if great_deals.jsp is accessed directly */ if
        (request.getAttribute("deals")==null) { FlightDAO flightDAO=new FlightDAO(); request.setAttribute("deals",
        flightDAO.getGreatDeals()); } %>
        <!doctype html>
        <html lang="en">

        <head>
          <meta charset="UTF-8" />
          <meta name="viewport" content="width=device-width, initial-scale=1.0" />
          <title>The Internet Airline - Great Deals</title>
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
                <li><a href="${pageContext.request.contextPath}/great_deals.html" class="active">Great Deals</a></li>
                <li><a href="${pageContext.request.contextPath}/help_info.html">Help/Information</a></li>
                <li><a href="${pageContext.request.contextPath}/contact.html">Contact Us</a></li>
              </ul>
            </nav>
          </header>

          <main>
            <h2>Great Deals of the Month</h2>
            <p>Hand-picked discount flights selected by our airline administration. Select a deal below to book your
              flight!</p>

            <c:if test="${not empty errorMessage}">
              <div class="alert alert-danger">
                <c:out value="${errorMessage}" />
              </div>
            </c:if>

            <c:choose>
              <c:when test="${empty deals}">
                <div class="alert alert-info">
                  <p>No featured great deals currently scheduled for today or upcoming dates.</p>
                  <p><a href="${pageContext.request.contextPath}/index.html" class="btn btn-primary">Search All
                      Flights</a></p>
                </div>
              </c:when>

              <c:otherwise>
                <c:forEach var="deal" items="${deals}">
                  <form action="${pageContext.request.contextPath}/great-deals" method="post"
                    style="margin-bottom: 0.75rem;">
                    <input type="hidden" name="dealFid" value="${deal.fid}" />
                    <div class="flight-radio-card" style="border-left: 5px solid var(--secondary);">
                      <div class="flight-card-details">
                        <div>
                          <strong>Flight #${deal.fnumber}</strong><br />
                          <small>Class: ${deal.className}</small>
                        </div>
                        <div>
                          <strong>Route:</strong><br />
                          ${deal.origCity.displayName} &rarr; ${deal.destCity.displayName}
                        </div>
                        <div>
                          <strong>Date & Time:</strong><br />
                          ${deal.fdate} at ${deal.ftime}
                        </div>
                        <div>
                          <small>Seats: ${deal.available} available</small>
                        </div>
                        <div class="flight-card-price">
                          ${deal.formattedPrice}
                        </div>
                        <div style="text-align: right;">
                          <button type="submit" class="btn btn-secondary">Select Deal</button>
                        </div>
                      </div>
                    </div>
                  </form>
                </c:forEach>
              </c:otherwise>
            </c:choose>

            <div class="btn-group" style="margin-top: 1.5rem;">
              <a href="${pageContext.request.contextPath}/index.html" class="btn btn-outline">Back to Flight Search</a>
            </div>
          </main>

          <footer>
            <p>&copy; 2026 The Internet Airline - DB-PNW, Inc. All rights reserved.</p>
          </footer>
        </body>

        </html>