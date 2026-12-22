<%-- Boundary: ManageRecord (ReservationHandler) --%>
  <%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
      <%@ taglib prefix="dt" uri="/WEB-INF/dateutil.tld" %>
        <%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
          <c:set var="pageTitle" value="Manage Reservations" />
          <c:set var="active" value="Reservations" />
          <%@ include file="/includes/adminHeader.jsp" %>

            <h1>Manage Reservations</h1>

            <section class="card">
              <form class="toolbar" method="get" action="${ctx}/AdminReservationServlet">
                <input type="search" class="grow" name="q" value="<c:out value='${param.q}'/>" placeholder="Search..."
                  oninput="filterTable(this,'resTable')">
                <input type="date" name="date" id="reservationDateFilter" value="${param.date}" style="max-width:180px"
                  onchange="this.form.submit()">
                <select name="status" style="max-width:180px" onchange="this.form.submit()">
                  <option value="">All Statuses</option>
                  <option ${param.status=='Pending' ? 'selected' : '' }>Pending</option>
                  <option ${param.status=='Confirmed' ? 'selected' : '' }>Confirmed</option>
                  <option ${param.status=='Rejected' ? 'selected' : '' }>Rejected</option>
                </select>
              </form>

              <p class="muted" style="margin:-2px 0 10px">Click a booking ID to view its full details and receipt.</p>

              <div class="table-wrap">
                <table id="resTable">
                  <thead>
                    <tr>
                      <th>Booking ID</th>
                      <th>Customer</th>
                      <th>Check In</th>
                      <th>Check Out</th>
                      <th>Duration</th>
                      <th>Amount</th>
                      <th>Payment Type</th>
                      <th>Receipt</th>
                      <th>Status</th>
                      <th>Actions</th>
                    </tr>
                  </thead>
                  <tbody>
                    <c:forEach var="r" items="${reservations}">
                      <tr>
                        <td>
                          <a href="${ctx}/AdminReservationServlet?action=view&amp;bookingId=${r.bookingId}&amp;q=${fn:escapeXml(param.q)}&amp;date=${fn:escapeXml(param.date)}&amp;status=${fn:escapeXml(param.status)}"
                            style="font-weight:700">#${r.bookingId}</a>
                        </td>
                        <td>
                          <c:out value="${r.customerName}" />
                        </td>
                        <td>${dt:fmt(r.checkIn)}</td>
                        <td>${dt:fmt(r.checkOut)}</td>
                        <td>${r.days} Night(s)</td>
                        <td>RM ${r.totalAmount}</td>
                        <td><b>${r.paymentTier == 'deposit' ? 'Deposit' : 'Full Payment'}</b><br>RM ${r.amountDue}</td>
                        <td>
                          <c:choose>
                            <c:when test="${not empty r.receiptFile}"><a href="${ctx}/uploads/${r.receiptFile}"
                                target="_blank">Receipt</a></c:when>
                            <c:otherwise><span class="muted">None</span></c:otherwise>
                          </c:choose>
                        </td>
                        <td><span class="badge ${r.status.toLowerCase()}">${r.status}</span></td>
                        <td>
                          <c:if test="${r.status == 'Pending'}">
                            <form action="${ctx}/AdminReservationServlet" method="post" style="display:inline">
                              <input type="hidden" name="action" value="authorize"><input type="hidden" name="bookingId"
                                value="${r.bookingId}">
                              <button class="btn ok sm">Approve</button>
                            </form>
                            <button type="button" class="btn ghost sm"
                              onclick="openReject('${r.bookingId}')">Reject</button>
                          </c:if>
                          <form action="${ctx}/AdminReservationServlet" method="post" style="display:inline"
                            onsubmit="return confirmSubmit(this,'confirmDeleteRes')">
                            <input type="hidden" name="action" value="delete"><input type="hidden" name="bookingId"
                              value="${r.bookingId}">
                            <button type="submit" class="btn danger sm">Delete</button>
                          </form>
                        </td>
                      </tr>
                    </c:forEach>
                    <c:if test="${empty reservations}">
                      <tr>
                        <td colspan="10" class="muted">No reservations match your filters.</td>
                      </tr>
                    </c:if>
                  </tbody>
                </table>
              </div>
            </section>

            <!-- Reservation Detail Modal (opened when admin clicks Booking ID) -->
            <c:if test="${not empty viewReservation}">
              <c:set var="vr" value="${viewReservation}" />
              <div class="modal open" id="resDetailModal">
                <div class="box wide">
                  <div class="toolbar" style="margin-bottom:10px">
                    <div class="grow">
                      <span class="badge ${vr.status.toLowerCase()}">
                        <c:out value="${vr.status}" />
                      </span>
                      <h2 style="margin-top:8px">#${vr.bookingId} &middot;
                        <c:out value="${vr.customerName}" />
                      </h2>
                    </div>
                    <a class="btn ghost sm"
                      href="${ctx}/AdminReservationServlet?q=${fn:escapeXml(param.q)}&amp;date=${fn:escapeXml(param.date)}&amp;status=${fn:escapeXml(param.status)}">&times;
                      Close</a>
                  </div>
                  <div class="summary" style="margin-bottom:12px">
                    <p><span>Booking ID</span><b>#${vr.bookingId}</b></p>
                    <c:if test="${not empty vr.reservationDate}">
                      <p><span>Booking Date</span><b>
                          <c:out value="${dt:fmt(vr.reservationDate)}" />
                        </b></p>
                    </c:if>
                    <p><span>Customer</span><b>
                        <c:out value="${vr.customerName}" />
                      </b></p>
                    <p><span>Contact</span><b>
                        <c:out value="${vr.phone}" /> &middot;
                        <c:out value="${vr.email}" />
                      </b></p>
                    <p><span>ID/Passport No</span><b>
                        <c:out value="${vr.idNo}" />
                      </b></p>
                    <p><span>FB Address</span><b>
                        <c:out value="${vr.fbAddress}" />
                      </b></p>
                    <p><span>Car Reg No</span><b>
                        <c:out value="${vr.carReg}" />
                      </b></p>
                    <p><span>Check-In</span><b>${dt:fmt(vr.checkIn)}</b></p>
                    <p><span>Check-Out</span><b>${dt:fmt(vr.checkOut)}</b></p>
                    <p><span>Duration</span><b>${vr.days} Night(s)</b></p>
                    <p><span>Guests (Adults / Kids)</span><b>${vr.adults} / ${vr.kids}</b></p>
                    <p><span>Plots</span><b>
                        <c:out value="${vr.plots}" />
                      </b></p>
                    <p><span>Add-ons</span><b>
                        <c:out value="${vr.addons}" />
                      </b></p>
                    <c:if test="${not empty vr.addOnStartDate}">
                      <p><span>Add-on Usage Dates</span><b>${dt:fmt(vr.addOnStartDate)} to
                          ${dt:fmt(vr.addOnEndDate)}</b></p>
                    </c:if>
                    <p><span>Total Amount</span><b>RM ${vr.totalAmount}</b></p>
                    <p><span>Payment Type</span><b>${vr.paymentTier == 'deposit' ? 'Deposit (50%)' : 'Full Payment'}
                        &middot; RM ${vr.amountDue}</b></p>
                    <p><span>Amount Paid</span><b>RM ${vr.amountPaid} (${vr.paymentStatus})</b></p>
                    <p><span>Booking Status</span><b><span class="badge ${vr.status.toLowerCase()}">
                          <c:out value="${vr.status}" />
                        </span></b></p>
                    <c:if test="${vr.status == 'Rejected'}">
                      <p><span>Reject Reason</span><b>
                          <c:out value="${vr.rejectReason}" />
                        </b></p>
                    </c:if>
                  </div>
                  <c:if test="${not empty vr.receiptFile}">
                    <h4 style="margin:8px 0 6px">Receipt</h4>
                    <c:set var="recLow" value="${fn:toLowerCase(vr.receiptFile)}" />
                    <c:if
                      test="${fn:endsWith(recLow, '.png') or fn:endsWith(recLow, '.jpg') or fn:endsWith(recLow, '.jpeg') or fn:endsWith(recLow, '.gif') or fn:endsWith(recLow, '.webp')}">
                      <img src="${ctx}/uploads/${vr.receiptFile}" alt="Payment receipt"
                        style="display:block;max-width:100%;max-height:280px;object-fit:contain;border:1px solid var(--line);border-radius:10px;margin-bottom:8px;background:#f8fafb">
                    </c:if>
                    <p style="margin:0"><a class="btn ghost sm" href="${ctx}/uploads/${vr.receiptFile}"
                        target="_blank">Open Receipt in New Tab</a></p>
                  </c:if>
                  <div class="btn-row">
                    <a class="btn ghost"
                      href="${ctx}/AdminReservationServlet?q=${fn:escapeXml(param.q)}&amp;date=${fn:escapeXml(param.date)}&amp;status=${fn:escapeXml(param.status)}">Close</a>
                    <a class="btn acc" href="${ctx}/DownloadSummaryServlet?bookingId=${vr.bookingId}">Download
                      Summary</a>
                  </div>
                </div>
              </div>
            </c:if>

            <div class="modal" id="rejectModal">
              <div class="box">
                <h3>Reject reservation <span id="rejId"></span></h3>
                <!--<form action="${ctx}/AdminReservationServlet" method="post" onsubmit="return validateReject()">-->
                <form id="rejectForm" action="${ctx}/AdminReservationServlet" method="post"
                  onsubmit="return validateReject()">
                  <input type="hidden" name="action" value="reject">
                  <input type="hidden" name="bookingId" id="rejBookingId">
                  <label for="reason">Reason for rejection</label>
                  <textarea id="reason" name="reason" placeholder="e.g. Receipt amount does not match"></textarea>
                  <div class="btn-row">
                    <button type="button" class="btn ghost" onclick="closeModal('rejectModal')">Cancel</button>
                    <button type="submit" class="btn danger">Reject</button>
                  </div>
                </form>
              </div>
            </div>

            <!--Add the confirmation pop-up (3.1)-->
            <div class="modal" id="confirmRejectModal">
              <div class="box">
                <h3>Confirm Rejection</h3>
                <p>Are you sure you want to reject this reservation?</p>
                <div class="btn-row">
                  <button type="button" class="btn ghost" onclick="closeModal('confirmRejectModal')">Cancel</button>
                  <button type="button" class="btn danger"
                    onclick="document.getElementById('rejectForm').submit()">Confirm</button>
                </div>
              </div>
            </div>

            <div class="modal" id="confirmDeleteRes">
              <div class="box">
                <h3>Confirm Delete</h3>
                <p>Are you sure you want to permanently delete this reservation record?</p>
                <div class="btn-row">
                  <button type="button" class="btn ghost" onclick="closeModal('confirmDeleteRes')">Cancel</button>
                  <button type="button" class="btn danger" onclick="doConfirmedSubmit('confirmDeleteRes')">Yes,
                    Delete</button>
                </div>
              </div>
            </div>

            <script>
              function openReject(id) {
                document.getElementById('rejId').textContent = id;
                document.getElementById('rejBookingId').value = id;
                openModal('rejectModal');
              }
              /*function validateReject() {
                if (!document.getElementById('reason').value.trim()) { toast('Please enter a reason for rejection.'); return false; }
                return true;
              }*/

              function validateReject() {
                if (!document.getElementById('reason').value.trim()) { toast('Please enter a reason for rejection.'); return false; }
                openModal('confirmRejectModal');
                return false;
              }
            </script>
            <%@ include file="/includes/adminFooter.jsp" %>