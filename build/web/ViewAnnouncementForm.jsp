<%-- Boundary: ViewAnnouncement (AnnouncementHandler) --%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="dt" uri="/WEB-INF/dateutil.tld" %>
<c:set var="pageTitle" value="Announcements"/>
<c:set var="active" value="Announcements"/>
<%@ include file="/includes/header.jsp" %>

<c:choose>
  <c:when test="${not empty announcement}">
    <div class="page" style="max-width:760px">
      <article class="card">
        <span class="badge pending"><c:out value="${announcement.type}"/></span>
        <h2 style="margin-top:8px"><c:out value="${announcement.title}"/></h2>
        <p class="muted"><c:out value="${dt:fmt(announcement.date)}"/></p>
        <p style="white-space:pre-line"><c:out value="${announcement.content}"/></p>
        <c:if test="${not empty announcement.attachment}">
          <p><a class="btn ghost sm" href="${ctx}/uploads/${announcement.attachment}" target="_blank">📎 View attachment</a></p>
        </c:if>
        <a class="btn ghost" href="${ctx}/ViewAnnouncementForm.jsp">Back</a>
      </article>
    </div>
  </c:when>
  <c:otherwise>
    <div class="page">
      <section class="card">
        <h2>Announcements Dashboard</h2>
        <p class="muted">Stay updated with the latest alerts, schedules, and tips.</p>

        <form class="toolbar" method="get" action="${ctx}/AnnouncementServlet">
          <select name="type" class="grow" onchange="this.form.submit()" style="max-width:240px">
            <option value="">All Types</option>
            <option value="WEATHER FORECAST ALERT" ${param.type == 'WEATHER FORECAST ALERT' ? 'selected' : ''}>Weather</option>
            <option value="MAINTENANCE NOTICE" ${param.type == 'MAINTENANCE NOTICE' ? 'selected' : ''}>Maintenance</option>
            <option value="GENERAL INFO" ${param.type == 'GENERAL INFO' ? 'selected' : ''}>General</option>
          </select>
          <a class="btn ghost" href="${ctx}/index.jsp">&larr; Back to Home</a>
        </form>

        <div class="grid g3">
          <c:forEach var="a" items="${announcements}">
            <a class="ticket" href="${ctx}/ViewAnnouncementForm.jsp?id=${a.id}">
              <span class="badge pending"><c:out value="${a.type}"/></span>
              <h3><c:out value="${a.title}"/></h3>
              <p class="muted"><c:out value="${dt:fmt(a.date)}"/></p>
              <p><c:out value="${a.summary}"/></p>
            </a>
          </c:forEach>
          <c:if test="${empty announcements}"><p class="muted">No announcements to show.</p></c:if>
        </div>
      </section>
    </div>
  </c:otherwise>
</c:choose>
<%@ include file="/includes/footer.jsp" %>
