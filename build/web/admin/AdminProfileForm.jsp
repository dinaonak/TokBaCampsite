<%-- Boundary: Admin ProfileForm (AccountHandler) --%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Admin Profile"/>
<c:set var="active" value="UpdateProfile"/>
<c:set var="u" value="${sessionScope.user}"/>
<%@ include file="/includes/adminHeader.jsp" %>

<p class="muted">Account Settings</p>
<h1>Administrator Profile</h1>

<section class="card" style="max-width:640px">
  <div class="toolbar" style="margin-bottom:10px">
    <h3 class="grow">Admin Details</h3>
    <span class="badge active">Role: Admin</span>
  </div>
  <p class="muted" style="margin-bottom:14px">Manage your administrator contact and identity details.</p>

  <form id="profileForm" action="${ctx}/UpdateProfileServlet" method="post"
        onsubmit="return validateProfile() && confirmSubmit(this,'confirmSave')">
    <input type="hidden" name="userId" value="${u.userId}">
    <input type="hidden" name="profileContext" value="admin">

    <label for="fullName">Full Name <span class="req">*</span></label>
    <input type="text" id="fullName" name="fullName" value="<c:out value='${u.fullName}'/>">

    <label for="email">Admin Email <span class="req">*</span></label>
    <input type="email" id="email" name="email" value="<c:out value='${u.email}'/>">

    <div class="grid g2">
      <div>
        <label for="phone">Phone Number</label>
        <input type="tel" id="phone" name="phone" value="<c:out value='${u.phone}'/>">
      </div>
      <div>
        <label for="idNo">Identity/Passport No</label>
        <input type="text" id="idNo" name="idNo" value="<c:out value='${u.idNo}'/>">
      </div>
    </div>

    <div class="btn-row">
      <a class="btn ghost" href="${ctx}/admin/AdminPasswordForm.jsp">Change Password</a>
      <a class="btn ghost" href="${ctx}/admin/AdminDashboard.jsp">Cancel</a>
      <button type="submit" class="btn acc">Save Changes</button>
    </div>
  </form>
</section>

<div class="modal" id="confirmSave">
  <div class="box">
    <h3>Save Admin Profile</h3>
    <p>Are you sure you want to update your administrator profile?</p>
    <div class="btn-row">
      <button type="button" class="btn ghost" onclick="closeModal('confirmSave')">Cancel</button>
      <button type="button" class="btn acc" onclick="doConfirmedSubmit('confirmSave')">Yes, Save</button>
    </div>
  </div>
</div>

<script>
function validateProfile() {
  var f = function (id) { return document.getElementById(id).value.trim(); };
  if (!f('fullName')) { toast('Please enter your full name.'); return false; }
  if (!V.email(f('email'))) { toast('Invalid email format.'); return false; }
  if (f('phone') && !V.phone(f('phone'))) { toast('Invalid phone number – only digits, +, -, spaces allowed.'); return false; }
  if (f('idNo') && !V.idNo(f('idNo'))) { toast('Invalid IC/Passport – only numbers, letters, and dashes allowed.'); return false; }
  return true;
}
</script>
<%@ include file="/includes/adminFooter.jsp" %>
