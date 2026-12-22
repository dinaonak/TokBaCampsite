<%-- Boundary: Admin PasswordForm (AccountHandler) --%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Admin Change Password"/>
<c:set var="active" value="UpdateProfile"/>
<c:set var="u" value="${sessionScope.user}"/>
<%@ include file="/includes/adminHeader.jsp" %>

<p class="muted">Account Settings</p>
<h1>Change Administrator Password</h1>

<section class="card" style="max-width:520px">
  <form id="passwordForm" action="${ctx}/PasswordServlet" method="post" onsubmit="return validatePassword()">
    <input type="hidden" name="userId" value="${u.userId}">
    <input type="hidden" name="profileContext" value="admin">

    <label for="currentPassword">Current Password <span class="req">*</span></label>
    <div class="pw-wrap">
      <input type="password" id="currentPassword" name="currentPassword" placeholder="••••••••">
      <button type="button" onclick="togglePw('currentPassword')" aria-label="Show password">👁</button>
    </div>

    <label for="newPassword">New Password <span class="req">*</span></label>
    <div class="pw-wrap">
      <input type="password" id="newPassword" name="newPassword" placeholder="••••••••">
      <button type="button" onclick="togglePw('newPassword')" aria-label="Show password">👁</button>
    </div>
    <p class="hint">Password must be at least 8 characters long.</p>

    <label for="confirmPassword">Confirm New Password <span class="req">*</span></label>
    <div class="pw-wrap">
      <input type="password" id="confirmPassword" name="confirmPassword" placeholder="••••••••">
      <button type="button" onclick="togglePw('confirmPassword')" aria-label="Show password">👁</button>
    </div>

    <div class="btn-row">
      <a class="btn ghost" href="${ctx}/admin/AdminProfileForm.jsp">Back to Profile</a>
      <button type="submit" class="btn acc">Update Password</button>
    </div>
  </form>
</section>

<script>
function validatePassword() {
  var c = document.getElementById('currentPassword').value;
  var n = document.getElementById('newPassword').value;
  var k = document.getElementById('confirmPassword').value;
  if (!c || !n || !k) { toast('Please fill in all password fields.'); return false; }
  if (n.length < 8) { toast('New password must be at least 8 characters long.'); return false; }
  if (n !== k) { toast('New password and confirmation do not match.'); return false; }
  return true;
}
</script>
<%@ include file="/includes/adminFooter.jsp" %>
