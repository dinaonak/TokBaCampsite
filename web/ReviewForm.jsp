<%-- UCD107 (A1) Submit a Review – Customer Request attributes: myBookings, myReviews, reviewedBookingIds --%>
  <%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
      <%@ taglib prefix="dt" uri="/WEB-INF/dateutil.tld" %>
        <c:set var="pageTitle" value="Submit Review" />
        <c:set var="active" value="Feedback" />
        <%@ include file="/includes/header.jsp" %>

          <div class="page" style="max-width:720px">
            <section class="card">
              <h2>Submit Review or Complaint</h2>
              <p class="muted">Each reservation can only be reviewed once.</p>
              <div class="tabs">
                <a class="on" href="${ctx}/ReviewForm.jsp">Submit a Review<br><small>Share your experience with
                    us.</small></a>
                <a href="${ctx}/ComplaintForm.jsp">Submit a Complaint<br><small>Let us know if something needs to be
                    fixed.</small></a>
              </div>

              <h3>Submit Review Form</h3>
              <form action="${ctx}/ReviewServlet" method="post" onsubmit="return validateReview()">
                <label for="bookingId">Booking ID <span class="req">*</span></label>
                <select id="bookingId" name="bookingId">
                  <option value="">-- Select booking --</option>
                  <c:forEach var="b" items="${myBookings}">
                    <c:set var="isReviewed" value="${reviewedBookingIds[b.bookingId]}" />
                    <option value="${b.bookingId}" ${isReviewed ? 'disabled' : '' }>#
                      <c:out value="${b.bookingId}" /> (
                      <c:out value="${b.plots}" /> - ${dt:fmt(b.checkIn)} to ${dt:fmt(b.checkOut)})${isReviewed ? ' —
                      Already Reviewed' : ''}
                    </option>
                  </c:forEach>
                </select>
                <label for="rating">Rating (1-5) <span class="req">*</span></label>
                <div class="toolbar" style="margin:0">
                  <input type="number" id="rating" name="rating" min="1" max="5" value="5" style="max-width:100px">
                  <span class="muted">/ 5.0 Stars</span>
                </div>
                <label for="comment">Your Comment <span class="req">*</span></label>
                <textarea id="comment" name="comment" rows="4"
                  placeholder="Please write your review here..."></textarea>
                <button type="submit" class="btn acc block">Submit Review</button>
              </form>
            </section>

            <section class="card">
              <h3>My Submitted Reviews</h3>
              <p class="muted">History of reviews you have submitted.</p>
              <c:forEach var="rv" items="${myReviews}">
                <div class="ticket">
                  <div class="toolbar" style="margin:0 0 6px">
                    <b class="grow">Booking #${rv.reservationID}</b>
                    <span class="stars">
                      <c:forEach begin="1" end="${rv.rating}">★</c:forEach>
                      <c:forEach begin="${rv.rating + 1}" end="5">☆</c:forEach>
                    </span>
                    <span class="badge ${rv.hidden ? 'pending' : 'active'}">${rv.hidden ? 'Hidden' : 'Published'}</span>
                  </div>
                  <p style="margin:4px 0">
                    <c:out value="${rv.comment}" />
                  </p>
                  <span class="muted">Submitted on
                    <c:out value="${dt:fmt(rv.date)}" />
                  </span>
                </div>
              </c:forEach>
              <c:if test="${empty myReviews}">
                <p class="muted">You have not submitted any reviews yet.</p>
              </c:if>
            </section>
          </div>

          <!-- A1 1.5–1.6 success popup (servlet redirects back with ?status=submitted) -->
          <div class="modal ${param.status == 'submitted' ? 'open' : ''}" id="reviewDone">
            <div class="box" style="text-align:center">
              <div class="alert ok">Review Submitted!</div>
              <p>Thank you for sharing your experience.</p>
              <a class="btn block" href="${ctx}/ReviewForm.jsp">Continue</a>
            </div>
          </div>

          <script>
            function validateReview() {
              var b = document.getElementById('bookingId').value, c = document.getElementById('comment').value.trim(),
                r = parseInt(document.getElementById('rating').value);
              if (!b || !c || !(r >= 1 && r <= 5)) { toast('Please ensure a valid booking and comment are provided.'); return false; }
              return true;
            }
          </script>
          <%@ include file="/includes/footer.jsp" %>