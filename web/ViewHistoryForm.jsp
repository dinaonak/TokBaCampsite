<%-- Boundary: ViewHistory (ReservationHandler) --%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="dt" uri="/WEB-INF/dateutil.tld" %>
<c:set var="pageTitle" value="My Booking History"/>
<c:set var="active" value="My Bookings"/>
<%@ include file="/includes/header.jsp" %>

<div class="page">
  <section class="card">
    <h2>My Booking History</h2>
    <p class="muted">Review your past and upcoming stays. Click any row to view the full booking receipt.</p>

    <div class="table-wrap">
      <table>
        <thead>
          <tr>
            <th>Booking ID</th>
            <th>Check In</th>
            <th>Check Out</th>
            <th>Duration</th>
            <th>Plots</th>
            <th>Add-ons</th>
            <th>Total Amount</th>
            <th>Payment Type</th>
            <th>Receipt</th>
            <th>Status</th>
          </tr>
        </thead>
        <tbody>
          <c:choose>
            <c:when test="${empty sessionScope.user}">
              <tr><td colspan="10" class="muted">Please <a href="${ctx}/LoginForm.jsp">sign in</a> to view your booking history.</td></tr>
            </c:when>
            <c:when test="${empty bookings}">
              <tr><td colspan="10" class="muted">You have no bookings yet. <a href="${ctx}/ReservationForm.jsp">Book now</a></td></tr>
            </c:when>
            <c:otherwise>
              <c:forEach var="b" items="${bookings}">
                <tr class="clickable" onclick="location='${ctx}/ConfirmationForm.jsp?bookingId=${b.bookingId}'">
                  <td><b>#${b.bookingId}</b></td>
                  <td>${dt:fmt(b.checkIn)}</td>
                  <td>${dt:fmt(b.checkOut)}</td>
                  <td>${b.days} Night(s)</td>
                  <td><c:out value="${b.plots}"/></td>
                  <td><c:out value="${b.addons}"/></td>
                  <td>RM ${b.totalAmount}</td>
                  <td><b>${b.paymentTier == 'deposit' ? 'Deposit' : 'Full Payment'}</b><br><span class="muted">RM ${b.amountDue} (${b.paymentStatus})</span></td>
                  <td onclick="event.stopPropagation()">
                    <c:choose>
                      <c:when test="${not empty b.receiptFile}">
                        <a href="${ctx}/uploads/${b.receiptFile}" target="_blank">Receipt</a>
                      </c:when>
                      <c:when test="${b.status == 'Pending'}">
                        <a href="${ctx}/PaymentForm.jsp?bookingId=${b.bookingId}">Upload</a>
                      </c:when>
                      <c:otherwise><span class="muted">None</span></c:otherwise>
                    </c:choose>
                  </td>
                  <td><span class="badge ${b.status.toLowerCase()}"><c:out value="${b.status}"/></span></td>
                </tr>
              </c:forEach>
            </c:otherwise>
          </c:choose>
        </tbody>
      </table>
    </div>
    <p class="muted">Status: <span class="badge pending">Pending</span> <span class="badge confirmed">Confirmed</span> <span class="badge rejected">Rejected</span></p>
  </section>
</div>
<%@ include file="/includes/footer.jsp" %>
