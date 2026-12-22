<%-- Register (Register button in the customer top bar)
     Fields match index.html "Register" modal: Full Name, Phone Number, IC Number / Passport, Email, Password --%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Register"/>
<c:set var="active" value=""/>
<%@ include file="/includes/header.jsp" %>
<div class="card narrow">
  <h2>Register</h2>
  <form action="${ctx}/RegisterServlet" method="post" onsubmit="return validateRegister()">
    <label for="fullName">Full Name <span class="req">*</span></label>
    <input type="text" id="fullName" name="fullName" placeholder="e.g. Camper" value="<c:out value='${param.fullName}'/>">
    <label for="phone">Phone Number <span class="req">*</span></label>
    <input type="text" id="phone" name="phone" placeholder="e.g. +60123456789" value="<c:out value='${param.phone}'/>">
    <label for="idNo">IC Number / Passport</label>
    <input type="text" id="idNo" name="idNo" placeholder="e.g. 05100414XXXX" value="<c:out value='${param.idNo}'/>">
    <label for="email">Email Address <span class="req">*</span></label>
    <input type="email" id="email" name="email" placeholder="jamal.abdillah@uitm.edu.my" value="<c:out value='${param.email}'/>">
    <label for="password">Password <span class="req">*</span></label>
    <div class="pw-wrap">
      <input type="password" id="password" name="password" placeholder="••••••••••••••">
      <button type="button" onclick="togglePw('password')" aria-label="Show password">👁</button>
    </div>
    <p class="hint">Password must be at least 8 characters long.</p>
    <button type="submit" class="btn block">Register</button>
  </form>
  <p class="muted" style="text-align:center;margin-top:14px">Already have an account? <a href="${ctx}/LoginForm.jsp">Sign In</a></p>
</div>
<script>
function validateRegister() {
  var f = function (id) { return document.getElementById(id).value.trim(); };
  if (!f('fullName') || !f('phone') || !f('email') || !f('password')) { toast('Please fill in all required fields.'); return false; }
  if (!V.email(f('email'))) { toast('Invalid email format.'); return false; }
  if (!V.phone(f('phone'))) { toast('Invalid phone number – only digits, +, -, spaces allowed.'); return false; }
  if (f('idNo') && !V.idNo(f('idNo'))) { toast('Invalid IC/Passport – only numbers, letters, and dashes allowed.'); return false; }
  if (f('password').length < 8) { toast('Password must be at least 8 characters long.'); return false; }
  return true;
}
</script>
<%@ include file="/includes/footer.jsp" %>
