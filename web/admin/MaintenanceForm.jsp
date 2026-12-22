<%-- Boundary: MaintenanceForm (MaintenanceHandler) --%>
  <%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="dt" uri="/WEB-INF/dateutil.tld" %>
      <c:set var="pageTitle" value="Maintenance" />
      <c:set var="active" value="Maintenance" />
      <%@ include file="/includes/adminHeader.jsp" %>
        <c:set var="t" value="${task}" />

        <h1>Maintenance Tasks</h1>

        <section class="card" style="max-width:720px">
          <h3>${empty t ? 'Add Maintenance Task' : 'Edit Maintenance Task'}</h3>
          <form action="${ctx}/MaintenanceServlet" method="post" onsubmit="return validateTask()">
            <input type="hidden" name="action" value="${empty t ? 'add' : 'update'}">
            <input type="hidden" name="id" value="${t.id}">

            <div class="grid g3">
              <div><label for="category">Category <span class="req">*</span></label>
                <select id="category" name="category">
                  <option value="Environment" ${t.category=='Environment' || t.category=='General Environment'
                    ? 'selected' : '' }>Environment</option>
                  <option value="Infrastructure" ${t.category=='Infrastructure' ||
                    t.category=='Specific Infrastructure Repair' ? 'selected' : '' }>Infrastructure</option>
                  <option value="Safety" ${t.category=='Safety' || t.category=='Safety Mitigation Hazards' ? 'selected'
                    : '' }>Safety</option>
                </select>
              </div>
              <div><label for="priority">Priority <span class="req">*</span></label>
                <select id="priority" name="priority">
                  <option value="Low" ${t.priority=='Low' ? 'selected' : '' }>Low</option>
                  <option value="Medium" ${t.priority=='Medium' ? 'selected' : '' }>Medium</option>
                  <option value="High" ${t.priority=='High' ? 'selected' : '' }>High</option>
                </select>
              </div>
              <div><label for="targetDate">Target Date <span class="req">*</span></label>
                <input type="date" id="targetDate" name="targetDate" value="${t.targetDate}">
              </div>
            </div>
            <label for="description">Description <span class="req">*</span></label>
            <textarea id="description" name="description" rows="2"
              placeholder="Specify maintenance instructions..."><c:out value="${t.description}"/></textarea>
            <div class="btn-row">
              <c:if test="${not empty t}"><a class="btn ghost" href="${ctx}/admin/MaintenanceForm.jsp">Cancel Edit</a>
              </c:if>
              <button type="submit" class="btn acc">Save Maintenance Task</button>
            </div>
          </form>
        </section>

        <section class="card">
          <h3>All Tasks</h3>
          <form class="toolbar" method="get" action="${ctx}/MaintenanceServlet">
            <input type="search" class="grow" name="q" value="<c:out value='${param.q}'/>" placeholder="Search..."
              oninput="filterTable(this,'mtTable')">
            <select name="priority" style="max-width:160px" onchange="this.form.submit()">
              <option value="">All Priorities</option>
              <c:forTokens items="Low,Medium,High" delims="," var="p">
                <option ${param.priority==p ? 'selected' : '' }>${p}</option>
              </c:forTokens>
            </select>
            <select name="category" style="max-width:190px" onchange="this.form.submit()">
              <option value="">All Categories</option>
              <option value="Environment" ${param.category=='Environment' ? 'selected' : '' }>Environment</option>
              <option value="Infrastructure" ${param.category=='Infrastructure' ? 'selected' : '' }>Infrastructure
              </option>
              <option value="Safety" ${param.category=='Safety' ? 'selected' : '' }>Safety</option>
            </select>
            <select name="status" style="max-width:160px" onchange="this.form.submit()">
              <option value="">All Statuses</option>
              <c:forTokens items="Pending,In Progress,Completed" delims="," var="s">
                <option ${param.status==s ? 'selected' : '' }>${s}</option>
              </c:forTokens>
            </select>
          </form>

          <div class="table-wrap">
            <table id="mtTable">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Category</th>
                  <th>Priority</th>
                  <th>Target Date</th>
                  <th>Description</th>
                  <th>Status</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                <c:forEach var="mt" items="${tasks}">
                  <tr>
                    <td>${mt.id}</td>
                    <td>${mt.category}</td>
                    <td><span class="badge ${mt.priority.toLowerCase()}">${mt.priority}</span></td>
                    <td>${dt:fmt(mt.targetDate)}</td>
                    <td>
                      <c:out value="${mt.description}" />
                    </td>
                    <td><span class="badge ${mt.status.replace(' ','').toLowerCase()}">${mt.status}</span></td>
                    <td>
                      <a class="btn ghost sm" href="${ctx}/MaintenanceServlet?action=edit&id=${mt.id}">Edit</a>
                      <form action="${ctx}/MaintenanceServlet" method="post" style="display:inline"
                        onsubmit="return confirmSubmit(this,'confirmDelete')">
                        <input type="hidden" name="action" value="delete"><input type="hidden" name="id"
                          value="${mt.id}">
                        <button class="btn danger sm">Delete</button>
                      </form>
                    </td>
                  </tr>
                </c:forEach>
                <c:if test="${empty tasks}">
                  <tr>
                    <td colspan="7" class="muted">No maintenance tasks.</td>
                  </tr>
                </c:if>
              </tbody>
            </table>
          </div>
        </section>

        <div class="modal" id="confirmDelete">
          <div class="box">
            <h3>Confirm</h3>
            <p>Are you sure you want to delete this maintenance task?</p>
            <div class="btn-row">
              <button type="button" class="btn ghost" onclick="closeModal('confirmDelete')">Cancel</button>
              <button type="button" class="btn danger" onclick="doConfirmedSubmit('confirmDelete')">OK</button>
            </div>
          </div>
        </div>

        <script>
          function validateTask() {
            if (!document.getElementById('description').value.trim() || !document.getElementById('targetDate').value) {
              toast('Parameter bounds specification missing. Complete technical text matrix logs.'); return false;
            }
            return true;
          }
        </script>
        <%@ include file="/includes/adminFooter.jsp" %>