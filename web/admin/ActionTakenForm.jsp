<%-- Boundary: ActionTaken (ReviewHandler) --%>
  <%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
      <%@ taglib prefix="dt" uri="/WEB-INF/dateutil.tld" %>
        <c:set var="pageTitle" value="Review Moderation" />
        <c:set var="active" value="Reviews & Reports" />
        <%@ include file="/includes/adminHeader.jsp" %>

          <div class="toolbar">
            <h1 class="grow">Manage Review</h1>
            <a class="btn ghost" href="${ctx}/admin/ViewComplaintForm.jsp">Manage Complaints &rarr;</a>
          </div>

          <section class="card">
            <form class="toolbar" method="get" action="${ctx}/ActionTakenServlet">
              <input type="search" class="grow" id="reviewSearchFilter" name="q" value="<c:out value='${param.q}'/>"
                placeholder="Search...">
              <select id="reviewRatingFilter" name="rating" style="max-width:160px" onchange="this.form.submit()">
                <option value="">All Ratings</option>
                <c:forEach begin="1" end="5" var="n">
                  <option value="${6 - n}" ${param.rating==(6 - n) ? 'selected' : '' }>${6 - n} Star${6 - n > 1 ? 's' :
                    ''}</option>
                </c:forEach>
              </select>
            </form>
            <c:forEach var="r" items="${reviews}">
              <div class="ticket">
                <div class="stars">
                  <c:forEach begin="1" end="${r.rating}">★</c:forEach>
                </div>
                <p>
                  <c:out value="${r.comment}" />
                </p>
                <div class="toolbar" style="margin:0">
                  <span class="muted grow">
                    <c:out value="${r.customerName}" /> · ${dt:fmt(r.date)} <c:if test="${r.hidden}"><span
                        class="badge pending">Hidden</span></c:if>
                  </span>
                  <form action="${ctx}/ReviewServlet" method="post" style="display:inline">
                    <input type="hidden" name="action" value="hideReview"><input type="hidden" name="id"
                      value="${r.id}">
                    <button class="btn ghost sm">${r.hidden ? 'Unhide' : 'Hide'}</button>
                  </form>
                  <form action="${ctx}/ReviewServlet" method="post" style="display:inline"
                    onsubmit="return confirm('Delete this review?')">
                    <input type="hidden" name="action" value="deleteReview"><input type="hidden" name="id"
                      value="${r.id}">
                    <button class="btn danger sm">Delete</button>
                  </form>
                </div>
              </div>
            </c:forEach>
            <c:if test="${empty reviews}">
              <p class="muted">No reviews.</p>
            </c:if>
          </section>
          <%@ include file="/includes/adminFooter.jsp" %>