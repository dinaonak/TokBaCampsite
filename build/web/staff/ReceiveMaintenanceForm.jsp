<%-- Boundary: ReceiveMaintenance (MaintenanceHandler) --%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="dt" uri="/WEB-INF/dateutil.tld" %>
<c:set var="pageTitle" value="Receive Maintenance"/>
<c:set var="active" value="Maintenance"/>
<%@ include file="/includes/staffHeader.jsp" %>

<h1>Maintenance Reminders</h1>
<section class="card">
    <form class="toolbar" method="get" action="${ctx}/StaffMaintenanceServlet">
      <input type="search" class="grow" name="q" value="<c:out value='${param.q}'/>"
             placeholder="Search maintenance tasks..." oninput="filterTable(this,'staffMtTable')">
      <select name="priority" style="width:auto;max-width:160px" onchange="this.form.submit()"><option value="">Priority</option>
        <c:forTokens items="High,Medium,Low" delims="," var="p"><option ${param.priority == p ? 'selected' : ''}>${p}</option></c:forTokens></select>
      <select name="category" style="width:auto;max-width:190px" onchange="this.form.submit()"><option value="">Category</option>
        <option value="Environment" ${param.category == 'Environment' ? 'selected' : ''}>Environment</option>
        <option value="Infrastructure" ${param.category == 'Infrastructure' ? 'selected' : ''}>Infrastructure</option>
        <option value="Safety" ${param.category == 'Safety' ? 'selected' : ''}>Safety</option></select>
      <select name="status" style="width:auto;max-width:170px" onchange="this.form.submit()"><option value="">Status</option>
        <c:forTokens items="Pending,In Progress,Completed" delims="," var="s"><option ${param.status == s ? 'selected' : ''}>${s}</option></c:forTokens></select>
    </form>

    <div class="table-wrap">
      <table id="staffMtTable">
        <thead><tr><th>ID</th><th>Category</th><th>Priority</th><th>Date</th><th>Description</th><th>Status</th><th>Actions</th></tr></thead>
        <tbody>
          <c:forEach var="r" items="${reminders}">
            <tr class="clickable" onclick="location='${ctx}/StaffMaintenanceServlet?action=view&id=${r.id}'">
              <td>${r.id}</td><td>${r.category}</td><td><span class="badge ${r.priority.toLowerCase()}">${r.priority}</span></td>
              <td>${dt:fmt(r.targetDate)}</td><td><c:out value="${r.description}"/></td>
              <td><span class="badge ${r.status.replace(' ','').toLowerCase()}">${r.status}</span></td>
              <td onclick="event.stopPropagation()" style="white-space:nowrap">
                <form action="${ctx}/StaffMaintenanceServlet" method="post" style="display:inline-flex;gap:6px;align-items:center">
                  <input type="hidden" name="action" value="updateStatus">
                  <input type="hidden" name="returnTo" value="list">
                  <input type="hidden" name="id" value="${r.id}">
                  <input type="hidden" name="filterQ" value="<c:out value='${param.q}'/>">
                  <input type="hidden" name="filterPriority" value="<c:out value='${param.priority}'/>">
                  <input type="hidden" name="filterCategory" value="<c:out value='${param.category}'/>">
                  <input type="hidden" name="filterStatus" value="<c:out value='${param.status}'/>">
                  <select name="status" style="width:auto;padding:4px 8px;font-size:13px">
                    <c:forTokens items="Pending,In Progress,Completed" delims="," var="s">
                      <option value="${s}" ${r.status == s ? 'selected' : ''}>${s}</option>
                    </c:forTokens>
                  </select>
                  <button type="submit" class="btn ok sm">Update Status</button>
                </form>
                <a class="btn ghost sm" href="${ctx}/StaffMaintenanceServlet?action=view&id=${r.id}">Details</a>
              </td>
            </tr>
          </c:forEach>
          <c:if test="${empty reminders}"><tr><td colspan="7" class="muted">No maintenance reminders assigned.</td></tr></c:if>
        </tbody>
      </table>
    </div>
    <p class="muted">Use the Update Status button in the Actions column, or click Details to add remarks and view the status log.</p>
  </section>
<%@ include file="/includes/adminFooter.jsp" %>
