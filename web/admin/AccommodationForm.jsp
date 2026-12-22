<%-- Boundary: AccommodationForm (AccommodationUtilityHandler) --%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%
  if (request.getAttribute("allAccommodations") == null) {
    request.setAttribute("allAccommodations", new dao.AccommodationDA().findAll());
  }
  if (request.getAttribute("accommodations") == null) {
    request.setAttribute("accommodations", request.getAttribute("allAccommodations"));
  }
  if (request.getAttribute("utilities") == null) {
    request.setAttribute("utilities", new dao.UtilityDA().findAll());
  }
%>
<c:set var="pageTitle" value="Accommodations & Utilities"/>
<c:set var="active" value="Accommodations"/>
<%@ include file="/includes/adminHeader.jsp" %>
<c:set var="a" value="${accommodation}"/>
<style>
  .admin-map-wrap{position:relative;width:100%;border:1.5px solid #9aa0a6;border-radius:10px;overflow:hidden;cursor:crosshair;background:#f5e4c3;margin-top:6px}
  .admin-map-wrap img{display:block;width:100%;height:auto;user-select:none;-webkit-user-drag:none}
  .admin-map-existing{position:absolute;transform:translate(-50%,-50%);padding:2px 8px;border-radius:5px;background:#9ca3af;border:1px solid #6b7280;color:#fff;font-size:11px;font-weight:700;pointer-events:none;white-space:nowrap;opacity:.92}
  .admin-map-target{position:absolute;transform:translate(-50%,-50%);padding:3px 9px;border-radius:999px;background:#111827;border:2px solid #fff;color:#fff;font-size:11px;font-weight:800;pointer-events:none;white-space:nowrap;box-shadow:0 2px 8px rgba(0,0,0,.35)}
</style>

<p class="muted" style="letter-spacing:.08em;font-weight:700">MANAGE</p>
<h1>Accommodations &amp; Utilities</h1>

<section class="card">
  <form class="toolbar" method="get" action="${ctx}/AccommodationServlet">
    <input type="search" class="grow" name="q" value="<c:out value='${param.q}'/>" placeholder="Search..." oninput="filterTable(this,'accTable');filterTable(this,'utilTable')">
    <select name="type" onchange="this.form.submit()" style="max-width:190px">
      <option value="">All Types</option>
      <option value="Plot" ${param.type == 'Plot' ? 'selected' : ''}>Plot</option>
      <option value="Hall" ${param.type == 'Hall' ? 'selected' : ''}>Hall</option>
      <option value="Utility" ${param.type == 'Utility' ? 'selected' : ''}>Utilities</option>
    </select>
    <button type="button" class="btn acc" onclick="openAddAcc()">Add Accommodation</button>
    <a class="btn acc" href="${ctx}/admin/UtilityForm.jsp">Add Utility</a>
  </form>

  <c:if test="${param.type != 'Utility'}">
    <h3 class="muted" style="margin:6px 0 10px;letter-spacing:.06em">ALL ACCOMMODATIONS</h3>
    <div class="table-wrap">
      <table id="accTable">
        <thead><tr><th>ID</th><th>Name</th><th>Type</th><th>Pax</th><th>Price</th><th>Status</th><th>Actions</th></tr></thead>
        <tbody>
          <c:forEach var="acc" items="${accommodations}">
            <tr>
              <td>ACC-<fmt:formatNumber value="${acc.id}" pattern="000"/></td>
              <td><c:out value="${acc.name}"/></td>
              <td><c:out value="${acc.type}"/></td>
              <td>${acc.capacity}</td>
              <td>RM <fmt:formatNumber value="${acc.price}" minFractionDigits="2" maxFractionDigits="2"/></td>
              <td><span class="badge ${acc.status == 'Active' ? 'active' : 'pending'}">${acc.status}</span></td>
              <td>
                <a class="btn ghost sm" href="${ctx}/AccommodationServlet?action=edit&id=${acc.id}">Edit</a>
                <form action="${ctx}/AccommodationServlet" method="post" style="display:inline" onsubmit="return confirmSubmit(this,'confirmDelete')">
                  <input type="hidden" name="action" value="delete"><input type="hidden" name="id" value="${acc.id}">
                  <button class="btn danger sm">Delete</button>
                </form>
              </td>
            </tr>
          </c:forEach>
          <c:if test="${empty accommodations}"><tr><td colspan="7" class="muted">No accommodations found.</td></tr></c:if>
        </tbody>
      </table>
    </div>
  </c:if>
</section>

<c:if test="${empty param.type || param.type == 'Utility'}">
  <section class="card">
    <div class="toolbar">
      <h3 class="muted grow" style="letter-spacing:.06em">ALL UTILITIES</h3>
      <a class="btn acc sm" href="${ctx}/admin/UtilityForm.jsp">+ Add Utility</a>
    </div>
    <div class="table-wrap">
      <table id="utilTable">
        <thead><tr><th>ID</th><th>Name</th><th>Fee</th><th>Notes</th><th>Status</th><th>Actions</th></tr></thead>
        <tbody>
          <c:forEach var="ut" items="${utilities}">
            <tr>
              <td>UTL-<fmt:formatNumber value="${ut.id}" pattern="000"/></td>
              <td><c:out value="${ut.name}"/></td>
              <td>RM <fmt:formatNumber value="${ut.fee}" minFractionDigits="2" maxFractionDigits="2"/></td>
              <td><c:out value="${ut.notes}"/></td>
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
</c:if>

<!-- Add / Edit Accommodation Modal with Interactive Map Placement -->
<div class="modal ${not empty a ? 'open' : ''}" id="accModal">
  <div class="box wide">
    <h2 id="accModalTitle">${empty a ? 'Add Accommodation' : 'Edit Accommodation'}</h2>
    <form id="accForm" action="${ctx}/AccommodationServlet" method="post" onsubmit="return validateAcc()">
      <input type="hidden" name="action" id="accAction" value="${empty a ? 'add' : 'update'}">
      <input type="hidden" name="id" id="accId" value="${empty a ? 0 : a.id}">
      <input type="hidden" name="mapX" id="mapX" value="${empty a ? '' : a.mapXPosition}">
      <input type="hidden" name="mapY" id="mapY" value="${empty a ? '' : a.mapYPosition}">

      <label for="accName">Name <span class="req">*</span></label>
      <input type="text" id="accName" name="name" value="<c:out value='${a.name}'/>" placeholder="e.g. Plot 21" oninput="updatePosLabel()">

      <label for="accType">Type <span class="req">*</span></label>
      <select id="accType" name="type">
        <c:forTokens items="Plot,Hall" delims="," var="t">
          <option ${a.type == t ? 'selected' : ''}>${t}</option>
        </c:forTokens>
      </select>

      <label>Map Position <span class="req">*</span></label>
      <p class="hint" id="mapHint" style="margin:0">
        ${empty a ? 'Click on the map to place this accommodation. Existing ones are gray.' : 'Click on the map to move this accommodation. Existing ones are gray.'}
      </p>
      <div class="admin-map-wrap" id="adminMap" onclick="placeOnMap(event)">
        <img src="${ctx}/images/campsite-map.jpg" alt="Campsite Map">
        <c:forEach var="ex" items="${allAccommodations}">
          <c:if test="${empty a || ex.id != a.id}">
            <span class="admin-map-existing" style="left:${ex.mapXPosition}%;top:${ex.mapYPosition}%"><c:out value="${ex.name}"/></span>
          </c:if>
        </c:forEach>
        <span class="admin-map-target" id="targetPin"
              style="left:${empty a ? 50 : a.mapXPosition}%;top:${empty a ? 50 : a.mapYPosition}%;display:${empty a ? 'none' : 'inline-block'}">
          ${empty a ? '+ NEW' : a.name}
        </span>
      </div>
      <p class="hint" id="posSelected">
        <c:choose>
          <c:when test="${not empty a}">Position selected: <c:out value="${a.name}"/> (${a.mapXPosition}%, ${a.mapYPosition}%)</c:when>
          <c:otherwise>Position selected: None (click on map)</c:otherwise>
        </c:choose>
      </p>

      <div class="grid g2">
        <div><label for="accCapacity">Capacity (pax) <span class="req">*</span></label>
          <input type="number" id="accCapacity" name="capacity" min="1" value="${empty a ? 4 : a.capacity}"></div>
        <div><label for="accPrice">Price per night (RM) <span class="req">*</span></label>
          <input type="number" id="accPrice" name="price" min="0" step="0.01" value="${empty a ? '65.00' : a.price}"></div>
      </div>

      <label for="accStatus">Status</label>
      <select id="accStatus" name="status">
        <c:forTokens items="Active,Inactive" delims="," var="s">
          <option ${a.status == s ? 'selected' : ''}>${s}</option>
        </c:forTokens>
      </select>

      <div class="btn-row">
        <a class="btn ghost" href="${ctx}/admin/ManageAccommodationUtilityForm.jsp" onclick="closeAccModal(event)">Cancel</a>
        <button type="submit" class="btn">Save</button>
      </div>
    </form>
  </div>
</div>

<div class="modal" id="confirmDelete">
  <div class="box">
    <h3>Confirm</h3>
    <p>Are you sure you want to delete this record?</p>
    <div class="btn-row">
      <button type="button" class="btn ghost" onclick="closeModal('confirmDelete')">Cancel</button>
      <button type="button" class="btn danger" onclick="doConfirmedSubmit('confirmDelete')">Yes, Delete</button>
    </div>
  </div>
</div>

<script>
var isEditing = ${not empty a};
function openAddAcc() {
  isEditing = false;
  document.getElementById('accModalTitle').textContent = 'Add Accommodation';
  document.getElementById('accAction').value = 'add';
  document.getElementById('accId').value = '0';
  document.getElementById('accName').value = '';
  document.getElementById('accType').value = 'Plot';
  document.getElementById('accCapacity').value = '4';
  document.getElementById('accPrice').value = '65.00';
  document.getElementById('accStatus').value = 'Active';
  document.getElementById('mapX').value = '';
  document.getElementById('mapY').value = '';
  document.getElementById('mapHint').textContent = 'Click on the map to place this accommodation. Existing ones are gray.';
  var pin = document.getElementById('targetPin');
  pin.style.display = 'none';
  pin.textContent = '+ NEW';
  document.getElementById('posSelected').textContent = 'Position selected: None (click on map)';
  openModal('accModal');
}
function closeAccModal(e) {
  if (!isEditing) {
    e.preventDefault();
    closeModal('accModal');
  }
}
function placeOnMap(e) {
  var box = document.getElementById('adminMap').getBoundingClientRect();
  var x = Math.max(3, Math.min(97, ((e.clientX - box.left) / box.width) * 100));
  var y = Math.max(5, Math.min(95, ((e.clientY - box.top) / box.height) * 100));
  x = Math.round(x * 10) / 10;
  y = Math.round(y * 10) / 10;
  document.getElementById('mapX').value = x;
  document.getElementById('mapY').value = y;
  var pin = document.getElementById('targetPin');
  pin.style.left = x + '%';
  pin.style.top = y + '%';
  pin.style.display = 'inline-block';
  updatePosLabel();
}
function updatePosLabel() {
  var x = document.getElementById('mapX').value;
  var y = document.getElementById('mapY').value;
  var name = document.getElementById('accName').value.trim();
  var pin = document.getElementById('targetPin');
  pin.textContent = isEditing && name ? name : '+ NEW';
  if (x && y) {
    document.getElementById('posSelected').textContent = 'Position selected: ' + (name || 'New Plot') + ' (' + x + '%, ' + y + '%)';
  }
}
function validateAcc() {
  var n = document.getElementById('accName').value.trim(),
      c = parseInt(document.getElementById('accCapacity').value),
      p = parseFloat(document.getElementById('accPrice').value),
      mx = document.getElementById('mapX').value,
      my = document.getElementById('mapY').value;
  if (!n || !(c > 0) || !(p > 0) || !mx || !my) {
    toast('Please enter Name, click a Map Position, Capacity (>0), and Price (>0).'); return false;
  }
  return true;
}
</script>
<%@ include file="/includes/adminFooter.jsp" %>