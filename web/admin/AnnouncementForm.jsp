<%-- Boundary: AnnouncementForm (AnnouncementHandler) --%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="Announcement Form"/>
<c:set var="active" value="Announcements"/>
<%@ include file="/includes/adminHeader.jsp" %>
<c:set var="an" value="${announcement}"/>

<div class="toolbar">
  <div class="grow">
    <p class="muted">Manage</p>
    <h1>${empty an ? 'New Announcement' : 'Edit Announcement'}</h1>
  </div>
  <a class="btn ghost" href="${ctx}/AdminAnnouncementServlet?action=manage">&larr; Back to Announcements</a>
</div>

<section class="card" style="max-width:720px">
  <h3>${empty an ? 'Create New Announcement' : 'Update Announcement Details'}</h3>
  <form action="${ctx}/AdminAnnouncementServlet" method="post" enctype="multipart/form-data" onsubmit="return validateAnn()">
    <input type="hidden" name="action" value="${empty an ? 'create' : 'update'}">
    <input type="hidden" name="id" value="${empty an ? 0 : an.id}">

    <label for="title">Title <span class="req">*</span></label>
    <input type="text" id="title" name="title" value="<c:out value='${an.title}'/>" placeholder="e.g. Extreme Rain Warning">

    <div class="grid g2">
      <div>
        <label for="type">Type <span class="req">*</span></label>
        <select id="type" name="type">
          <option value="WEATHER FORECAST ALERT" ${an.type == 'WEATHER FORECAST ALERT' ? 'selected' : ''}>WEATHER FORECAST ALERT</option>
          <option value="MAINTENANCE NOTICE"     ${an.type == 'MAINTENANCE NOTICE' ? 'selected' : ''}>MAINTENANCE NOTICE</option>
          <option value="GENERAL INFO"           ${an.type == 'GENERAL INFO' ? 'selected' : ''}>GENERAL INFO</option>
        </select>
      </div>
      <c:if test="${not empty an}">
        <div>
          <label for="status">Status</label>
          <select id="status" name="status">
            <option value="Active" ${an.status == 'Active' ? 'selected' : ''}>Active</option>
            <option value="Inactive" ${an.status == 'Inactive' ? 'selected' : ''}>Inactive</option>
          </select>
        </div>
      </c:if>
    </div>

    <label for="content">Content <span class="req">*</span></label>
    <textarea id="content" name="content" rows="4" placeholder="Announcement details..."><c:out value="${an.content}"/></textarea>

    <label>Attachment (PDF/Image)</label>
    <c:if test="${not empty an.attachment}">
      <p class="hint" style="margin:2px 0 6px">Current file:
        <a href="${ctx}/uploads/${an.attachment}" target="_blank"><c:out value="${an.attachment}"/></a>
      </p>
    </c:if>
    <label class="file-drop" for="attachment">
      <span id="attName">${empty an.attachment ? 'Click to attach a PDF or image' : 'Replace current attachment (optional)'}</span>
      <input type="file" id="attachment" name="attachment" accept=".pdf,image/*" onchange="showFileName(this,'attName')">
    </label>

    <div class="btn-row">
      <a class="btn ghost" href="${ctx}/AdminAnnouncementServlet?action=manage">Cancel</a>
      <button type="submit" class="btn acc">${empty an ? 'Publish Announcement' : 'Update Announcement'}</button>
    </div>
  </form>
</section>

<script>
function validateAnn() {
  if (!document.getElementById('title').value.trim() || !document.getElementById('content').value.trim()) {
    toast('Please fill out title and content for the announcement.'); return false;
  }
  return true;
}
</script>
<%@ include file="/includes/adminFooter.jsp" %>
