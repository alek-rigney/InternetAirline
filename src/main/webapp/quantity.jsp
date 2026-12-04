<%@ page contentType="text/html;charset=UTF-8" language="java" %>
  <%@ taglib prefix="c" uri="jakarta.tags.core" %>
    <%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
      <!doctype html>
      <html lang="en">

      <head>
        <meta charset="UTF-8" />
        <meta name="viewport" content="width=device-width, initial-scale=1.0" />
        <title>The Internet Airline - Select Ticket Quantity</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css" />
        <script>
          function updatePricing() {
            var qtySelect = document.getElementById('ticket-select');
            var qty = parseInt(qtySelect.value) || 1;
            var unitPrice = parseFloat(document.getElementById('unit-price').value) || 0.0;
            var total = unitPrice * qty;
            document.getElementById('calculated-total').innerText = '$' + total.toFixed(2);
          }
        </script>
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
          <h2>Step 3: Select Ticket Quantity</h2>
          <p>Choose the number of tickets you wish to purchase (up to 10 tickets per order).</p>

          <div class="order-summary">
            <h4>Selected Itinerary:</h4>
            <div class="summary-row">
              <span><strong>Departure Flight:</strong> #${departureFlight.fnumber} (${departureFlight.className})</span>
              <span>${departureFlight.origCity.displayName} &rarr; ${departureFlight.destCity.displayName}</span>
              <span>${departureFlight.fdate} at ${departureFlight.ftime}</span>
              <span>${departureFlight.formattedPrice}</span>
            </div>

            <c:choose>
              <c:when test="${isRoundTrip && not empty returnFlight}">
                <div class="summary-row">
                  <span><strong>Return Flight:</strong> #${returnFlight.fnumber} (${returnFlight.className})</span>
                  <span>${returnFlight.origCity.displayName} &rarr; ${returnFlight.destCity.displayName}</span>
                  <span>${returnFlight.fdate} at ${returnFlight.ftime}</span>
                  <span>${returnFlight.formattedPrice}</span>
                </div>
                <div class="summary-row" style="color: var(--accent); font-weight: 600;">
                  <span>Round-Trip Discount Applied (40% OFF)</span>
                  <span></span>
                  <span>Price per passenger:</span>
                  <span>
                    <fmt:formatNumber value="${unitPrice}" type="currency" currencySymbol="$" />
                  </span>
                </div>
              </c:when>
              <c:otherwise>
                <div class="summary-row" style="color: #64748b;">
                  <span>Trip Type: One-Way</span>
                  <span></span>
                  <span>Price per passenger:</span>
                  <span>
                    <fmt:formatNumber value="${unitPrice}" type="currency" currencySymbol="$" />
                  </span>
                </div>
              </c:otherwise>
            </c:choose>
          </div>

          <input type="hidden" id="unit-price" value="${unitPrice}" />

          <form action="${pageContext.request.contextPath}/quantity" method="post" style="margin-top: 1.5rem;">
            <div class="form-group" style="max-width: 320px;">
              <label for="ticket-select">How many tickets would you like to purchase?</label>
              <select name="tickets" id="ticket-select" onchange="updatePricing()" required>
                <c:forEach var="i" begin="1" end="10">
                  <option value="${i}" <c:if test="${i == 1}">selected</c:if>>${i} ticket<c:if test="${i > 1}">s</c:if>
                  </option>
                </c:forEach>
              </select>
            </div>

            <div class="order-summary" style="max-width: 400px; margin: 1.5rem 0;">
              <div class="summary-row total-row">
                <span>Total Estimated Price:</span>
                <span id="calculated-total">
                  <fmt:formatNumber value="${unitPrice}" type="currency" currencySymbol="$" />
                </span>
              </div>
            </div>

            <div class="btn-group">
              <button type="submit" class="btn btn-primary">Proceed to Checkout</button>
              <a href="${pageContext.request.contextPath}/return" class="btn btn-outline">Back to Return Options</a>
            </div>
          </form>
        </main>

        <footer>
          <p>&copy; 2026 The Internet Airline - DB-PNW, Inc. All rights reserved.</p>
        </footer>
      </body>

      </html>