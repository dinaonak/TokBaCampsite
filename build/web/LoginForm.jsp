<%-- UCD101 Login Account – Admin, Customer, Staff (one Sign In form) --%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Sign In"/>
<c:set var="active" value=""/>
<%@ include file="/includes/header.jsp" %>

<div class="card narrow">
  <h2>Sign In</h2>

  <form id="loginForm" action="${ctx}/LoginServlet" method="post" onsubmit="return validateLogin()">
    <label for="email">Email Address</label>
    <input type="email" id="email" name="email" value="<c:out value='${param.email}'/>" placeholder="you@example.com">

    <label for="password">Password</label>
    <div class="pw-wrap">
      <input type="password" id="password" name="password" placeholder="••••••••••••••">
      <button type="button" onclick="togglePw('password')" aria-label="Show password">👁</button>
    </div>
    <p class="hint">Password must be at least 8 characters long.</p>

    <button type="submit" class="btn block">Sign In</button>
  </form>

  <p class="muted" style="text-align:center;margin-top:14px">
    No account yet? <a href="${ctx}/RegisterForm.jsp">Register</a>
  </p>
</div>

<script>
function validateLogin() {
  var e = document.getElementById('email').value.trim();
  var p = document.getElementById('password').value;
  if (!e || !p) { toast('Please enter email and password.'); return false; }           // E1
  if (p.length < 8) { toast('Password must be at least 8 characters long.'); return false; }
  return true;
}
</script>
<%@ include file="/includes/footer.jsp" %>
