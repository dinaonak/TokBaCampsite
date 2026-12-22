<%-- Admin header with sidebar. Usage: <c:set var="active" value="Maintenance" />
<%@ include file="/includes/adminHeader.jsp" %>
  Close with <%@ include file="/includes/adminFooter.jsp" %>
    --%>
    <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
      <%-- LOGIN CHECK DISABLED for preview: <c:if test="${sessionScope.user.role != 'Admin'}">
        <c:redirect url="/LoginForm.jsp" />
        </c:if>
        --%>
        <!DOCTYPE html>
        <html lang="en">

        <head>
          <meta charset="UTF-8">
          <meta name="viewport" content="width=device-width, initial-scale=1">
          <title>${pageTitle} | Tok'Ba Admin</title>
          <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css?v=13">
          <script src="${pageContext.request.contextPath}/js/app.js?v=8"></script>
        </head>

        <body>
          <c:set var="ctx" value="${pageContext.request.contextPath}" />
          <div class="admin-wrap">
            <aside class="sidebar">
              <a class="sidebar-brand" href="${ctx}/admin/AdminDashboard.jsp">
                <img src="${ctx}/images/tokba-logo.jpg" alt="Tok'Ba Campsite logo">
                <div>
                  <div class="brand-name">TOK' BA CAMPSITE</div>
                  <span class="brand-role">Admin Panel</span>
                </div>
              </a>
              <div class="nav-label">Menu</div>
              <a class="nav-link ${active == 'Dashboard' ? 'on' : ''}"
                href="${ctx}/admin/AdminDashboard.jsp">Dashboard</a>
              <a class="nav-link ${active == 'Announcements' ? 'on' : ''}"
                href="${ctx}/admin/ManageAnnouncementForm.jsp">Announcements</a>
              <a class="nav-link ${active == 'Accommodations' ? 'on' : ''}"
                href="${ctx}/admin/ManageAccommodationUtilityForm.jsp">Accommodations &amp; Utilities</a>
              <a class="nav-link ${active == 'Reservations' ? 'on' : ''}"
                href="${ctx}/admin/ManageRecordForm.jsp">Reservations</a>
              <a class="nav-link ${active == 'Reviews & Reports' ? 'on' : ''}"
                href="${ctx}/admin/ViewComplaintForm.jsp">Reviews &amp; Complaints</a>
              <a class="nav-link ${active == 'Live Chat Tickets' ? 'on' : ''}"
                href="${ctx}/admin/ManageInquiryForm.jsp">Support Inquiry</a>
              <a class="nav-link ${active == 'Customers' ? 'on' : ''}"
                href="${ctx}/admin/ManageCustomerForm.jsp">Customers</a>
              <a class="nav-link ${active == 'Maintenance' ? 'on' : ''}"
                href="${ctx}/admin/MaintenanceForm.jsp">Maintenance</a>
              <a class="nav-link ${active == 'Generate Reports' ? 'on' : ''}"
                href="${ctx}/admin/GenerateReportForm.jsp">Reports</a>
              <div class="sidebar-footer">
                <hr>
                <div class="nav-label">Account</div>
                <a class="nav-link ${active == 'UpdateProfile' ? 'on' : ''}"
                  href="${ctx}/admin/AdminProfileForm.jsp">Update Profile</a>
                <a class="nav-link signout" href="${ctx}/LogoutServlet">Sign Out</a>
              </div>
            </aside>
            <main class="admin-main">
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