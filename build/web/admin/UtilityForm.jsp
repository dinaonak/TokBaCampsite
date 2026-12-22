<%-- Boundary: UtilityForm (AccommodationUtilityHandler) --%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Utilities"/>
<c:set var="active" value="Accommodations"/>
<%@ include file="/includes/adminHeader.jsp" %>
<c:set var="u" value="${utility}"/>

<div class="toolbar">
  <h1 class="grow">Utilities &amp; Add-ons</h1>
  <a class="btn ghost" href="${ctx}/admin/ManageAccommodationUtilityForm.jsp">&larr; Back to Accommodations</a>
</div>

<section class="card" style="max-width:720px">
  <h3>${empty u ? 'Add Utility' : 'Edit Utility'}</h3>
  <form action="${ctx}/UtilityServlet" method="post" onsubmit="return validateUtil()">
    <input type="hidden" name="action" value="${empty u ? 'add' : 'update'}">
    <input type="hidden" name="id" value="${u.id}">

    <div class="grid g2">
      <div><label for="name">Name <span class="req">*</span></label>
        <input type="text" id="name" name="name" value="<c:out value='${u.name}'/>"></div>
      <div><label for="fee">Fee (RM) <span class="req">*</span></label>
        <input type="number" id="fee" name="fee" min="0" step="0.01" value="${u.fee}"></div>
    </div>
    <label for="notes">Notes</label>
    <textarea id="notes" name="notes" rows="2"><c:out value="${u.notes}"/></textarea>
    <label class="check"><input type="checkbox" name="active" value="true" ${empty u || u.active ? 'checked' : ''}> Is Active</label>
    <div class="btn-row">
      <c:if test="${not empty u}"><a class="btn ghost" href="${ctx}/admin/UtilityForm.jsp">Cancel Edit</a></c:if>
      <button type="submit" class="btn acc">Save</button>
    </div>
  </form>
</section>

<section class="card">
  <h3>All Utilities</h3>
  <div class="table-wrap">
    <table>
      <thead><tr><th>ID</th><th>Name</th><th>Fee</th><th>Notes</th><th>Status</th><th>Actions</th></tr></thead>
      <tbody>
        <c:forEach var="ut" items="${utilities}">
          <tr>
            <td>${ut.id}</td><td><c:out value="${ut.name}"/></td><td>RM ${ut.fee}</td><td><c:out value="${ut.notes}"/></td>
            <td><span class="badge ${ut.active ? 'active' : 'pending'}">${ut.active ? 'Active' : 'Inactive'}</span></td>
            <td>
              <a class="btn ghost sm" href="${ctx}/UtilityServlet?action=edit&id=${ut.id}">Edit</a>
              <form action="${ctx}/UtilityServlet" method="post" style="display:inline" onsubmit="return confirmSubmit(this,'confirmDelete')">
                <input type="hidden" name="action" value="delete"><input type="hidden" name="id" value="${ut.id}">
                <button class="btn danger sm">Delete</button>
              </form>
            </td>
          </tr>
        </c:forEach>
        <c:if test="${empty utilities}"><tr><td colspan="6" class="muted">No utilities found.</td></tr></c:if>
      </tbody>
    </table>
  </div>
</section>

<div class="modal" id="confirmDelete">
  <div class="box">
    <h3>Confirm</h3>
    <p>Are you sure you want to delete this utility?</p>
    <div class="btn-row">
      <button type="button" class="btn ghost" onclick="closeModal('confirmDelete')">Cancel</button>
      <button type="button" class="btn danger" onclick="doConfirmedSubmit('confirmDelete')">Yes, Delete</button>
    </div>
  </div>
</div>

<script>
function validateUtil() {
  var n = document.getElementById('name').value.trim(), f = parseFloat(document.getElementById('fee').value);
  if (!n || isNaN(f) || f < 0) { toast('Input validation bounds error. Check price or asset text constraints.'); return false; }
  return true;
}
</script>
<%@ include file="/includes/adminFooter.jsp" %>