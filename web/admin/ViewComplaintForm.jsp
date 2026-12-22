<%-- Boundary: ViewComplaint (ComplaintHandler) --%>
  <%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="dt" uri="/WEB-INF/dateutil.tld" %>
      <c:set var="pageTitle" value="View Complaints" />
      <c:set var="active" value="Reviews & Reports" />
      <%@ include file="/includes/adminHeader.jsp" %>

        <div class="toolbar">
          <h1 class="grow">Manage Complaints</h1>
          <a class="btn ghost" href="${ctx}/admin/ActionTakenForm.jsp">Manage Reviews &rarr;</a>
        </div>

        <section class="card">
          <form class="toolbar" method="get" action="${ctx}/AdminFeedbackServlet">
            <input type="search" class="grow" id="complaintSearchFilter" name="cq" value="<c:out value='${param.cq}'/>"
              placeholder="Search complaints...">
            <select id="reportStatusFilter" name="status" style="max-width:160px" onchange="this.form.submit()">
              <option value="">All Statuses</option>
              <option ${param.status=='Pending' ? 'selected' : '' }>Pending</option>
              <option ${param.status=='Resolved' ? 'selected' : '' }>Resolved</option>
            </select>
          </form>
          <c:forEach var="cp" items="${complaints}">
            <div class="ticket">
              <div class="toolbar" style="margin:0 0 6px">
                <b class="grow">
                  <c:if test="${cp.reservationID > 0}">Booking #${cp.reservationID} &middot; </c:if>
                  <c:out value="${cp.category}" /> &middot;
                  <c:out value="${cp.zone}" /> &middot; ${dt:fmt(cp.date)}
                </b>
                <span class="badge ${cp.urgency.toLowerCase()}">${cp.urgency}</span>
                <span class="badge ${cp.status.toLowerCase()}">${cp.status}</span>
              </div>
              <p>
                <c:out value="${cp.description}" />
              </p>
              <c:if test="${not empty cp.photo}">
                <p><a href="${ctx}/uploads/${cp.photo}" target="_blank">📷 Photo evidence</a></p>
              </c:if>
              <c:if test="${not empty cp.response}">
                <p class="muted"><b>Admin Response:</b>
                  <c:out value="${cp.response}" />
                </p>
              </c:if>
              <div class="toolbar" style="margin:10px 0 0;gap:8px">
                <a class="btn sm" href="${ctx}/admin/RespondForm.jsp?id=${cp.id}">Respond</a>
                <form action="${ctx}/ComplaintServlet" method="post"
                  style="display:inline-flex;gap:6px;align-items:center">
                  <input type="hidden" name="action" value="updateStatus">
                  <input type="hidden" name="id" value="${cp.id}">
                  <select name="status" style="width:auto;padding:4px 8px;font-size:13px">
                    <option value="Pending" ${cp.status=='Pending' ? 'selected' : '' }>Pending</option>
                    <option value="Resolved" ${cp.status=='Resolved' ? 'selected' : '' }>Resolved</option>
                  </select>
                  <button type="submit" class="btn ok sm">Update Status</button>
                </form>
                <c:choose>
                  <c:when test="${not empty maintenanceMap[cp.id]}">
                    <a class="badge inprogress" href="${ctx}/MaintenanceServlet?action=edit&id=${maintenanceMap[cp.id]}"
                      style="text-decoration:none;padding:5px 10px">In Maintenance (#${maintenanceMap[cp.id]})</a>
                  </c:when>
                  <c:otherwise>
                    <form action="${ctx}/ComplaintServlet" method="post" style="display:inline">
                      <input type="hidden" name="action" value="sendToMaintenance">
                      <input type="hidden" name="id" value="${cp.id}">
                      <input type="hidden" name="cq" value="<c:out value='${param.cq}'/>">
                      <input type="hidden" name="filterStatus" value="<c:out value='${param.status}'/>">
                      <button type="submit" class="btn acc sm">+ Add to Maintenance</button>
                    </form>
                  </c:otherwise>
                </c:choose>
                <form action="${ctx}/ComplaintServlet" method="post" style="display:inline"
                  onsubmit="return confirm('Remove this complaint?')">
                  <input type="hidden" name="action" value="deleteComplaint"><input type="hidden" name="id"
                    value="${cp.id}">
                  <button type="submit" class="btn danger sm">Remove</button>
                </form>
              </div>
            </div>
          </c:forEach>
          <c:if test="${empty complaints}">
            <p class="muted">No complaints.</p>
          </c:if>
        </section>
        <%@ include file="/includes/adminFooter.jsp" %>