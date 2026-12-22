<%-- Boundary: ManageInquiry (InquiryHandler) --%>
  <%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
      <c:set var="pageTitle" value="Manage Inquiries" />
      <c:set var="active" value="Live Chat Tickets" />
      <%@ include file="/includes/adminHeader.jsp" %>

        <h1>Manage Inquiries</h1>
        <div class="grid" style="grid-template-columns:minmax(220px,320px) 1fr">
          <aside class="card">
            <h3>Active Inquiries</h3>
            <form method="get" action="${ctx}/AdminChatServlet">
              <input type="search" name="q" value="<c:out value='${param.q}'/>" placeholder="Search tickets..."
                style="margin-bottom:12px">
            </form>
            <c:forEach var="t" items="${tickets}">
              <a class="ticket ${t.ticketId == ticket.ticketId ? 'on' : ''}"
                href="${ctx}/AdminChatServlet?ticketId=${t.ticketId}">
                <b>#${t.ticketId}</b> ·
                <c:out value="${t.customerName}" />
                <span class="badge ${t.status == 'Open' ? 'pending' : 'resolved'}"
                  style="float:right">${t.status}</span>
                <br><span class="muted">
                  <c:out value="${t.preview}" />
                </span>
              </a>
            </c:forEach>
            <c:if test="${empty tickets}">
              <p class="muted">No tickets.</p>
            </c:if>
          </aside>

          <section class="card">
            <c:choose>
              <c:when test="${not empty ticket}">
                <div class="toolbar">
                  <h3 class="grow">#${ticket.ticketId} ·
                    <c:out value="${ticket.customerName}" />
                  </h3>
                  <form action="${ctx}/AdminChatServlet" method="post" style="display:inline">
                    <input type="hidden" name="action" value="close"><input type="hidden" name="ticketId"
                      value="${ticket.ticketId}">
                    <button class="btn ghost sm">Mark Resolved</button>
                  </form>
                  <form action="${ctx}/AdminChatServlet" method="post" style="display:inline"
                    onsubmit="return confirmSubmit(this,'confirmDeleteChat')">
                    <input type="hidden" name="action" value="delete"><input type="hidden" name="ticketId"
                      value="${ticket.ticketId}">
                    <button type="submit" class="btn danger sm">Delete Chat</button>
                  </form>
                </div>
                <div class="chat" id="chat">
                  <c:forEach var="m" items="${ticket.messages}">
                    <div class="msg ${m.sender == 'Admin' ? 'me' : 'them'}">
                      <c:out value="${m.text}" />
                    </div>
                  </c:forEach>
                </div>
                <form action="${ctx}/AdminChatServlet" method="post" class="toolbar" style="margin-top:12px"
                  onsubmit="return this.reply.value.trim() !== ''">
                  <input type="hidden" name="action" value="reply"><input type="hidden" name="ticketId"
                    value="${ticket.ticketId}">
                  <input type="text" class="grow" name="reply" placeholder="Type reply..." autocomplete="off">
                  <button type="submit" class="btn">Send</button>
                </form>
                <script>var c = document.getElementById('chat'); if (c) c.scrollTop = c.scrollHeight;</script>
              </c:when>
              <c:otherwise>
                <p class="muted">Select a Chat</p>
              </c:otherwise>
            </c:choose>
          </section>
        </div>

        <div class="modal" id="confirmDeleteChat">
          <div class="box">
            <h3>Confirm Delete</h3>
            <p>Are you sure you want to permanently delete this entire chat conversation?</p>
            <div class="btn-row">
              <button type="button" class="btn ghost" onclick="closeModal('confirmDeleteChat')">Cancel</button>
              <button type="button" class="btn danger" onclick="doConfirmedSubmit('confirmDeleteChat')">Yes,
                Delete</button>
            </div>
          </div>
        </div>
        <%@ include file="/includes/adminFooter.jsp" %>