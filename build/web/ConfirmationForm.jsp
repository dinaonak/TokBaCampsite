<%-- Boundary: ConfirmationForm (ReservationHandler) --%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="dt" uri="/WEB-INF/dateutil.tld" %>
<c:set var="pageTitle" value="Booking Confirmation"/>
<c:set var="isAdmin" value="${sessionScope.user.role == 'Admin'}"/>
<c:choose>
  <c:when test="${isAdmin}">
    <c:set var="active" value="Reservations"/>
    <%@ include file="/includes/adminHeader.jsp" %>
  </c:when>
  <c:otherwise>
    <c:set var="active" value="My Bookings"/>
    <%@ include file="/includes/header.jsp" %>
  </c:otherwise>
</c:choose>

<div class="card narrow" style="max-width:640px">
  <h2>Reservation Confirmation &amp; Receipt</h2>
  <p class="muted">Comprehensive Booking View</p>
  <c:choose>
    <c:when test="${not empty booking}">
      <div class="summary">
        <p><span>Booking ID</span><b>#<c:out value="${booking.bookingId}"/></b></p>
        <c:if test="${not empty booking.reservationDate}">
          <p><span>Booking Date</span><b><c:out value="${dt:fmt(booking.reservationDate)}"/></b></p>
        </c:if>
        <p><span>Customer</span><b><c:out value="${booking.customerName}"/></b></p>
        <p><span>Contact</span><b><c:out value="${booking.phone}"/> &middot; <c:out value="${booking.email}"/></b></p>
        <p><span>ID/Passport No</span><b><c:out value="${booking.idNo}"/></b></p>
        <p><span>FB Address</span><b><c:out value="${booking.fbAddress}"/></b></p>
        <p><span>Car Reg No</span><b><c:out value="${booking.carReg}"/></b></p>
        <p><span>Check-In</span><b>${dt:fmt(booking.checkIn)}</b></p>
        <p><span>Check-Out</span><b>${dt:fmt(booking.checkOut)}</b></p>
        <p><span>Duration</span><b>${booking.days} Night(s)</b></p>
        <p><span>Guests (Adults / Kids)</span><b>${booking.adults} / ${booking.kids}</b></p>
        <p><span>Plots</span><b><c:out value="${booking.plots}"/></b></p>
        <p><span>Add-ons</span><b><c:out value="${booking.addons}"/></b></p>
        <c:if test="${not empty booking.addOnStartDate}">
          <p><span>Add-on Usage Dates</span><b>${dt:fmt(booking.addOnStartDate)} to ${dt:fmt(booking.addOnEndDate)}</b></p>
        </c:if>
        <p><span>Total Amount</span><b>RM ${booking.totalAmount}</b></p>
        <p><span>Payment Type</span><b>${booking.paymentTier == 'deposit' ? 'Deposit (50%)' : 'Full Payment'} &middot; RM ${booking.amountDue}</b></p>
        <p><span>Amount Paid</span><b>RM ${booking.amountPaid} (${booking.paymentStatus})</b></p>
        <p><span>Receipt</span>
          <b>
            <c:choose>
              <c:when test="${not empty booking.receiptFile}">
                <a href="${ctx}/uploads/${booking.receiptFile}" target="_blank">View slip</a>
              </c:when>
              <c:otherwise><span class="muted">None</span></c:otherwise>
            </c:choose>
          </b>
        </p>
        <p><span>Booking Status</span><b><span class="badge ${booking.status.toLowerCase()}">${booking.status}</span></b></p>
        <c:if test="${booking.status == 'Rejected'}"><p><span>Reject Reason</span><b><c:out value="${booking.rejectReason}"/></b></p></c:if>
      </div>
      <div class="btn-row">
        <a class="btn ghost" href="${ctx}/DownloadSummaryServlet?bookingId=${booking.bookingId}">Download Summary</a>
        <c:if test="${not isAdmin and booking.status == 'Pending' and booking.paymentStatus == 'Pending'}">
          <a class="btn acc" href="${ctx}/PaymentForm.jsp?bookingId=${booking.bookingId}">Upload Receipt</a>
        </c:if>
        <c:choose>
          <c:when test="${isAdmin}"><a class="btn ghost" href="${ctx}/admin/ManageRecordForm.jsp">Back</a></c:when>
          <c:otherwise><a class="btn ghost" href="${ctx}/ViewHistoryForm.jsp">Back</a></c:otherwise>
        </c:choose>
      </div>
    </c:when>
    <c:otherwise>
      <p class="muted">Booking record not found.</p>
      <c:choose>
        <c:when test="${isAdmin}"><a class="btn ghost block" href="${ctx}/admin/ManageRecordForm.jsp">Back to Reservations</a></c:when>
        <c:otherwise><a class="btn ghost block" href="${ctx}/ViewHistoryForm.jsp">Back to My Bookings</a></c:otherwise>
      </c:choose>
    </c:otherwise>
  </c:choose>
</div>
<c:choose>
  <c:when test="${isAdmin}"><%@ include file="/includes/adminFooter.jsp" %></c:when>
  <c:otherwise><%@ include file="/includes/footer.jsp" %></c:otherwise>
</c:choose>
