<%-- Boundary: UpdateMaintenance (MaintenanceHandler) --%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="dt" uri="/WEB-INF/dateutil.tld" %>
<c:set var="pageTitle" value="Update Maintenance"/>
<c:set var="active" value="Maintenance"/>
<%@ include file="/includes/staffHeader.jsp" %>

<div class="card narrow" style="max-width:600px">
  <h2>Task #${task.id}</h2>
  <div class="summary">
    <p><span>Priority</span><b><span class="badge ${task.priority.toLowerCase()}">${task.priority}</span></b></p>
    <p><span>Category</span><b><c:out value="${task.category}"/></b></p>
    <p><span>Target Date</span><b>${dt:fmt(task.targetDate)}</b></p>
    <p><span>Current Status</span><b><span class="badge ${task.status.replace(' ','').toLowerCase()}">${task.status}</span></b></p>
  </div>
  <p style="margin-top:12px"><c:out value="${task.description}"/></p>

  <form action="${ctx}/StaffMaintenanceServlet" method="post">
    <input type="hidden" name="action" value="updateStatus">
    <input type="hidden" name="id" value="${task.id}">
    <label for="status">Update Status</label>
    <select id="status" name="status">
      <c:forTokens items="Pending,In Progress,Completed" delims="," var="s"><option ${task.status == s ? 'selected' : ''}>${s}</option></c:forTokens>
    </select>
    <label for="remarks">Remarks (optional)</label>
    <textarea id="remarks" name="remarks" placeholder="e.g. Replaced two broken planks"></textarea>
    <div class="btn-row">
      <a class="btn ghost" href="${ctx}/staff/ReceiveMaintenanceForm.jsp">Back</a>
      <button type="submit" class="btn">Save Status</button>
    </div>
  </form>

  <c:if test="${not empty task.history}">
    <h3 style="margin-top:18px">Status Log</h3>
    <ul class="muted">
      <c:forEach var="h" items="${task.history}"><li>${dt:fmt(h.date)} — ${h.status} by <c:out value="${h.staffName}"/> <c:if test="${not empty h.remarks}">(${h.remarks})</c:if></li></c:forEach>
    </ul>
  </c:if>
</div>
<%@ include file="/includes/adminFooter.jsp" %>
