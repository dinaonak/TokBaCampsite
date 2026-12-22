<%-- Boundary: Camper ProfileForm (AccountHandler) --%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="u" value="${sessionScope.user}"/>
<c:if test="${u.role == 'Admin'}"><c:redirect url="/admin/AdminProfileForm.jsp"/></c:if>
<c:if test="${u.role == 'Staff'}"><c:redirect url="/staff/StaffProfileForm.jsp"/></c:if>
<c:set var="pageTitle" value="Update Profile"/>
<c:set var="active" value=""/>
<%@ include file="/includes/header.jsp" %>

<div class="card narrow">
  <h2>Camper Profile</h2>
  <p class="muted">Update your camper account information.</p>

  <form id="profileForm" action="${ctx}/UpdateProfileServlet" method="post"
        onsubmit="return validateProfile() && confirmSubmit(this,'confirmSave')">
    <input type="hidden" name="userId" value="${u.userId}">
    <input type="hidden" name="profileContext" value="customer">

    <label for="fullName">Full Name</label>
    <input type="text" id="fullName" name="fullName" value="<c:out value='${u.fullName}'/>">

    <label for="email">Email</label>
    <input type="email" id="email" name="email" value="<c:out value='${u.email}'/>">

    <label for="phone">Phone</label>
    <input type="tel" id="phone" name="phone" value="<c:out value='${u.phone}'/>">

    <label for="idNo">Identity/Passport No</label>
    <input type="text" id="idNo" name="idNo" value="<c:out value='${u.idNo}'/>">

    <div class="btn-row">
      <a class="btn ghost" href="${ctx}/PasswordForm.jsp">Change Password</a>
      <a class="btn ghost" href="${ctx}/index.jsp">Cancel</a>
      <button type="submit" class="btn">Save Changes</button>
    </div>
  </form>
</div>

<div class="modal" id="confirmSave">
  <div class="box">
    <h3>Save Changes</h3>
    <p>Are you sure you want to apply these changes to your camper profile?</p>
    <div class="btn-row">
      <button type="button" class="btn ghost" onclick="closeModal('confirmSave')">Cancel</button>
      <button type="button" class="btn" onclick="doConfirmedSubmit('confirmSave')">Yes, Save</button>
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
<%@ include file="/includes/footer.jsp" %>
