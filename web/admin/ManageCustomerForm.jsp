<%-- Boundary: ManageCustomer (AccountHandler) --%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Manage Customer"/>
<c:set var="active" value="Customers"/>
<%@ include file="/includes/adminHeader.jsp" %>
<c:set var="cu" value="${customer}"/>

<h1>Manage Customers</h1>

<section class="card" style="max-width:640px">
  <h3>${empty cu ? 'Add New Customer' : 'Edit Customer'}</h3>
  <form action="${ctx}/CustomerServlet" method="post" onsubmit="return validateCustomer() && confirmSubmit(this,'confirmSave')">
    <input type="hidden" name="action" value="${empty cu ? 'add' : 'update'}">
    <input type="hidden" name="userId" value="${cu.userId}">

    <div class="grid g2">
      <div><label for="fullName">Full Name <span class="req">*</span></label>
        <input type="text" id="fullName" name="fullName" value="<c:out value='${cu.fullName}'/>"></div>
      <div><label for="email">Email <span class="req">*</span></label>
        <input type="email" id="email" name="email" value="<c:out value='${cu.email}'/>"></div>
      <div><label for="phone">Phone</label>
        <input type="tel" id="phone" name="phone" value="<c:out value='${cu.phone}'/>"></div>
      <div><label for="idNo">Identity/Passport No</label>
        <input type="text" id="idNo" name="idNo" value="<c:out value='${cu.idNo}'/>"></div>
    </div>
    <div class="btn-row">
      <c:if test="${not empty cu}"><a class="btn ghost" href="${ctx}/admin/ManageCustomerForm.jsp">Cancel Edit</a></c:if>
      <button type="submit" class="btn">Save Changes</button>
    </div>
  </form>
</section>

<section class="card">
  <h3>All Accounts</h3>
  <form class="toolbar" method="get" action="${ctx}/CustomerServlet">
    <input type="search" class="grow" name="q" value="<c:out value='${param.q}'/>" placeholder="Search..." oninput="filterTable(this,'custTable')">
  </form>
  <div class="table-wrap">
    <table id="custTable">
      <thead><tr><th>User ID</th><th>Full Name</th><th>Email</th><th>Phone</th><th>IC/Passport</th><th>Role</th><th>Actions</th></tr></thead>
      <tbody>
        <c:forEach var="cItem" items="${customers}">
          <tr>
            <td>${cItem.userId}</td><td><c:out value="${cItem.fullName}"/></td><td><c:out value="${cItem.email}"/></td>
            <td><c:out value="${cItem.phone}"/></td><td><c:out value="${cItem.idNo}"/></td><td>${cItem.role}</td>
            <td>
              <a class="btn ghost sm" href="${ctx}/CustomerServlet?action=edit&userId=${cItem.userId}">Edit</a>
              <form action="${ctx}/CustomerServlet" method="post" style="display:inline" onsubmit="return confirmSubmit(this,'confirmDelete')">
                <input type="hidden" name="action" value="delete"><input type="hidden" name="userId" value="${cItem.userId}">
                <button class="btn danger sm">Delete</button>
              </form>
            </td>
          </tr>
        </c:forEach>
        <c:if test="${empty customers}"><tr><td colspan="7" class="muted">No customers found.</td></tr></c:if>
      </tbody>
    </table>
  </div>
</section>

<div class="modal" id="confirmSave">
  <div class="box">
    <h3>Save Changes</h3>
    <p>Are you sure you want to apply these changes to the customer profile?</p>
    <div class="btn-row">
      <button type="button" class="btn ghost" onclick="closeModal('confirmSave')">Cancel</button>
      <button type="button" class="btn" onclick="doConfirmedSubmit('confirmSave')">Yes, Save</button>
    </div>
  </div>
</div>

<div class="modal" id="confirmDelete">
  <div class="box">
    <h3>Confirm</h3>
    <p>Are you sure you want to delete this customer?</p>
    <div class="btn-row">
      <button type="button" class="btn ghost" onclick="closeModal('confirmDelete')">Cancel</button>
      <button type="button" class="btn danger" onclick="doConfirmedSubmit('confirmDelete')">OK</button>
    </div>
  </div>
</div>

<script>
function validateCustomer() {
  var f = id => { var e = document.getElementById(id); return e ? e.value.trim() : null; };
  if (!f('fullName')) { toast('Please enter the full name.'); return false; }
  if (!V.email(f('email'))) { toast('Invalid email format.'); return false; }
  if (f('phone') && !V.phone(f('phone'))) { toast('Invalid phone number – only digits, +, -, spaces allowed.'); return false; }
  if (f('idNo') && !V.idNo(f('idNo'))) { toast('Invalid IC/Passport – only numbers, letters, and dashes allowed.'); return false; }
  return true;
}
</script>
<%@ include file="/includes/adminFooter.jsp" %>
