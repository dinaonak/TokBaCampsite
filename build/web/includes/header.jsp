<%-- Customer header / top bar. Usage in a page: <c:set var="pageTitle" value="Reservation" />
<c:set var="active" value="Reservation" />
<%@ include file="/includes/header.jsp" %>
  --%>
  <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
    <!DOCTYPE html>
    <html lang="en">

    <head>
      <meta charset="UTF-8">
      <meta name="viewport" content="width=device-width, initial-scale=1">
      <title>${pageTitle} | Tok' Ba Campsite</title>
      <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css?v=13">
      <script src="${pageContext.request.contextPath}/js/app.js?v=8"></script>
    </head>

    <body>
      <c:set var="ctx" value="${pageContext.request.contextPath}" />
      <header class="topbar">
        <a class="brand" href="${ctx}/index.jsp">
          <img class="brand-logo" src="${ctx}/images/tokba-logo.jpg" alt="Tok'Ba Campsite logo">
          <span>TOK' BA CAMPSITE</span>
        </a>
        <nav>
          <a href="${ctx}/index.jsp" class="${active == 'Home' ? 'on' : ''}">Home</a>
          <a href="${ctx}/ViewAnnouncementForm.jsp" class="${active == 'Announcements' ? 'on' : ''}">Announcements</a>
          <a href="${ctx}/ReservationForm.jsp" class="${active == 'Reservation' ? 'on' : ''}">Reservation</a>
          <a href="${ctx}/ViewReviewForm.jsp" class="${active == 'Reviews' ? 'on' : ''}">Ratings</a>
          <a href="${ctx}/ViewHistoryForm.jsp" class="${active == 'My Bookings' ? 'on' : ''}">My Bookings</a>
          <a href="${ctx}/ReviewForm.jsp" class="${active == 'Feedback' ? 'on' : ''}">Review &amp; Complaints</a>
        </nav>
        <div class="right">
          <c:choose>
            <c:when test="${not empty sessionScope.user}">
              <span>Welcome back, <b>
                  <c:out value="${sessionScope.user.fullName}" />
                </b></span>
              <a class="profile-icon" href="${ctx}/ProfileForm.jsp" title="Edit Profile">
                <c:out
                  value="${not empty sessionScope.user.fullName ? sessionScope.user.fullName.substring(0,1) : 'U'}" />
              </a>
              <a class="signin" href="${ctx}/LogoutServlet">LOGOUT</a>
            </c:when>
            <c:otherwise>
              <a class="signin" href="${ctx}/LoginForm.jsp">SIGN IN</a>
              <a class="register" href="${ctx}/RegisterForm.jsp">REGISTER</a>
            </c:otherwise>
          </c:choose>
        </div>
      </header>

      <%-- Server-side messages: servlets set request attribute "error" or "success" --%>
        <div id="toast-box">
          <c:if test="${not empty error}">
            <div class="toast err">
              <c:out value="${error}" />
            </div>
          </c:if>
          <c:if test="${not empty success}">
            <div class="toast ok">
              <c:out value="${success}" />
            </div>
          </c:if>
        </div>