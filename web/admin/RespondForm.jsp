<%-- Boundary: RespondForm (ComplaintHandler) --%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="dt" uri="/WEB-INF/dateutil.tld" %>
<c:set var="pageTitle" value="Respond to Complaint"/>
<c:set var="active" value="Reviews & Reports"/>
<%@ include file="/includes/adminHeader.jsp" %>
<c:set var="cp" value="${complaint}"/>

<div class="card narrow" style="max-width:640px">
  <h2>Respond to Complaint #${cp.id}</h2>
  <c:choose>
    <c:when test="${not empty cp}">
      <div class="summary">
        <c:if test="${cp.reservationID > 0}"><p><span>Booking ID</span><b>#${cp.reservationID}</b></p></c:if>
        <p><span>Category</span><b><c:out value="${cp.category}"/></b></p>
        <p><span>Zone</span><b><c:out value="${cp.zone}"/></b></p>
        <p><span>Date</span><b>${dt:fmt(cp.date)}</b></p>
        <p><span>Urgency</span><b><span class="badge ${cp.urgency.toLowerCase()}">${cp.urgency}</span></b></p>
        <p><span>Status</span><b><span class="badge ${cp.status.toLowerCase()}">${cp.status}</span></b></p>
      </div>
      <p style="margin-top:12px"><c:out value="${cp.description}"/></p>
      <c:if test="${not empty cp.photo}">
        <p><a class="btn ghost sm" href="${ctx}/uploads/${cp.photo}" target="_blank">📷 View Photo Evidence</a></p>
      </c:if>
      <form action="${ctx}/ComplaintServlet" method="post" onsubmit="return validateRespond()">
        <input type="hidden" name="action" value="respond">
        <input type="hidden" name="id" value="${cp.id}">
        <label for="response">Admin Response <span class="req">*</span></label>
        <textarea id="response" name="response" rows="3" placeholder="Write action taken or response..."><c:out value="${cp.response}"/></textarea>
        <c:if test="${empty linkedTask}">
          <label class="check" style="margin-top:12px">
            <input type="checkbox" name="addToMaintenance" value="1">
            <span>Also insert this complaint into the Maintenance Task list</span>
          </label>
        </c:if>
        <c:if test="${not empty linkedTask}">
          <p class="hint">Already linked to Maintenance Task #${linkedTask.id} (${linkedTask.status}).</p>
        </c:if>
        <div class="btn-row">
          <a class="btn ghost" href="${ctx}/admin/ViewComplaintForm.jsp">Back</a>
          <button type="submit" class="btn">Save Response</button>
        </div>
      </form>
      <script>
      function validateRespond() {
        if (!document.getElementById('response').value.trim()) {
          toast('Please write an admin response before saving.');
          return false;
        }
        return true;
      }
      </script>
    </c:when>
    <c:otherwise>
      <p class="muted">Complaint not found.</p>
      <a class="btn ghost" href="${ctx}/admin/ViewComplaintForm.jsp">Back to Complaints</a>
    </c:otherwise>
  </c:choose>
</div>
<%@ include file="/includes/adminFooter.jsp" %>
