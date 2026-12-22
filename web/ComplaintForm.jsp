<%-- UCD107 (A2) Report an Issue / Complaint – Customer Request attributes: myBookings, myComplaints,
  complainedBookingIds --%>
  <%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
      <%@ taglib prefix="dt" uri="/WEB-INF/dateutil.tld" %>
        <c:set var="pageTitle" value="Report an Issue" />
        <c:set var="active" value="Feedback" />
        <%@ include file="/includes/header.jsp" %>

          <div class="page" style="max-width:720px">
            <section class="card">
              <h2>Submit Review or Complaint</h2>
              <p class="muted">Each reservation can only submit one complaint report.</p>
              <div class="tabs">
                <a href="${ctx}/ReviewForm.jsp">Submit a Review<br><small>Share your experience with us.</small></a>
                <a class="on" href="${ctx}/ComplaintForm.jsp">Submit a complaint<br><small>Let us know if something
                    needs
                    to be fixed.</small></a>
              </div>

              <h3>Submit Complaint Form</h3>
              <form action="${ctx}/ComplaintServlet" method="post" enctype="multipart/form-data"
                onsubmit="return validateComplaint()">
                <label for="bookingId">Booking ID <span class="req">*</span></label>
                <select id="bookingId" name="bookingId" onchange="onBookingChange()">
                  <option value="">-- Select booking --</option>
                  <c:forEach var="b" items="${myBookings}">
                    <c:set var="isComplained" value="${complainedBookingIds[b.bookingId]}" />
                    <option value="${b.bookingId}" data-checkin="${b.checkIn}" data-checkout="${b.checkOut}"
                      ${isComplained ? 'disabled' : '' }>#
                      <c:out value="${b.bookingId}" /> (
                      <c:out value="${b.plots}" /> - ${dt:fmt(b.checkIn)} to
                      ${dt:fmt(b.checkOut)})${isComplained ? ' — Already Reported' : ''}
                    </option>
                  </c:forEach>
                </select>

                <div class="grid g2">
                  <div><label for="zone">Location Zone <span class="req">*</span></label>
                    <select id="zone" name="zone">
                      <option value="Zone A - Riverfront Lots">Zone A - Riverfront Lots</option>
                      <option value="Zone B - Timber Ridge Slopes">Zone B - Timber Ridge Slopes</option>
                      <option value="Zone C - Forest Edge">Zone C - Forest Edge</option>
                    </select>
                  </div>
                  <div><label for="issueDate">Date <span class="req">*</span></label>
                    <input type="date" id="issueDate" name="issueDate" disabled>
                    <p class="hint" id="issueDateHint" style="margin:4px 0 0">Please select a booking first.</p>
                  </div>
                </div>
                <div class="grid g2">
                  <div><label for="category">Category <span class="req">*</span></label>
                    <select id="category" name="category">
                      <option value="Environment">Environment</option>
                      <option value="Infrastructure">Infrastructure</option>
                      <option value="Safety">Safety</option>
                    </select>
                  </div>
                  <div><label for="urgency">Urgency <span class="req">*</span></label>
                    <select id="urgency" name="urgency">
                      <option value="Low">Low</option>
                      <option value="Medium">Medium</option>
                      <option value="High">High</option>
                    </select>
                  </div>
                </div>
                <label for="description">Description <span class="req">*</span></label>
                <textarea id="description" name="description" rows="3"
                  placeholder="Please describe the issue..."></textarea>
                <label>Photo (Optional)</label>
                <label class="file-drop" for="photo">
                  <span id="photoName">Upload a photo or drag it here</span>
                  <input type="file" id="photo" name="photo" accept=".png,.jpg,.jpeg,.pdf"
                    onchange="showFileName(this,'photoName')">
                </label>
                <p class="hint">You can upload PNG, JPG, or PDF files under 5MB (Optional).</p>
                <button type="submit" class="btn acc block">Submit Report</button>
              </form>
            </section>

            <section class="card">
              <h3>My Submitted Complaints</h3>
              <p class="muted">Track the status and admin response for complaints you have submitted.</p>
              <c:forEach var="cp" items="${myComplaints}">
                <div class="ticket">
                  <div class="toolbar" style="margin:0 0 6px">
                    <b class="grow">
                      <c:if test="${cp.reservationID > 0}">Booking #${cp.reservationID} &middot; </c:if>
                      <c:out value="${cp.category}" /> &middot;
                      <c:out value="${cp.zone}" />
                    </b>
                    <span class="badge ${cp.urgency.toLowerCase()}">${cp.urgency}</span>
                    <span class="badge ${cp.status.toLowerCase()}">${cp.status}</span>
                  </div>
                  <p style="margin:4px 0">
                    <c:out value="${cp.description}" />
                  </p>
                  <span class="muted">Incident Date:
                    <c:out value="${dt:fmt(cp.date)}" />
                  </span>
                  <c:if test="${not empty cp.photo}">
                    <p style="margin:6px 0 0"><a href="${ctx}/uploads/${cp.photo}" target="_blank">📷 View photo
                        evidence</a></p>
                  </c:if>
                  <c:if test="${not empty cp.response}">
                    <p class="muted" style="margin:8px 0 0;padding-top:6px;border-top:1px dashed var(--line)"><b>Admin
                        Response:</b>
                      <c:out value="${cp.response}" />
                    </p>
                  </c:if>
                </div>
              </c:forEach>
              <c:if test="${empty myComplaints}">
                <p class="muted">You have not submitted any complaints yet.</p>
              </c:if>
            </section>
          </div>

          <!-- A2 2.7–2.10 success popup -->
          <div class="modal ${param.status == 'submitted' ? 'open' : ''}" id="reportDone">
            <div class="box" style="text-align:center">
              <div class="alert ok">Report Submitted!</div>
              <p>Your issue has been reported to the management.</p>
              <a class="btn block" href="${ctx}/ComplaintForm.jsp">Continue</a>
            </div>
          </div>

          <script>
            function onBookingChange() {
              var sel = document.getElementById('bookingId');
              var opt = sel.options[sel.selectedIndex];
              var dateEl = document.getElementById('issueDate');
              var hint = document.getElementById('issueDateHint');
              var ci = opt ? (opt.dataset.checkin || '') : '';
              var co = opt ? (opt.dataset.checkout || '') : '';

              if (!sel.value || !ci || !co) {
                dateEl.disabled = true;
                dateEl.value = '';
                dateEl.removeAttribute('min');
                dateEl.removeAttribute('max');
                if (hint) hint.textContent = 'Please select a booking first.';
                if (typeof syncDateDisplay === 'function') syncDateDisplay(dateEl);
                return;
              }

              dateEl.disabled = false;
              dateEl.min = ci;
              dateEl.max = co;
              if (!dateEl.value || dateEl.value < ci || dateEl.value > co) {
                dateEl.value = '';
              }
              if (hint) {
                var d1 = typeof formatDateDMY === 'function' ? formatDateDMY(ci) : ci;
                var d2 = typeof formatDateDMY === 'function' ? formatDateDMY(co) : co;
                hint.textContent = 'Allowed dates: ' + d1 + ' to ' + d2;
              }
              if (typeof syncDateDisplay === 'function') syncDateDisplay(dateEl);
            }
            document.addEventListener('DOMContentLoaded', onBookingChange);

            function validateComplaint() {
              var f = id => document.getElementById(id).value.trim();
              if (!f('bookingId') || !f('zone') || !f('issueDate') || !f('category') || !f('urgency') || !f('description')) {
                toast('Please select a booking and fill in the location, date, category, urgency and description.'); return false;
              }
              var sel = document.getElementById('bookingId');
              var opt = sel.options[sel.selectedIndex];
              var ci = opt ? (opt.dataset.checkin || '') : '';
              var co = opt ? (opt.dataset.checkout || '') : '';
              var issueDate = f('issueDate');
              if (ci && co && (issueDate < ci || issueDate > co)) {
                var d1 = typeof formatDateDMY === 'function' ? formatDateDMY(ci) : ci;
                var d2 = typeof formatDateDMY === 'function' ? formatDateDMY(co) : co;
                toast('Complaint date must be within your reservation dates (' + d1 + ' to ' + d2 + ').');
                return false;
              }
              var ph = document.getElementById('photo').files[0];
              if (ph && ph.size > 5 * 1024 * 1024) { toast('File must be under 5MB.'); return false; }
              return true;
            }
          </script>
          <%@ include file="/includes/footer.jsp" %>