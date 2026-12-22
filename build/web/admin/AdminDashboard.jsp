<%-- Admin Dashboard (landing page after admin login, UCD101 step 1.6) – matches index.html #adm-home Request
  attributes: revenue, totalBookings, pendingMaintenance, openComplaints, recentBookings (bookingId, customerName,
  plots, checkIn, totalAmount, status) --%>
  <%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
      <%@ taglib prefix="dt" uri="/WEB-INF/dateutil.tld" %>
        <c:set var="pageTitle" value="Dashboard" />
        <c:set var="active" value="Dashboard" />
        <%@ include file="/includes/adminHeader.jsp" %>
          <h1>Live Dashboard</h1>
          <c:if test="${newPayments > 0}">
            <div class="alert ok"><a href="${ctx}/AdminReservationServlet?status=Pending">${newPayments} booking(s)
                waiting for payment verification</a></div>
          </c:if>
          <p class="muted">Welcome,
            <c:out value="${sessionScope.user.fullName}" />.
          </p>
          <div class="grid g4" style="margin:16px 0">
            <div class="stat"><span class="muted">Revenue</span><b>RM ${empty revenue ? '0.00' : revenue}</b><span
                class="muted">Total collected</span></div>
            <a class="stat" href="${ctx}/admin/ManageRecordForm.jsp" style="text-decoration:none;color:inherit"><span
                class="muted">Bookings</span><b>${empty totalBookings ? 0 : totalBookings}</b><span class="muted">Active
                reservations</span></a>
            <a class="stat" href="${ctx}/admin/MaintenanceForm.jsp" style="text-decoration:none;color:inherit"><span
                class="muted">Maintenance</span><b>${empty pendingMaintenance ? 0 : pendingMaintenance}</b><span
                class="muted">Pending tasks &middot; View &rarr;</span></a>
            <a class="stat" href="${ctx}/admin/ViewComplaintForm.jsp" style="text-decoration:none;color:inherit"><span
                class="muted">Complaints</span><b>${empty openComplaints ? 0 : openComplaints}</b><span
                class="muted">Open
                complaints</span></a>
          </div>
          <section class="card">
            <div class="toolbar">
              <h3 class="grow">Recent Bookings</h3><a class="btn ghost sm" href="${ctx}/admin/ManageRecordForm.jsp">View
                All
                &rarr;</a>
            </div>
            <div class="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Booking ID</th>
                    <th>Customer</th>
                    <th>Plots</th>
                    <th>Check In</th>
                    <th>Amount</th>
                    <th>Status</th>
                  </tr>
                </thead>
                <tbody>
                  <c:forEach var="b" items="${recentBookings}">
                    <tr>
                      <td>${b.bookingId}</td>
                      <td>
                        <c:out value="${b.customerName}" />
                      </td>
                      <td>
                        <c:out value="${b.plots}" />
                      </td>
                      <td>${dt:fmt(b.checkIn)}</td>
                      <td>RM ${b.totalAmount}</td>
                      <td><span class="badge ${b.status.toLowerCase()}">${b.status}</span></td>
                    </tr>
                  </c:forEach>
                  <c:if test="${empty recentBookings}">
                    <tr>
                      <td colspan="6" class="muted">No reservations yet.</td>
                    </tr>
                  </c:if>
                </tbody>
              </table>
            </div>
          </section>
          <%@ include file="/includes/adminFooter.jsp" %>