<%-- Boundary: ViewReview (ReviewHandler) --%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="dt" uri="/WEB-INF/dateutil.tld" %>
<c:set var="pageTitle" value="Customer Reviews"/>
<c:set var="active" value="Reviews"/>
<%@ include file="/includes/header.jsp" %>

<div class="page">
  <section class="card">
    <h2>Customer Reviews</h2>
    <p class="muted">Read reviews from our past campers.</p>
    <div class="grid g3" style="margin-top:12px">
      <div class="stat"><span class="muted">Average Rating</span><b>${empty avgRating ? '0.0' : avgRating} <small class="muted">/ 5.0</small> <span class="stars">★★★★★</span></b></div>
      <div class="stat"><span class="muted">Total Reviews</span><b>${empty totalReviews ? 0 : totalReviews} Entries</b></div>
      <div class="stat"><span class="muted">User Satisfaction</span><b>${empty satisfaction ? '0.0' : satisfaction}% <small class="muted"><c:out value="${empty satisfactionLabel ? 'No Reviews Yet' : satisfactionLabel}"/></small></b></div>
    </div>

    <form class="toolbar" method="get" action="${ctx}/ViewReviewForm.jsp" style="margin:16px 0 0">
      <label for="ratingFilter" style="margin:0;white-space:nowrap">Filter by Rating:</label>
      <select id="ratingFilter" name="rating" style="max-width:190px" onchange="this.form.submit()">
        <option value="">All Ratings</option>
        <option value="5" ${param.rating == '5' ? 'selected' : ''}>5 Stars (★★★★★)</option>
        <option value="4" ${param.rating == '4' ? 'selected' : ''}>4 Stars (★★★★☆)</option>
        <option value="3" ${param.rating == '3' ? 'selected' : ''}>3 Stars (★★★☆☆)</option>
        <option value="2" ${param.rating == '2' ? 'selected' : ''}>2 Stars (★★☆☆☆)</option>
        <option value="1" ${param.rating == '1' ? 'selected' : ''}>1 Star (★☆☆☆☆)</option>
      </select>
      <c:if test="${not empty param.rating}">
        <a class="btn ghost sm" href="${ctx}/ViewReviewForm.jsp">Clear Filter</a>
      </c:if>
    </form>
  </section>

  <section class="grid g2">
    <c:forEach var="r" items="${reviews}">
      <article class="card">
        <div class="stars"><c:forEach begin="1" end="${r.rating}">★</c:forEach><c:forEach begin="${r.rating + 1}" end="5">☆</c:forEach></div>
        <p><c:out value="${r.comment}"/></p>
        <p class="muted">— <c:out value="${r.customerName}"/> &middot; <c:out value="${dt:fmt(r.date)}"/></p>
      </article>
    </c:forEach>
    <c:if test="${empty reviews}">
      <article class="card" style="grid-column:1 / -1">
        <c:choose>
          <c:when test="${not empty param.rating}">
            <p class="muted" style="margin:0">No reviews found with ${param.rating} star<c:if test="${param.rating != '1'}">s</c:if>. <a href="${ctx}/ViewReviewForm.jsp">Show all reviews</a></p>
          </c:when>
          <c:otherwise>
            <p class="muted" style="margin:0">No customer reviews yet.</p>
          </c:otherwise>
        </c:choose>
      </article>
    </c:if>
  </section>
</div>
<%@ include file="/includes/footer.jsp" %>
